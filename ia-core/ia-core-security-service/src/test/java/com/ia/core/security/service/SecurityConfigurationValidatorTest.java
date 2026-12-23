package com.ia.core.security.service;

import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.log.operation.LogOperationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Testes unitários de {@link SecurityConfigurationValidator}: validação dos
 * componentes de segurança obrigatórios de um serviço seguro.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityConfigurationValidator")
class SecurityConfigurationValidatorTest {

    @Mock
    private AbstractSecuredBaseServiceConfig<String, com.ia.core.service.dto.DTO<?>> config;

    @Mock
    private CoreAuthorizationManager authorizationManager;

    @Mock
    private LogOperationService logOperationService;

    private SecurityConfigurationValidator<String, com.ia.core.service.dto.DTO<?>> validator;

    @BeforeEach
    void setUp() {
        validator = new SecurityConfigurationValidator<>(config);
    }

    @Test
    @DisplayName("Configuração nula é rejeitada")
    void configuracaoNula_deveFalhar() {
        SecurityConfigurationValidator<String, com.ia.core.service.dto.DTO<?>> semConfig =
            new SecurityConfigurationValidator<>(null);

        assertThatThrownBy(semConfig::validate)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("nula");
        assertThatThrownBy(semConfig::validateAuthorizationManager)
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("AuthorizationManager nulo é rejeitado")
    void authorizationManagerNulo_deveFalhar() {
        assertThatThrownBy(validator::validateAuthorizationManager)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("AuthorizationManager");
        assertThatThrownBy(validator::validate)
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("LogOperationService nulo é rejeitado")
    void logOperationServiceNulo_deveFalhar() {
        when(config.getAuthorizationManager()).thenReturn(authorizationManager);

        assertThatThrownBy(validator::validateLogOperationService)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("LogOperationService");
        assertThatThrownBy(validator::validate)
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Configuração completa não lança exceção")
    void configuracaoCompleta_valida() {
        when(config.getAuthorizationManager()).thenReturn(authorizationManager);
        when(config.getLogOperationService()).thenReturn(logOperationService);

        assertThatCode(validator::validate).doesNotThrowAnyException();
        assertThatCode(validator::validateAuthorizationManager).doesNotThrowAnyException();
        assertThatCode(validator::validateLogOperationService).doesNotThrowAnyException();
    }
}
