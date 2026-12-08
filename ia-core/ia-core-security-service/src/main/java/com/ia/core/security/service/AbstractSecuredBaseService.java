package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.AbstractBaseService;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import lombok.Getter;
import org.springframework.context.ApplicationEventPublisher;

import java.io.Serializable;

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
         * Construtor da configuração de serviço de segurança.
         *
         * @param repository           Repositório de entidades
         * @param mapper               Mapper entidade-DTO
         * @param searchRequestMapper  Mapper de requisição de busca
         * @param translator           Tradutor de mensagens
         * @param authorizationManager Gerenciador de autorização
         * @param logOperationService  Serviço de log de operações
         * @param eventPublisher       Publicador de eventos (opcional)
         */
        public AbstractSecuredBaseServiceConfig(BaseEntityRepository<T> repository,
                                                Mapper<T, D> mapper,
                                                SearchRequestMapper searchRequestMapper,
                                                Translator translator,
                                                CoreAuthorizationManager authorizationManager,
                                                LogOperationService logOperationService,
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
        }
    }
}
