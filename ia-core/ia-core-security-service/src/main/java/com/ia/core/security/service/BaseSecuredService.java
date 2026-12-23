package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.service.authorization.HasAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.service.BaseService;
import com.ia.core.service.dto.DTO;

import java.io.Serializable;

/**
 * Interface base para serviços seguros com controle de autorização e contexto.
 * <p>
 * Esta interface estende {@link BaseService} adicionando funcionalidades de
 * segurança, autorização e gerenciamento de contexto. Serviços que implementam
 * esta interface possuem controle de acesso baseado em funcionalidades,
 * contextos de autorização e permissões granulares.
 * <p>
 * Principais responsabilidades:
 * <ul>
 *   <li>Gerenciamento de funcionalidades do sistema</li>
 *   <li>Controle de contexto de autorização</li>
 *   <li>Registro de operações e auditoria</li>
 *   <li>Gerenciamento de autorizações</li>
 * </ul>
 *
 * @param <T> tipo da entidade que estende {@link BaseEntity}
 * @param <D> tipo do DTO que estende {@link DTO}
 * @author Israel Araújo
 * @see BaseService
 * @see HasFunctionality
 * @see HasLogOperation
 * @see HasAuthorizationManager
 * @since 1.0.0
 */
public interface BaseSecuredService<T extends Serializable, D extends DTO<?>>
    extends BaseService<T, D>, HasFunctionality, HasLogOperation,
    HasAuthorizationManager {

    /**
     * Obtém a cadeia de handlers de auditoria (LogOperation + LGPD).
     *
     * @return {@link AuditHandlerChain}
     */
    AuditHandlerChain getAuditHandlerChain();

    /**
     * Obtém o builder para criar contextos de auditoria com informações de usuário.
     *
     * @return {@link ContextBuilder}
     */
    ContextBuilder getContextBuilder();

    /**
     * Obtém o suporte à auditoria de acesso de leitura LGPD.
     * <p>
     * Implementações sem o suporte (ou serviços fora da hierarquia
     * {@link AbstractSecuredBaseService}) retornam {@code null} e a leitura
     * permanece sem auditoria, como antes da change de auditoria de leitura.
     *
     * @return {@link com.ia.core.security.service.lgpd.LgpdReadAuditSupport},
     * ou {@code null} quando indisponível
     */
    default com.ia.core.security.service.lgpd.LgpdReadAuditSupport getLgpdReadAuditSupport() {
        return null;
    }
}

