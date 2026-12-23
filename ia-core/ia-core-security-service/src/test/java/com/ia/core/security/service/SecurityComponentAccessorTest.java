package com.ia.core.security.service;

import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.log.operation.LogOperationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Testes unitários de {@link SecurityComponentAccessor}: acesso tipado aos
 * componentes de segurança com validação de nulidade.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityComponentAccessor")
class SecurityComponentAccessorTest {

    @Mock
    private AbstractSecuredBaseServiceConfig<String, com.ia.core.service.dto.DTO<?>> config;

    @Mock
    private CoreAuthorizationManager authorizationManager;

    @Mock
    private LogOperationService logOperationService;

    private SecurityComponentAccessor<String, com.ia.core.service.dto.DTO<?>> accessor;

    @BeforeEach
    void setUp() {
        accessor = new SecurityComponentAccessor<>(config);
    }

    @Test
    @DisplayName("Retorna o AuthorizationManager configurado")
    void getAuthorizationManager_configurado() {
        when(config.getAuthorizationManager()).thenReturn(authorizationManager);

        assertThat(accessor.getAuthorizationManager()).isSameAs(authorizationManager);
    }

    @Test
    @DisplayName("AuthorizationManager nulo é rejeitado")
    void getAuthorizationManager_nulo_deveFalhar() {
        assertThatThrownBy(accessor::getAuthorizationManager)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("AuthorizationManager");
    }

    @Test
    @DisplayName("Retorna o LogOperationService configurado")
    void getLogOperationService_configurado() {
        when(config.getLogOperationService()).thenReturn(logOperationService);

        assertThat(accessor.getLogOperationService()).isSameAs(logOperationService);
    }

    @Test
    @DisplayName("LogOperationService nulo é rejeitado")
    void getLogOperationService_nulo_deveFalhar() {
        assertThatThrownBy(accessor::getLogOperationService)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("LogOperationService");
    }
}
