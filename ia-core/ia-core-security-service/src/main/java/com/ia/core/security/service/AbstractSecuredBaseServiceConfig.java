package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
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
 * log de operações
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
        this.authorizationManager = authorizationManager;
        this.logOperationService = logOperationService;
    }
}