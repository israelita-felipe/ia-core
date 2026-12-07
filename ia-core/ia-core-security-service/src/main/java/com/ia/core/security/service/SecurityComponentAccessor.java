package com.ia.core.security.service;

import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.dto.DTO;
import lombok.RequiredArgsConstructor;

import java.io.Serializable;

/**
 * Acessor de componentes de segurança do serviço.
 * <p>
 * Fornece acesso tipado e seguro aos componentes de segurança
 * ({@link CoreAuthorizationManager}, {@link LogOperationService}) com
 * validação de nulidade.
 * </p>
 *
 * @param <T> Tipo de entidade
 * @param <D> Tipo de DTO
 * @author Israel Araújo
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class SecurityComponentAccessor<T extends Serializable, D extends DTO<?>> {

    private final AbstractSecuredBaseServiceConfig<T, D> config;

    /**
     * Obtém o gerenciador de autorização baseado em funcionalidades.
     *
     * @return {@link CoreAuthorizationManager}
     * @throws IllegalStateException se authorizationManager for nulo
     */
    public CoreAuthorizationManager getAuthorizationManager() {
        CoreAuthorizationManager manager = config.getAuthorizationManager();
        if (manager == null) {
            throw new IllegalStateException("AuthorizationManager não pode ser nulo");
        }
        return manager;
    }

    /**
     * Obtém o serviço de log de operações.
     *
     * @return {@link LogOperationService}
     * @throws IllegalStateException se logOperationService for nulo
     */
    public LogOperationService getLogOperationService() {
        LogOperationService service = config.getLogOperationService();
        if (service == null) {
            throw new IllegalStateException("LogOperationService não pode ser nulo");
        }
        return service;
    }
}