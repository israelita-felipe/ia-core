package com.ia.core.security.service.model.i18n;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.InputStream;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de validação de traduções para o módulo security-service-model.
 * <p>
 * Verifica que todas as chaves de tradução referenciadas no código existem
 * nos arquivos .properties e retornam valores não-vazios.
 *
 * @see com.ia.core.security.service.model.login.LoginTranslator
 */
@DisplayName("I18nTest - Validação de Traduções Security Service Model")
class I18nTest {

    @Test
    @DisplayName("Deve carregar arquivo properties pt_BR com todas as chaves de login")
    void deveCarregarPropertiesPtBRComChavesDeLogin() {
        ResourceBundle bundle = ResourceBundle.getBundle(
            "i18n.translations_security_service_model_pt_BR", new Locale("pt", "BR"));

        assertThat(bundle.getString("login.error.title")).isNotBlank();
        assertThat(bundle.getString("login.error.access.denied")).isNotBlank();
        assertThat(bundle.getString("login.validation.username.required")).isNotBlank();
        assertThat(bundle.getString("login.validation.password.required")).isNotBlank();
        assertThat(bundle.getString("login.header.title")).isNotBlank();
    }

    @Test
    @DisplayName("Deve carregar arquivo properties en com todas as chaves de login")
    void deveCarregarPropertiesEnComChavesDeLogin() {
        ResourceBundle bundle = ResourceBundle.getBundle(
            "i18n.translations_security_service_model_en", Locale.ENGLISH);

        assertThat(bundle.getString("login.error.title")).isNotBlank();
        assertThat(bundle.getString("login.error.access.denied")).isNotBlank();
        assertThat(bundle.getString("login.validation.username.required")).isNotBlank();
        assertThat(bundle.getString("login.validation.password.required")).isNotBlank();
        assertThat(bundle.getString("login.header.title")).isNotBlank();
    }

    @Test
    @DisplayName("Deve ter chaves consistentes entre pt_BR e en")
    void deveTerChavesConsistentesEntrePtBrEEn() {
        ResourceBundle ptBr = ResourceBundle.getBundle(
            "i18n.translations_security_service_model_pt_BR", new Locale("pt", "BR"));
        ResourceBundle en = ResourceBundle.getBundle(
            "i18n.translations_security_service_model_en", Locale.ENGLISH);

        // Verificar que as chaves principais existem em ambos
        String[] chaves = {
            "login.error.title",
            "login.error.access.denied",
            "login.validation.username.required",
            "login.validation.password.required",
            "login.header.title",
            "token.refresh.session.expired",
            "security.config.jwt.secret.min.length",
            "security.config.jwt.expiration.positive",
            "security.config.jwt.expiration.invalid",
            "security.config.password.min.length.range",
            "security.config.password.min.length.invalid",
            "security.service.authorization.manager.null",
            "security.service.log.operation.null",
        };

        for (String chave : chaves) {
            assertThat(ptBr.getString(chave)).as("Chave %s em pt_BR", chave).isNotBlank();
            assertThat(en.getString(chave)).as("Chave %s em en", chave).isNotBlank();
        }
    }

    @Test
    @DisplayName("Deve ter valores diferentes entre pt_BR e en (verificar tradução real)")
    void deveTerValoresDiferentesEntrePtBrEEn() {
        ResourceBundle ptBr = ResourceBundle.getBundle(
            "i18n.translations_security_service_model_pt_BR", new Locale("pt", "BR"));
        ResourceBundle en = ResourceBundle.getBundle(
            "i18n.translations_security_service_model_en", Locale.ENGLISH);

        // O valor de login.error.title deve ser diferente entre os idiomas
        assertThat(ptBr.getString("login.error.title"))
            .isNotEqualTo(en.getString("login.error.title"));

        // O valor de login.error.access.denied deve ser diferente
        assertThat(ptBr.getString("login.error.access.denied"))
            .isNotEqualTo(en.getString("login.error.access.denied"));
    }

    @Test
    @DisplayName("Deve carregar resource bundle sem exceção")
    void deveCarregarResourceBundleSemExcecao() {
        // Deve carregar sem lançar MissingResourceException
        ResourceBundle bundle = ResourceBundle.getBundle(
            "i18n.translations_security_service_model_pt_BR", new Locale("pt", "BR"));
        assertThat(bundle).isNotNull();
    }
}
