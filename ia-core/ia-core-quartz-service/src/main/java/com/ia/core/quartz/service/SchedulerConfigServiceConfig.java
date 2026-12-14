package com.ia.core.quartz.service;

import com.ia.core.quartz.model.scheduler.SchedulerConfig;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.security.service.CrudSecuredBaseService.CrudSecuredBaseServiceConfig;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.operation.AuditSink;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import lombok.Getter;
import org.quartz.Scheduler;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Classe que representa as configurações para scheduler config service.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a SchedulerConfigServiceConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

@Component
public class SchedulerConfigServiceConfig
    extends
    CrudSecuredBaseServiceConfig<SchedulerConfig, SchedulerConfigDTO> {
    /**
     * Prefixo das triggers
     */
    public static final String TRIGGER_SUFIX = "Trigger";
    /**
     * Grupo default do job
     */
    public static final String DEFAULT_JOB_GROUP = "FiCifModificationGroup";
    @Getter
    private final Scheduler quartzScheduler;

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
     * @param quartzScheduler      scheduler Quartz
     */
    public SchedulerConfigServiceConfig(BaseEntityRepository<SchedulerConfig> repository, Mapper<SchedulerConfig, SchedulerConfigDTO> mapper, SearchRequestMapper searchRequestMapper, Translator translator, CoreAuthorizationManager authorizationManager, LogOperationService logOperationService, AuditSink auditSink, LgpdAuditHandler lgpdAuditHandler, AuditHandlerChain auditHandlerChain, ContextBuilder contextBuilder, List<IServiceValidator<SchedulerConfigDTO>> iServiceValidators, ApplicationEventPublisher eventPublisher, Scheduler quartzScheduler) {
        super(repository, mapper, searchRequestMapper, translator, authorizationManager, logOperationService, auditSink, lgpdAuditHandler, auditHandlerChain, contextBuilder, iServiceValidators, eventPublisher);
        this.quartzScheduler = quartzScheduler;
    }


    @Override
    public SchedulerConfigRepository getRepository() {
        return (SchedulerConfigRepository) super.getRepository();
    }
}