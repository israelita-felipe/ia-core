package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.log.operation.AuditSink;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.AbstractBaseServiceConfig;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import lombok.Getter;
import org.springframework.context.ApplicationEventPublisher;

import java.io.Serializable;

/**
 * Configuração do serviço seguro. Estende {@link AbstractBaseServiceConfig}
 * adicionando componentes de segurança: - Gerenciador de autorização - Serviço de
 * log de operações - Auditoria LGPD + Chain of Responsibility
 *
 * @param <T> {@link BaseEntity}
 * @param <D> {@link DTO}
 * @author Israel Araújo
 */
public class AbstractSecuredBaseServiceConfig<T extends Serializable, D extends DTO<?>>
    extends AbstractBaseServiceConfig<T, D> {

    /**
     * Gerenciador de autorização baseado em funcionalidades.
     */
    @Getter
    private final CoreAuthorizationManager authorizationManager;

    /**
     * Serviço para registrar operações no sistema.
     */
    @Getter
    private final LogOperationService logOperationService;

    /**
     * Porta de escrita de auditoria (porta de desacoplamento LGPD).
     * Usada pelo {@link com.ia.core.security.service.lgpd.LgpdAuditSinkDecorator}
     * quando LGPD está habilitado.
     */
    @Getter
    private final AuditSink auditSink;

    /**
     * Handler LGPD para detecção automática de dados pessoais via anotações
     * {@link com.ia.core.security.model.lgpd.annotations.LgpdPersonalData} e
     * {@link com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis} em DTOs.
     * Usado para disparar gravação de {@link com.ia.core.security.model.lgpd.LgpdAuditAccess}
     * quando uma operação de CRUD envolve tratamento de dado pessoal.
     */
    @Getter
    private final LgpdAuditHandler lgpdAuditHandler;

    /**
     * Cadeia de responsabilidade para handlers de auditoria (LogOperation + LGPD).
     */
    @Getter
    private final AuditHandlerChain auditHandlerChain;

    /**
     * Builder para criar instâncias de {@link AuditContext} com informações
     * de usuário extraídas do contexto de segurança (Spring Security + JWT).
     * Desacopla a criação do contexto de auditoria da lógica de negócio.
     */
    @Getter
    private final ContextBuilder contextBuilder;

    /**
     * Construtor da configuração de serviço de segurança.
     *
     * @param repository           Repositório de entidades
     * @param mapper               Mapper entidade-DTO
     * @param searchRequestMapper  Mapper de requisição de busca
     * @param translator           Tradutor de mensagens
     * @param authorizationManager Gerenciador de autorização
     * @param logOperationService  Serviço de log de operações
     * @param auditSink            Porta de escrita de auditoria (pode ser decorada com LGPD)
     * @param lgpdAuditHandler     Handler LGPD para detecção de dados pessoais em DTOs
     * @param auditHandlerChain    Cadeia de handlers de auditoria
     * @param contextBuilder       Builder para criar contextos de auditoria
     * @param eventPublisher       Publicador de eventos (opcional)
     */
    public AbstractSecuredBaseServiceConfig(BaseEntityRepository<T> repository,
                                            Mapper<T, D> mapper,
                                            SearchRequestMapper searchRequestMapper,
                                            Translator translator,
                                            CoreAuthorizationManager authorizationManager,
                                            LogOperationService logOperationService,
                                            AuditSink auditSink,
                                            LgpdAuditHandler lgpdAuditHandler,
                                            AuditHandlerChain auditHandlerChain,
                                            ContextBuilder contextBuilder,
                                            ApplicationEventPublisher eventPublisher) {
        super(repository, mapper, searchRequestMapper, translator,
            eventPublisher);
        if (authorizationManager == null) {
            throw new IllegalStateException(
                translator.getTranslation("security.service.authorization.manager.null"));
        }
        if (logOperationService == null) {
            throw new IllegalStateException(
                translator.getTranslation("security.service.log.operation.null"));
        }
        this.authorizationManager = authorizationManager;
        this.logOperationService = logOperationService;
        this.auditSink = auditSink;
        this.lgpdAuditHandler = lgpdAuditHandler;
        this.auditHandlerChain = auditHandlerChain;
        this.contextBuilder = contextBuilder;
    }
}