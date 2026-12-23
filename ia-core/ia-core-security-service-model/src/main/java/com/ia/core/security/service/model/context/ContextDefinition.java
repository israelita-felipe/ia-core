package com.ia.core.security.service.model.context;

import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.function.Function;

/**
 * Define um contexto de autorização: filtro aplicável e extrator de valor de uma entidade.
 */
@Builder(toBuilder = true)
@Data
@AllArgsConstructor
public class ContextDefinition<T> implements DTO<Serializable> {

    private FilterRequestDTO filter;

    private Function<T, Object> extractor;

    @Override
    public ContextDefinition<T> cloneObject() {
        return toBuilder().build();
    }

    /**
     * Executa matches.
     *
     * @param context contexto
     * @return matches
     */
    public boolean matches(ContextDefinition<T> context) {
        return this.filter.equals(context.filter);
    }

    /**
     * Compara esta definição com um filtro.
     *
     * @param filter filtro a comparar
     * @return {@code true} se os filtros forem iguais
     */
    public boolean matches(FilterRequestDTO filter) {
        return this.filter.equals(filter);
    }

    /**
     * Extrai o valor do contexto a partir da entidade.
     *
     * @param value entidade de origem
     * @return valor extraído
     */
    public Object extract(T value) {
        return this.extractor.apply(value);
    }
}
