package com.ia.core.security.service;

import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.dto.DTO;
import lombok.RequiredArgsConstructor;

import java.io.Serializable;

/**
 * Validador de configuração de serviços seguros.
 * <p>
 * Estende a validação base adicionando validação de componentes de segurança:
 * {@link CoreAuthorizationManager} e {@link LogOperationService}.
 * </p>
 *
 * @param <T> Tipo de entidade
 * @param <D> Tipo de DTO
 * @author Israel Araújo
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class SecurityConfigurationValidator<T extends Serializable, D extends DTO<?>> {

    private final AbstractSecuredBaseServiceConfig<T, D> config;

    /**
     * Valida se a configuração de segurança completa é válida.
     *
     * @throws IllegalStateException se configuração inválida
     */
    public void validate() {
        if (config == null) {
            throw new IllegalStateException("Configuração não pode ser nula");
        }

        validateAuthorizationManager();
        validateLogOperationService();
    }

    /**
     * Valida se o gerenciador de autorização está configurado.
     *
     * @throws IllegalStateException se authorizationManager for nulo
     */
    public void validateAuthorizationManager() {
        if (config.getAuthorizationManager() == null) {
            throw new IllegalStateException("AuthorizationManager não pode ser nulo");
        }
    }

    /**
     * Valida se o serviço de log de operações está configurado.
     *
     * @throws IllegalStateException se logOperationService for nulo
     */
    public void validateLogOperationService() {
        if (config.getLogOperationService() == null) {
            throw new IllegalStateException("LogOperationService não pode ser nulo");
        }
    }
}