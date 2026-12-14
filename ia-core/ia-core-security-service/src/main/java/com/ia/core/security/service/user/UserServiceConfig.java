package com.ia.core.security.service.user;

import com.ia.core.security.model.user.User;
import com.ia.core.security.service.CrudSecuredBaseService.CrudSecuredBaseServiceConfig;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.log.operation.AuditSink;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserPasswordEncoder;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import lombok.Getter;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Classe que representa as configurações para user service.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a UserServiceConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

@Component
public class UserServiceConfig
    extends CrudSecuredBaseServiceConfig<User, UserDTO> {

    @Getter
    private final UserPasswordEncoder passwordEncoder;


    /**
     * Construtor completo para configuração do serviço seguro.
     *
     * @param repository           repositório da entidade
     * @param mapper               mapeador entre entidade e DTO
     * @param searchRequestMapper  mapeador de requisição de busca
     * @param translator           tradutor para internacionalização
     * @param authorizationManager gerenciador de autorização
     * @param logOperationService  serviço de operação de log
     * @param auditSink            porta de escrita de auditoria (pode ser decorada com LGPD)
     * @param lgpdAuditHandler     handler LGPD para detecção de dados pessoais em DTOs
     * @param auditHandlerChain    cadeia de handlers de auditoria
     * @param iServiceValidators   lista de validadores
     * @param eventPublisher       publicador de eventos de aplicação
     */
    public UserServiceConfig(BaseEntityRepository<User> repository, Mapper<User, UserDTO> mapper, SearchRequestMapper searchRequestMapper, Translator translator, CoreAuthorizationManager authorizationManager, LogOperationService logOperationService, AuditSink auditSink, LgpdAuditHandler lgpdAuditHandler, AuditHandlerChain auditHandlerChain, ContextBuilder contextBuilder, List<IServiceValidator<UserDTO>> iServiceValidators, ApplicationEventPublisher eventPublisher, UserPasswordEncoder passwordEncoder) {
        super(repository, mapper, searchRequestMapper, translator, authorizationManager, logOperationService, auditSink, lgpdAuditHandler, auditHandlerChain, contextBuilder, iServiceValidators, eventPublisher);
        this.passwordEncoder = passwordEncoder;
    }
}
