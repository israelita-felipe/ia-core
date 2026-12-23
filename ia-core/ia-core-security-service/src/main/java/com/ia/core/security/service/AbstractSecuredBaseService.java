package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.LgpdReadAuditSupport;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.AbstractBaseService;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;

import java.io.Serializable;
import com.ia.core.service.port.RepositoryPort;

/**
 * Classe base para um serviço com capacidades de segurança. Herda de
 * {@link AbstractBaseService} e adiciona funcionalidades de segurança: -
 * Gerenciamento de autorização baseado em funcionalidades - Gerenciamento de
 * logs de operações - Contexto de segurança dinâmico via estratégias Padrões
 * Aplicados: - Strategy Pattern: Diferentes tipos de contexto - Decorator
 * Pattern: Adicionar responsabilidades de segurança - SRP: Cada
 * responsabilidade em um serviço específico
 *
 * @param <T> {@link BaseEntity}
 * @param <D> {@link DTO}
 * @author Israel Araújo
 */
public abstract class AbstractSecuredBaseService<T extends BaseEntity, D extends DTO<?>>
    extends AbstractBaseService<T, D>
    implements BaseSecuredService<T, D> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AbstractSecuredBaseService.class);


    @Getter
    private final AbstractSecuredBaseServiceConfig<T, D> config;

    /**
     * Suporte à auditoria de leitura LGPD (opcional). Injetado pela
     * configuração Spring quando o bean está presente; testes que instanciam o
     * serviço diretamente podem defini-lo via
     * {@link #setLgpdReadAuditSupport(LgpdReadAuditSupport)}.
     */
    @Autowired(required = false)
    private LgpdReadAuditSupport lgpdReadAuditSupport;

    /**
     * Construtor que inicializa o serviço com configuração de segurança.
     *
     * @param config Configuração do serviço de segurança
     */
    public AbstractSecuredBaseService(AbstractSecuredBaseServiceConfig<T, D> config) {
        super(config);
        this.config = config;
    }

    /**
     * Obtém o gerenciador de autorização baseado em funcionalidades.
     *
     * @return {@link CoreAuthorizationManager}
     */
    @Override
    public CoreAuthorizationManager getAuthorizationManager() {
        return getConfig().getAuthorizationManager();
    }

    /**
     * Obtém o serviço de log de operações.
     *
     * @return {@link LogOperationService}
     */
    @Override
    public LogOperationService getLogOperationService() {
        return getConfig().getLogOperationService();
    }

    /**
     * Obtém o handler LGPD para detecção automática de dados pessoais em DTOs.
     *
     * @return {@link LgpdAuditHandler}
     */
    public LgpdAuditHandler getLgpdAuditHandler() {
        return getConfig().getLgpdAuditHandler();
    }

    /**
     * Obtém a cadeia de handlers de auditoria (LogOperation + LGPD).
     *
     * @return {@link AuditHandlerChain}
     */
    public AuditHandlerChain getAuditHandlerChain() {
        return getConfig().getAuditHandlerChain();
    }

    /**
     * Obtém o builder para criar contextos de auditoria com informações de usuário.
     *
     * @return {@link ContextBuilder}
     */
    public ContextBuilder getContextBuilder() {
        return getConfig().getContextBuilder();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Retorna o suporte injetado (pode ser {@code null} em contextos sem o
     * bean de auditoria de leitura).
     */
    @Override
    public LgpdReadAuditSupport getLgpdReadAuditSupport() {
        return lgpdReadAuditSupport;
    }

    /**
     * Define o suporte à auditoria de leitura LGPD (injeção opcional e testes).
     *
     * @param lgpdReadAuditSupport suporte à auditoria de leitura
     */
    public void setLgpdReadAuditSupport(LgpdReadAuditSupport lgpdReadAuditSupport) {
        this.lgpdReadAuditSupport = lgpdReadAuditSupport;
    }


    /**
     * Classe de configuração do serviço de segurança. Estende
     * {@link AbstractBaseServiceConfig} adicionando componentes de segurança: -
     * Gerenciador de autorização - Serviço de log de operações
     *
     * @param <T> {@link BaseEntity}
     * @param <D> {@link DTO}
     */
    public static class AbstractSecuredBaseServiceConfig<T extends Serializable, D extends DTO<?>>
        extends AbstractBaseService.AbstractBaseServiceConfig<T, D> {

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
         * @param lgpdAuditHandler     Handler LGPD para detecção de dados pessoais em DTOs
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
            this.lgpdAuditHandler = lgpdAuditHandler;
            this.auditHandlerChain = auditHandlerChain;
            this.contextBuilder = contextBuilder;
        }
    }
}
