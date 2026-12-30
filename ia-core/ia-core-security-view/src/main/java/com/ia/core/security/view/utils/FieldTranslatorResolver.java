package com.ia.core.security.view.utils;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeTranslator;
import com.ia.core.security.service.model.role.RoleDTO;
import com.ia.core.security.service.model.role.RoleTranslator;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserTranslator;

import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Resolve o label traduzido de uma propriedade auditada a partir do DTO de
 * origem e da função de tradução ativa.
 * <p>
 * O mapa entre o nome canônico do DTO ({@code entityType}), o nome da
 * propriedade ({@code property}) e a chave de tradução do domínio é explícito,
 * sem reflexão e sem inferência por convenção de nomes, pois as constantes
 * {@code CAMPOS} dos DTOs (ADR-040) não coincidem com as chaves dos
 * Translators (ADR-003).
 * <p>
 * Quando o DTO não está registrado, a propriedade não possui mapeamento, o
 * valor é um índice de lista (ex.: {@code "[0]"}) ou a tradução não está
 * disponível (função nula, retorno nulo/vazio ou igual à própria chave), o
 * nome bruto da propriedade é retornado.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see UserTranslator
 * @see RoleTranslator
 * @see PrivilegeTranslator
 */
public final class FieldTranslatorResolver {

  /**
   * Índice de item de lista gerado por leitura de coleção (ex.: {@code "[0]"}).
   */
  private static final Pattern LIST_INDEX = Pattern.compile("^\\[\\d+]$");

  /**
   * Registro estático {@code entityType canônico -> (propriedade -> chave i18n)}.
   * As chaves internas das propriedades são normalizadas em minúsculas para
   * busca insensível a caixa.
   */
  private static final Map<String, Map<String, String>> FIELD_KEYS = createRegistry();

  /**
   * Construtor privado para impedir instanciação de classe utilitária.
   */
  private FieldTranslatorResolver() {
    throw new IllegalStateException("Classe utilitária - não deve ser instanciada");
  }

  /**
   * Cria o registro imutável de DTOs, propriedades e chaves de tradução.
   *
   * @return mapa {@code entityType -> (propriedade -> chave i18n)}
   */
  private static Map<String, Map<String, String>> createRegistry() {
    Map<String, String> userFields = Map.of(
        normalizeKey(UserDTO.CAMPOS.USER_NAME), UserTranslator.NOME,
        normalizeKey(UserDTO.CAMPOS.USER_CODE), UserTranslator.CODIGO,
        normalizeKey(UserDTO.CAMPOS.PASSWORD), UserTranslator.SENHA,
        normalizeKey(UserDTO.CAMPOS.ENABLED), UserTranslator.HABILITADO,
        normalizeKey(UserDTO.CAMPOS.ACCOUNT_NOT_EXPIRED), UserTranslator.CONTA_NAO_EXPIRADA,
        normalizeKey(UserDTO.CAMPOS.ACCOUNT_NOT_LOCKED), UserTranslator.CONTA_NAO_BLOQUEADA,
        normalizeKey(UserDTO.CAMPOS.CREDENTIALS_NOT_EXPIRED),
        UserTranslator.CREDENCIAIS_NAO_EXPIRADAS);

    Map<String, String> roleFields = Map.of(
        normalizeKey(RoleDTO.CAMPOS.NAME), RoleTranslator.NOME,
        normalizeKey(RoleDTO.CAMPOS.USERS), RoleTranslator.USERS,
        normalizeKey(RoleDTO.CAMPOS.PRIVILEGES), RoleTranslator.PRIVILEGES);

    Map<String, String> privilegeFields = Map.of(
        normalizeKey(PrivilegeDTO.CAMPOS.NAME), PrivilegeTranslator.NOME,
        normalizeKey(PrivilegeDTO.CAMPOS.TYPE), PrivilegeTranslator.TYPE,
        normalizeKey(PrivilegeDTO.CAMPOS.VALUES), PrivilegeTranslator.VALUES);

    return Map.of(
        UserDTO.class.getCanonicalName(), userFields,
        RoleDTO.class.getCanonicalName(), roleFields,
        PrivilegeDTO.class.getCanonicalName(), privilegeFields);
  }

  /**
   * Normaliza uma propriedade para a chave interna do mapa.
   *
   * @param property nome bruto da propriedade
   * @return nome em minúsculas, segundo {@link Locale#ROOT}
   */
  private static String normalizeKey(String property) {
    return property.toLowerCase(Locale.ROOT);
  }

  /**
   * Resolve o label traduzido de uma propriedade de um DTO auditado.
   *
   * @param entityType nome canônico da classe do DTO (ex.:
   *                   {@code com.ia.core.security.service.model.user.UserDTO})
   * @param property   nome bruto da propriedade (ex.: {@code "userName"})
   * @param translator função que traduz a chave i18n para o label localizado;
   *                   tipicamente a referência {@code this::$} da view
   * @return o label traduzido ou o próprio nome bruto da propriedade quando não
   *         houver mapeamento ou tradução disponível
   */
  public static String resolve(String entityType,
                               String property,
                               Function<String, String> translator) {
    if (property == null || translator == null || entityType == null) {
      return property;
    }
    String canonicalType = entityType.trim();
    String field = property.trim();
    if (canonicalType.isEmpty() || field.isEmpty() || LIST_INDEX.matcher(field).matches()) {
      return property;
    }
    Map<String, String> fields = FIELD_KEYS.get(canonicalType);
    if (fields == null) {
      return property;
    }
    String key = fields.get(normalizeKey(field));
    if (key == null) {
      return property;
    }
    String label = translator.apply(key);
    if (label == null || label.isBlank() || label.equals(key)) {
      return property;
    }
    return label;
  }
}
