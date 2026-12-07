package com.ia.core.llm.service.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Testes unitários para {@link LlmConfig}.
 */
class LlmConfigTest {

    private static Validator validator;

    @BeforeAll
    static void setup() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Configuração padrão é válida")
    void defaultValid() {
        LlmConfigurationProvider provider = mock(LlmConfigurationProvider.class);
        LlmConfig config = new LlmConfig(provider);
        Set<ConstraintViolation<LlmConfig>> violations = validator.validate(config);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Temperatura negativa é inválida")
    void temperatureNegative() throws Exception {
        LlmConfigurationProvider provider = mock(LlmConfigurationProvider.class);
        LlmConfig config = new LlmConfig(provider);
        // Use reflection to set private field for validation test
        setField(config, "temperature", -0.1);
        Set<ConstraintViolation<LlmConfig>> violations = validator.validate(config);
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("Temperatura maior que 2 é inválida")
    void temperatureTooHigh() throws Exception {
        LlmConfigurationProvider provider = mock(LlmConfigurationProvider.class);
        LlmConfig config = new LlmConfig(provider);
        setField(config, "temperature", 2.1);
        Set<ConstraintViolation<LlmConfig>> violations = validator.validate(config);
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("Temperatura 1.5 é válida")
    void temperatureValid() throws Exception {
        LlmConfigurationProvider provider = mock(LlmConfigurationProvider.class);
        LlmConfig config = new LlmConfig(provider);
        setField(config, "temperature", 1.5);
        Set<ConstraintViolation<LlmConfig>> violations = validator.validate(config);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("maxTokens zero é inválido")
    void maxTokensZero() throws Exception {
        LlmConfigurationProvider provider = mock(LlmConfigurationProvider.class);
        LlmConfig config = new LlmConfig(provider);
        setField(config, "maxTokens", 0);
        Set<ConstraintViolation<LlmConfig>> violations = validator.validate(config);
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("maxTokens positivo é válido")
    void maxTokensPositive() throws Exception {
        LlmConfigurationProvider provider = mock(LlmConfigurationProvider.class);
        LlmConfig config = new LlmConfig(provider);
        setField(config, "maxTokens", 100);
        Set<ConstraintViolation<LlmConfig>> violations = validator.validate(config);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("retryAttempts negativo é inválido")
    void retryNegative() throws Exception {
        LlmConfigurationProvider provider = mock(LlmConfigurationProvider.class);
        LlmConfig config = new LlmConfig(provider);
        setField(config, "retryAttempts", -1);
        Set<ConstraintViolation<LlmConfig>> violations = validator.validate(config);
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("Campo ollamaBaseUrl foi removido da configuração")
    void ollamaBaseUrlFieldRemoved() {
        boolean existe = Arrays.stream(LlmConfig.class.getDeclaredFields())
            .anyMatch(campo -> "ollamaBaseUrl".equals(campo.getName()));
        assertThat(existe)
            .as("O campo ollamaBaseUrl não deve existir após a desativação do Ollama")
            .isFalse();
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
