package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.log.operation.AuditSink;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

/**
 * Configuração padrão reutilizável para serviços {@link CrudSecuredBaseService}.
 * <p>
 * Elimina a necessidade de criar subclasses de {@link CrudSecuredBaseService.CrudSecuredBaseServiceConfig}
 * que apenas repassam parâmetros ao construtor da superclasse sem adicionar
 * campos ou lógica própria.
 *
 * @param <T> tipo da entidade
 * @param <D> tipo do DTO
 * @author Israel Araújo
 * @since 1.0.0
 */
public class DefaultCrudSecuredBaseServiceConfig<T extends BaseEntity, D extends DTO<?>>
    extends CrudSecuredBaseService.CrudSecuredBaseServiceConfig<T, D> {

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
     * @param contextBuilder       builder para criar contextos de auditoria
     * @param iServiceValidators   lista de validadores
     * @param eventPublisher       publicador de eventos de aplicação
     */
    public DefaultCrudSecuredBaseServiceConfig(BaseEntityRepository<T> repository, Mapper<T, D> mapper, SearchRequestMapper searchRequestMapper, Translator translator, CoreAuthorizationManager authorizationManager, LogOperationService logOperationService, AuditSink auditSink, LgpdAuditHandler lgpdAuditHandler, AuditHandlerChain auditHandlerChain, ContextBuilder contextBuilder, List<IServiceValidator<D>> iServiceValidators, ApplicationEventPublisher eventPublisher) {
        super(repository, mapper, searchRequestMapper, translator, authorizationManager, logOperationService, auditSink, lgpdAuditHandler, auditHandlerChain, contextBuilder, iServiceValidators, eventPublisher);
    }
}