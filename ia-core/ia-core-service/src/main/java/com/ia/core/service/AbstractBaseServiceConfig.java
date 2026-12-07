package com.ia.core.service;

import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;

import java.io.Serializable;

/**
 * Configuração do serviço base. Responsabilidade: Encapsular todas
 * as dependências necessárias para o serviço.
 *
 * @param <T> {@link BaseEntity}
 * @param <D> {@link DTO}
 * @author Israel Araújo
 */
@RequiredArgsConstructor
public class AbstractBaseServiceConfig<T extends Serializable, D extends DTO<?>> {

    /**
     * Repositório para operações de persistência.
     */
    @Getter
    private final BaseEntityRepository<T> repository;

    /**
     * Mapper para transformação entidade-DTO.
     */
    @Getter
    private final Mapper<T, D> mapper;

    /**
     * Mapper para requisições de busca.
     */
    @Getter
    private final SearchRequestMapper searchRequestMapper;

    /**
     * Tradutor para mensagens e labels.
     */
    @Getter
    private final Translator translator;

    /**
     * Publicador de eventos de domínio (opcional).
     */
    @Getter
    private final ApplicationEventPublisher eventPublisher;
}