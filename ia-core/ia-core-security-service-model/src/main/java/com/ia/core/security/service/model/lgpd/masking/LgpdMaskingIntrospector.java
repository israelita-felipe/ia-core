package com.ia.core.security.service.model.lgpd.masking;

import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.lgpd.annotations.MaskType;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Resolve os metadados de mascaramento de uma classe a partir das anotações
 * {@link LgpdPersonalData} em seus campos.
 * <p>
 * A varredura cobre a classe e todas as superclasses e é cacheada por classe
 * em {@link ConcurrentHashMap}. Caminhos aninhados de bean (ex.:
 * {@code contato.email}) são resolvidos segmento a segmento, também a partir
 * do cache. Coleções não são atravessadas nesta versão: cada elemento é
 * mascarado pelo próprio adaptador quando serializado.
 * <p>
 * A leitura e a escrita de valores usam getters/setters (ou o campo, como
 * fallback), sempre sem lançar exceção para entradas inválidas.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see MaskType
 * @see LgpdMaskingService
 */
@Slf4j
public final class LgpdMaskingIntrospector {

    /**
     * Campo anotado com uma estratégia de mascaramento ativa.
     *
     * @param field    campo declarado no DTO ou em uma superclasse
     * @param maskType estratégia de mascaramento declarada
     */
    public record MaskedField(Field field, MaskType maskType) {
    }

    private static final ConcurrentMap<Class<?>, Map<String, MaskType>> MASKING_FIELDS = new ConcurrentHashMap<>();
    private static final ConcurrentMap<Class<?>, List<MaskedField>> MASKED_FIELDS = new ConcurrentHashMap<>();
    private static final ConcurrentMap<String, Accessor> ACCESSORS = new ConcurrentHashMap<>();
    private static final Set<Class<?>> WARNED_TYPES = ConcurrentHashMap.newKeySet();

    private LgpdMaskingIntrospector() {
        throw new IllegalStateException("Classe utilitária - não deve ser instanciada");
    }

    /**
     * Retorna os campos diretamente anotados da classe (e superclasses) com
     * {@code mask != NONE}, indexados pelo nome da propriedade.
     *
     * @param beanType classe do DTO
     * @return mapa imutável de propriedade para estratégia; vazio quando não há anotação
     */
    public static Map<String, MaskType> maskingFields(Class<?> beanType) {
        if (beanType == null) {
            return Map.of();
        }
        return MASKING_FIELDS.computeIfAbsent(beanType, LgpdMaskingIntrospector::scanMaskingFields);
    }

    /**
     * Indica se a classe possui ao menos um campo com mascaramento ativo.
     *
     * @param beanType classe do DTO
     * @return {@code true} se há campo mascarado
     */
    public static boolean hasMaskedFields(Class<?> beanType) {
        return !maskingFields(beanType).isEmpty();
    }

    /**
     * Retorna os campos anotados com seus objetos {@link Field}, incluindo os
     * herdados de superclasse.
     *
     * @param beanType classe do DTO
     * @return lista imutável de campos mascarados
     */
    public static List<MaskedField> maskedFields(Class<?> beanType) {
        if (beanType == null) {
            return List.of();
        }
        return MASKED_FIELDS.computeIfAbsent(beanType, LgpdMaskingIntrospector::scanMaskedFields);
    }

    /**
     * Resolve a estratégia de mascaramento de um caminho de propriedade
     * (ex.: {@code email}, {@code contato.email}).
     *
     * @param beanType     classe raiz do DTO
     * @param propertyPath caminho da propriedade em notação de ponto
     * @return estratégia encontrada, ou vazio se o campo não é mascarado
     */
    public static Optional<MaskType> maskTypeFor(Class<?> beanType, String propertyPath) {
        if (beanType == null || propertyPath == null || propertyPath.isBlank()) {
            return Optional.empty();
        }
        String[] segments = propertyPath.split("\\.");
        Class<?> current = beanType;
        for (int index = 0; index < segments.length; index++) {
            boolean last = index == segments.length - 1;
            if (last) {
                return Optional.ofNullable(maskingFields(current).get(segments[index]));
            }
            Class<?> type = propertyType(current, segments[index]);
            if (type == null) {
                return Optional.empty();
            }
            current = type;
        }
        return Optional.empty();
    }

    /**
     * Lê o valor textual de um caminho de propriedade.
     *
     * @param bean         instância do DTO
     * @param propertyPath caminho da propriedade
     * @return valor como {@code String}, ou {@code null} se ausente
     */
    public static String readStringValue(Object bean, String propertyPath) {
        Object value = readValue(bean, propertyPath);
        if (value == null) {
            return null;
        }
        if (value instanceof String string) {
            return string;
        }
        warnUnsupportedTypeOnce(bean.getClass(), propertyPath);
        return String.valueOf(value);
    }

    /**
     * Lê o valor bruto de um caminho de propriedade.
     *
     * @param bean         instância do DTO
     * @param propertyPath caminho da propriedade
     * @return valor encontrado, ou {@code null}
     */
    public static Object readValue(Object bean, String propertyPath) {
        if (bean == null || propertyPath == null || propertyPath.isBlank()) {
            return null;
        }
        Object current = bean;
        for (String segment : propertyPath.split("\\.")) {
            current = readSegment(current, segment);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    /**
     * Escreve um valor em um caminho de propriedade usando setter ou campo.
     *
     * @param bean         instância do DTO
     * @param propertyPath caminho da propriedade
     * @param value        valor a escrever
     * @return {@code true} se a escrita foi realizada
     */
    public static boolean writeValue(Object bean, String propertyPath, Object value) {
        if (bean == null || propertyPath == null || propertyPath.isBlank()) {
            return false;
        }
        String[] segments = propertyPath.split("\\.");
        Object parent = bean;
        for (int index = 0; index < segments.length - 1; index++) {
            parent = readSegment(parent, segments[index]);
            if (parent == null) {
                return false;
            }
        }
        Accessor accessor = accessor(parent.getClass(), segments[segments.length - 1]);
        return accessor != null && accessor.write(parent, value);
    }

    /**
     * Registra uma única advertência por classe sobre campo anotado de tipo
     * não textual (o mascaramento desta versão só cobre {@code String}).
     *
     * @param beanType classe do DTO
     * @param field    nome do campo ou caminho ignorado
     */
    public static void warnUnsupportedTypeOnce(Class<?> beanType, String field) {
        if (beanType != null && WARNED_TYPES.add(beanType)) {
            log.warn("Mascaramento LGPD ignorado para o campo '{}' de '{}': apenas valores String são suportados nesta versão",
                     field, beanType.getName());
        }
    }

    /**
     * Restaura, em {@code incoming}, os valores mascarados que correspondem ao
     * valor real de {@code current}.
     * <p>
     * Usado na atualização de DTOs: se um cliente reenviar a representação
     * mascarada (ex.: {@code j***@exemplo.com}) de um campo anotado, o valor
     * real persistido é mantido em vez de ser sobrescrito.
     *
     * @param incoming DTO recebido do cliente
     * @param current  DTO com os valores persistidos
     * @param <T>      tipo do DTO
     * @return o mesmo {@code incoming}, com os valores mascarados restaurados
     */
    public static <T> T restoreMaskedValues(T incoming, T current) {
        if (incoming == null || current == null) {
            return incoming;
        }
        maskingFields(incoming.getClass()).forEach((path, maskType) -> {
            Object incomingValue = readValue(incoming, path);
            Object currentValue = readValue(current, path);
            if (incomingValue instanceof String incomingText
                && currentValue instanceof String currentText
                && incomingText.equals(LgpdMaskingService.mask(maskType, currentText))) {
                writeValue(incoming, path, currentText);
            }
        });
        return incoming;
    }

    /**
     * Limpa os caches. Destinado a testes que recriam as classes.
     */
    public static void clearCache() {
        MASKING_FIELDS.clear();
        MASKED_FIELDS.clear();
        ACCESSORS.clear();
        WARNED_TYPES.clear();
    }

    private static Map<String, MaskType> scanMaskingFields(Class<?> beanType) {
        Map<String, MaskType> fields = new LinkedHashMap<>();
        for (Class<?> current = beanType; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                LgpdPersonalData annotation = field.getAnnotation(LgpdPersonalData.class);
                if (annotation != null && annotation.mask() != MaskType.NONE) {
                    fields.putIfAbsent(field.getName(), annotation.mask());
                }
            }
        }
        return Collections.unmodifiableMap(fields);
    }

    private static List<MaskedField> scanMaskedFields(Class<?> beanType) {
        List<MaskedField> result = new ArrayList<>();
        for (Class<?> current = beanType; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                LgpdPersonalData annotation = field.getAnnotation(LgpdPersonalData.class);
                if (annotation != null && annotation.mask() != MaskType.NONE) {
                    result.add(new MaskedField(field, annotation.mask()));
                }
            }
        }
        return List.copyOf(result);
    }

    private static Object readSegment(Object bean, String name) {
        Accessor accessor = accessor(bean.getClass(), name);
        return accessor == null ? null : accessor.read(bean);
    }

    private static Class<?> propertyType(Class<?> beanType, String name) {
        Accessor accessor = accessor(beanType, name);
        return accessor == null ? null : accessor.type();
    }

    private static Accessor accessor(Class<?> beanType, String name) {
        if (beanType == null || name == null) {
            return null;
        }
        return ACCESSORS.computeIfAbsent(beanType.getName() + '#' + name, key -> resolveAccessor(beanType, name));
    }

    private static Accessor resolveAccessor(Class<?> beanType, String name) {
        Method getter = findGetter(beanType, name);
        Method setter = findSetter(beanType, name);
        Field field = findField(beanType, name);
        if (getter == null && field == null) {
            return null;
        }
        // DTOs de classes não públicas também precisam ser lidos por reflexão.
        if (getter != null) {
            getter.trySetAccessible();
        }
        if (setter != null) {
            setter.trySetAccessible();
        }
        if (field != null) {
            field.trySetAccessible();
        }
        return new Accessor(getter, setter, field);
    }

    private static Method findGetter(Class<?> beanType, String name) {
        String suffix = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (String prefix : List.of("get", "is")) {
            try {
                return beanType.getMethod(prefix + suffix);
            } catch (NoSuchMethodException ignored) {
                // tenta o próximo prefixo
            }
        }
        if (beanType.isRecord()) {
            try {
                return beanType.getMethod(name);
            } catch (NoSuchMethodException ignored) {
                // não é acessor de record
            }
        }
        return null;
    }

    private static Method findSetter(Class<?> beanType, String name) {
        String setterName = "set" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (Method method : beanType.getMethods()) {
            if (method.getName().equals(setterName) && method.getParameterCount() == 1) {
                return method;
            }
        }
        return null;
    }

    private static Field findField(Class<?> beanType, String name) {
        for (Class<?> current = beanType; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continua na superclasse
            }
        }
        return null;
    }

    /**
     * Acesso a uma propriedade: getter/record accessor para leitura, setter ou
     * campo para escrita.
     *
     * @param getter acessor de leitura, pode ser {@code null}
     * @param setter acessor de escrita, pode ser {@code null}
     * @param field  campo declarado, pode ser {@code null}
     */
    private record Accessor(Method getter, Method setter, Field field) {

        Object read(Object bean) {
            try {
                if (getter != null) {
                    return getter.invoke(bean);
                }
                if (field != null) {
                    field.setAccessible(true);
                    return field.get(bean);
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // leitura defensiva: valor tratado como ausente
            }
            return null;
        }

        boolean write(Object bean, Object value) {
            try {
                if (setter != null) {
                    setter.invoke(bean, value);
                    return true;
                }
                if (field != null) {
                    field.setAccessible(true);
                    field.set(bean, value);
                    return true;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // escrita defensiva: mantém o valor original
            }
            return false;
        }

        Class<?> type() {
            if (getter != null) {
                return getter.getReturnType();
            }
            return field == null ? null : field.getType();
        }
    }
}
