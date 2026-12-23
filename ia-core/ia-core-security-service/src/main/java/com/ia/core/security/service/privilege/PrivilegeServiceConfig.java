package com.ia.core.security.service.privilege;

import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.security.service.CrudSecuredBaseService.CrudSecuredBaseServiceConfig;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.context.ContextRegistry;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.user.UserPrivilegeMapper;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import lombok.Getter;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;
import com.ia.core.security.service.privilege.port.PrivilegeRepositoryPort;

/**
 * Classe que representa as configurações para privilege service.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a PrivilegeServiceConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

@Component
public class PrivilegeServiceConfig
    extends CrudSecuredBaseServiceConfig<Privilege, PrivilegeDTO> {
    @Getter
    private final UserPrivilegeMapper userPrivilegeMapper;
    /**
     * Registro dos provedores de contexto.
     */
    @Getter
    private final ContextRegistry contextRegistry;


    /**
     * Construtor completo para configuração do serviço seguro.
     *
     * @param repository           repositório da entidade
     * @param mapper               mapeador entre entidade e DTO
     * @param searchRequestMapper  mapeador de requisição de busca
     * @param translator           tradutor para internacionalização
     * @param authorizationManager gerenciador de autorização
     * @param logOperationService  serviço de operação de log
     * @param lgpdAuditHandler     handler LGPD para detecção de dados pessoais em DTOs
     * @param auditHandlerChain    cadeia de handlers de auditoria
     * @param iServiceValidators   lista de validadores
     * @param eventPublisher       publicador de eventos de aplicação
     * @param contextRegistry      registro dos provedores de contexto
     */
    /**
     * Construtor completo para configuração do serviço seguro.
     *
     * @param repository           repositório da entidade
     * @param mapper               mapeador entre entidade e DTO
     * @param searchRequestMapper  mapeador de requisição de busca
     * @param translator           tradutor para internacionalização
     * @param authorizationManager gerenciador de autorização
     * @param logOperationService  serviço de operação de log
     * @param lgpdAuditHandler     handler LGPD para detecção de dados pessoais em DTOs
     * @param auditHandlerChain    cadeia de handlers de auditoria
     * @param contextBuilder       builder para criar contextos de auditoria
     * @param iServiceValidators   lista de validadores
     * @param eventPublisher       publicador de eventos de aplicação
     */
    public PrivilegeServiceConfig(PrivilegeRepositoryPort repository, Mapper<Privilege, PrivilegeDTO> mapper, SearchRequestMapper searchRequestMapper, Translator translator, CoreAuthorizationManager authorizationManager, LogOperationService logOperationService, LgpdAuditHandler lgpdAuditHandler, AuditHandlerChain auditHandlerChain, ContextBuilder contextBuilder, List<IServiceValidator<PrivilegeDTO>> iServiceValidators, ApplicationEventPublisher eventPublisher, UserPrivilegeMapper userPrivilegeMapper, ContextRegistry contextRegistry) {
        super(repository, mapper, searchRequestMapper, translator, authorizationManager, logOperationService, lgpdAuditHandler, auditHandlerChain, contextBuilder, iServiceValidators, eventPublisher);
        this.userPrivilegeMapper = userPrivilegeMapper;
        this.contextRegistry = contextRegistry;
    }
}
