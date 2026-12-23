package com.ia.core.security.service.context;

import com.ia.core.model.specification.SearchSpecification;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;

import java.io.Serializable;
import java.util.Collections;

/**
 * Base para provedores de contexto de autorização.
 * <p>
 * Resolve um filtro da requisição a partir das definições de contexto do provider.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@RequiredArgsConstructor
public abstract class AbstractContextProvider<T extends Serializable, D extends DTO<?>> implements ContextProvider<D> {

    private final BaseEntityRepository<T> repository;
    private final Mapper<T, D> mapper;
    private final SearchRequestMapper searchRequestMapper;


    /**
     * Executa from filtro.
     *
     * @param filter filtro
     * @return from filtro
     */
    public ContextDefinition<D> fromFilter(FilterRequestDTO filter) {
        return getContextFilters().stream().filter(definition -> definition.matches(filter)).findFirst().orElse(null);
    }

    @Override
    public Page<?> getContextValues(SearchRequestDTO request) {
        FilterRequestDTO context = request.getContext().stream().findFirst().orElseThrow(() -> new ServiceException("Context not found"));
        request = request.toBuilder().context(Collections.emptyList()).build();
        SearchSpecification<T> specification = new SearchSpecification<>(searchRequestMapper.toModel(request));
        return repository.findAll(specification, SearchSpecification.getPageable(request.getPage(), request.getSize())).map(entity -> fromFilter(context).extract(mapper.toDTO(entity)));
    }

}
