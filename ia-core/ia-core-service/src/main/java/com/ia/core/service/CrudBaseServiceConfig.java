package com.ia.core.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import lombok.Getter;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

/**
 * Configuração do serviço CRUD base. Estende {@link AbstractBaseServiceConfig}
 * adicionando validadores de negócio.
 *
 * @param <T> {@link BaseEntity}
 * @param <D> {@link DTO}
 * @author Israel Araújo
 */
public class CrudBaseServiceConfig<T extends BaseEntity, D extends DTO<T>>
    extends AbstractBaseServiceConfig<T, D> {

    /**
     * Validadores de negócio.
     */
    @Getter
    private final List<IServiceValidator<D>> validators;

    /**
     * Construtor da configuração do serviço CRUD.
     *
     * @param repository          Repositório de entidades
     * @param mapper              Mapper entidade-DTO
     * @param searchRequestMapper Mapper de requisição de busca
     * @param translator          Tradutor de mensagens
     * @param validators          Validadores de negócio
     * @param eventPublisher      Publicador de eventos (opcional)
     */
    public CrudBaseServiceConfig(BaseEntityRepository<T> repository,
                                 BaseEntityMapper<T, D> mapper,
                                 SearchRequestMapper searchRequestMapper,
                                 Translator translator,
                                 List<IServiceValidator<D>> validators,
                                 ApplicationEventPublisher eventPublisher) {
        super(repository, mapper, searchRequestMapper, translator,
            eventPublisher);
        this.validators = validators;
    }

    /**
     * Construtor simplificado sem eventPublisher.
     */
    public CrudBaseServiceConfig(BaseEntityRepository<T> repository,
                                 BaseEntityMapper<T, D> mapper,
                                 SearchRequestMapper searchRequestMapper,
                                 Translator translator,
                                 List<IServiceValidator<D>> validators) {
        this(repository, mapper, searchRequestMapper, translator, validators,
            null);
    }
}