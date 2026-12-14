package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Scanner único de anotações LGPD em DTOs (substitui as detecções duplicadas
 * em {@code AuditContext}, {@code ContextBuilder}, {@code LogOperationHandler}
 * e {@code LgpdAuditHandler}).
 * <p>
 * Varre a hierarquia de classes do DTO verificando:
 * <ul>
 *   <li>anotação de tipo ({@code @LgpdPersonalData}/{@code @LgpdLegalBasis} na classe e superclasses);</li>
 *   <li>anotações em campos declarados na classe e em cada superclasse.</li>
 * </ul>
 * Os resultados são cacheados por classe (o scanner é usado em todo save/delete
 * de CRUD seguro); o cache é concorrente e imutável por entrada.
 *
 * @since 1.0.0
 */
public final class LgpdAnnotationScanner {

    /**
     * Resultado da varredura de anotações LGPD de uma classe.
     *
     * @param personalData    {@code true} se encontrou {@code @LgpdPersonalData} em campo ou no tipo
     * @param legalBasis      {@code true} se encontrou {@code @LgpdLegalBasis} em campo ou no tipo
     * @param legalBasisValue {@code name()} do {@code LawfulBasis} da primeira
     *                        {@code @LgpdLegalBasis} encontrada (classe mais concreta primeiro),
     *                        ou {@code null} quando ausente
     */
    public record ScanResult(boolean personalData, boolean legalBasis, String legalBasisValue) {
    }

    private static final ScanResult EMPTY = new ScanResult(false, false, null);

    private static final ConcurrentMap<Class<?>, ScanResult> CACHE = new ConcurrentHashMap<>();

    private LgpdAnnotationScanner() {
    }

    /**
     * Varre a classe (e superclasses) em busca das anotações LGPD.
     *
     * @param clazz classe do DTO a ser verificada; {@code null} retorna resultado vazio
     * @return resultado consolidado da varredura (nunca {@code null})
     */
    public static ScanResult scan(Class<?> clazz) {
        if (clazz == null) {
            return EMPTY;
        }
        return CACHE.computeIfAbsent(clazz, LgpdAnnotationScanner::doScan);
    }

    /**
     * Indica se a classe possui {@code @LgpdPersonalData} em campo, no tipo ou em superclasse.
     *
     * @param clazz classe do DTO
     * @return {@code true} se detectou dado pessoal anotado
     */
    public static boolean hasPersonalData(Class<?> clazz) {
        return scan(clazz).personalData();
    }

    /**
     * Indica se a classe possui {@code @LgpdLegalBasis} em campo, no tipo ou em superclasse.
     *
     * @param clazz classe do DTO
     * @return {@code true} se detectou base legal anotada
     */
    public static boolean hasLegalBasis(Class<?> clazz) {
        return scan(clazz).legalBasis();
    }

    /**
     * Indica se há qualquer anotação LGPD ({@code @LgpdPersonalData} ou {@code @LgpdLegalBasis}).
     *
     * @param clazz classe do DTO
     * @return {@code true} se qualquer anotação foi encontrada
     */
    public static boolean hasAny(Class<?> clazz) {
        ScanResult result = scan(clazz);
        return result.personalData() || result.legalBasis();
    }

    /**
     * Extrai a base legal declarada via {@code @LgpdLegalBasis} (campo, tipo ou superclasse).
     *
     * @param clazz classe do DTO
     * @return {@code LawfulBasis.name()} encontrada, ou vazio quando ausente
     */
    public static Optional<String> findLegalBasis(Class<?> clazz) {
        return Optional.ofNullable(scan(clazz).legalBasisValue());
    }

    private static ScanResult doScan(Class<?> clazz) {
        boolean personalData = false;
        String legalBasisValue = null;

        for (Class<?> current = clazz; current != null && current != Object.class; current = current.getSuperclass()) {
            if (!personalData && current.isAnnotationPresent(LgpdPersonalData.class)) {
                personalData = true;
            }
            LgpdLegalBasis typeLegalBasis = current.getAnnotation(LgpdLegalBasis.class);
            if (legalBasisValue == null && typeLegalBasis != null) {
                legalBasisValue = typeLegalBasis.value().name();
            }

            for (Field field : current.getDeclaredFields()) {
                if (!personalData && field.isAnnotationPresent(LgpdPersonalData.class)) {
                    personalData = true;
                }
                if (legalBasisValue == null) {
                    LgpdLegalBasis fieldLegalBasis = field.getAnnotation(LgpdLegalBasis.class);
                    if (fieldLegalBasis != null) {
                        legalBasisValue = fieldLegalBasis.value().name();
                    }
                }
            }

            if (personalData && legalBasisValue != null) {
                break;
            }
        }

        return new ScanResult(personalData, legalBasisValue != null, legalBasisValue);
    }
}
