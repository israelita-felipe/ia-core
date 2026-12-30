package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.AbstractBaseServiceConfig;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import lombok.Getter;
import org.springframework.context.ApplicationEventPublisher;

import java.io.Serializable;
import com.ia.core.service.port.RepositoryPort;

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
     * @param auditHandlerChain    Cadeia de handlers de auditoria
     * @param contextBuilder       Builder para criar contextos de auditoria
     * @param eventPublisher       Publicador de eventos (opcional)
     */
    public AbstractSecuredBaseServiceConfig(RepositoryPort<T, Long> repository,
                                            Mapper<T, D> mapper,
                                            SearchRequestMapper searchRequestMapper,
                                            Translator translator,
                                            CoreAuthorizationManager authorizationManager,
                                            LogOperationService logOperationService,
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
        this.auditHandlerChain = auditHandlerChain;
        this.contextBuilder = contextBuilder;
    }
}