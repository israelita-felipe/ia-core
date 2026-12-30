package com.ia.core.security.view.utils;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.role.RoleDTO;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.view.translator.CoreViewTranslator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do {@link FieldTranslatorResolver} com os bundles reais.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("FieldTranslatorResolver")
class FieldTranslatorResolverTest {

  private static final Locale PT_BR = Locale.of("pt", "BR");
  private static final Locale EN = Locale.ENGLISH;

  private final CoreViewTranslator coreTranslator =
      new CoreViewTranslator("i18n/translations_security_service_model");

  private Function<String, String> translator(Locale locale) {
    return key -> coreTranslator.getTranslation(key, locale);
  }

  private String resolvePt(String entityType, String property) {
    return FieldTranslatorResolver.resolve(entityType, property, translator(PT_BR));
  }

  private String resolveEn(String entityType, String property) {
    return FieldTranslatorResolver.resolve(entityType, property, translator(EN));
  }

  @Test
  @DisplayName("Traduz campos de UserDTO em pt_BR")
  void deveTraduzirCamposDeUserDtoEmPtBr() {
    String type = UserDTO.class.getCanonicalName();

    assertThat(resolvePt(type, UserDTO.CAMPOS.USER_NAME)).isEqualTo("Nome do usuário");
    assertThat(resolvePt(type, UserDTO.CAMPOS.USER_CODE)).isEqualTo("Código do usuário");
    assertThat(resolvePt(type, UserDTO.CAMPOS.PASSWORD)).isEqualTo("Senha");
    assertThat(resolvePt(type, UserDTO.CAMPOS.ENABLED)).isEqualTo("Habilitado");
    assertThat(resolvePt(type, UserDTO.CAMPOS.ACCOUNT_NOT_EXPIRED))
        .isEqualTo("Conta não expirada");
    assertThat(resolvePt(type, UserDTO.CAMPOS.ACCOUNT_NOT_LOCKED))
        .isEqualTo("Conta não bloqueada");
    assertThat(resolvePt(type, UserDTO.CAMPOS.CREDENTIALS_NOT_EXPIRED))
        .isEqualTo("Senha não expirada");
  }

  @Test
  @DisplayName("Traduz campos de UserDTO em en")
  void deveTraduzirCamposDeUserDtoEmEn() {
    String type = UserDTO.class.getCanonicalName();

    assertThat(resolveEn(type, UserDTO.CAMPOS.USER_NAME)).isEqualTo("User name");
    assertThat(resolveEn(type, UserDTO.CAMPOS.USER_CODE)).isEqualTo("User code");
    assertThat(resolveEn(type, UserDTO.CAMPOS.PASSWORD)).isEqualTo("Password");
    assertThat(resolveEn(type, UserDTO.CAMPOS.ENABLED)).isEqualTo("Enabled");
    assertThat(resolveEn(type, UserDTO.CAMPOS.ACCOUNT_NOT_EXPIRED))
        .isEqualTo("Account not expired");
    assertThat(resolveEn(type, UserDTO.CAMPOS.ACCOUNT_NOT_LOCKED))
        .isEqualTo("Account not locked");
    assertThat(resolveEn(type, UserDTO.CAMPOS.CREDENTIALS_NOT_EXPIRED))
        .isEqualTo("Credentials not expired");
  }

  @Test
  @DisplayName("Traduz campos de RoleDTO em pt_BR e en")
  void deveTraduzirCamposDeRoleDto() {
    String type = RoleDTO.class.getCanonicalName();

    assertThat(resolvePt(type, RoleDTO.CAMPOS.NAME)).isEqualTo("Nome");
    assertThat(resolvePt(type, RoleDTO.CAMPOS.USERS)).isEqualTo("Usuários");
    assertThat(resolvePt(type, RoleDTO.CAMPOS.PRIVILEGES)).isEqualTo("Privilégios");
    assertThat(resolveEn(type, RoleDTO.CAMPOS.NAME)).isEqualTo("Name");
    assertThat(resolveEn(type, RoleDTO.CAMPOS.USERS)).isEqualTo("Users");
    assertThat(resolveEn(type, RoleDTO.CAMPOS.PRIVILEGES)).isEqualTo("Privileges");
  }

  @Test
  @DisplayName("Traduz campos de PrivilegeDTO em pt_BR e en")
  void deveTraduzirCamposDePrivilegeDto() {
    String type = PrivilegeDTO.class.getCanonicalName();

    assertThat(resolvePt(type, PrivilegeDTO.CAMPOS.NAME)).isEqualTo("Nome");
    assertThat(resolvePt(type, PrivilegeDTO.CAMPOS.TYPE)).isEqualTo("Tipo");
    assertThat(resolvePt(type, PrivilegeDTO.CAMPOS.VALUES)).isEqualTo("Valores");
    assertThat(resolveEn(type, PrivilegeDTO.CAMPOS.NAME)).isEqualTo("Name");
    assertThat(resolveEn(type, PrivilegeDTO.CAMPOS.TYPE)).isEqualTo("Type");
    assertThat(resolveEn(type, PrivilegeDTO.CAMPOS.VALUES)).isEqualTo("Values");
  }

  @Test
  @DisplayName("Retorna o nome bruto para entityType nulo, desconhecido ou legado")
  void deveRetornarNomeBrutoParaTipoNaoRegistrado() {
    Function<String, String> translator = translator(PT_BR);

    assertThat(FieldTranslatorResolver.resolve(null, "qualquerCoisa", translator))
        .isEqualTo("qualquerCoisa");
    assertThat(FieldTranslatorResolver.resolve("   ", "qualquerCoisa", translator))
        .isEqualTo("qualquerCoisa");
    assertThat(FieldTranslatorResolver.resolve("User", "qualquerCoisa", translator))
        .isEqualTo("qualquerCoisa");
    assertThat(FieldTranslatorResolver.resolve("Usuario", "qualquerCoisa", translator))
        .isEqualTo("qualquerCoisa");
    assertThat(FieldTranslatorResolver.resolve("Tipo", "qualquerCoisa", translator))
        .isEqualTo("qualquerCoisa");
    assertThat(FieldTranslatorResolver.resolve("com.desconhecido.DTO", "userName", translator))
        .isEqualTo("userName");
  }

  @Test
  @DisplayName("Retorna o nome bruto para propriedade nula, vazia, sem mapeamento ou índice de lista")
  void deveRetornarNomeBrutoParaPropriedadeSemTraducao() {
    String type = UserDTO.class.getCanonicalName();

    assertThat(resolvePt(type, null)).isNull();
    assertThat(resolvePt(type, "   ")).isEqualTo("   ");
    assertThat(resolvePt(type, "unknownField")).isEqualTo("unknownField");
    assertThat(resolvePt(type, "[0]")).isEqualTo("[0]");
    assertThat(resolvePt(type, "[1]")).isEqualTo("[1]");
  }

  @Test
  @DisplayName("Faz trim em entityType e property e é insensível a caixa na propriedade")
  void deveNormalizarEspacosECaixa() {
    String type = "  " + UserDTO.class.getCanonicalName() + "  ";

    assertThat(resolvePt(type, "  userName  ")).isEqualTo("Nome do usuário");
    assertThat(resolvePt(type, "USERNAME")).isEqualTo("Nome do usuário");
    assertThat(resolvePt(type, "Password")).isEqualTo("Senha");
  }

  @Test
  @DisplayName("Retorna o nome bruto quando o tradutor é nulo ou devolve a própria chave")
  void deveRetornarNomeBrutoSemTradutorValido() {
    String type = UserDTO.class.getCanonicalName();

    assertThat(FieldTranslatorResolver.resolve(type, "userName", null)).isEqualTo("userName");
    assertThat(FieldTranslatorResolver.resolve(type, "userName", key -> null)).isEqualTo("userName");
    assertThat(FieldTranslatorResolver.resolve(type, "userName", key -> "")).isEqualTo("userName");
    assertThat(FieldTranslatorResolver.resolve(type, "userName", key -> "  ")).isEqualTo("userName");
    assertThat(FieldTranslatorResolver.resolve(type, "userName", key -> key)).isEqualTo("userName");
  }
}
