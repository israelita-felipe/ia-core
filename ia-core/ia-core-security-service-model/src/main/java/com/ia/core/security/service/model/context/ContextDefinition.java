package com.ia.core.security.service.model.context;

import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.function.Function;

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

    public boolean matches(ContextDefinition<T> context) {
        return this.filter.equals(context.filter);
    }

    public boolean matches(FilterRequestDTO filter) {
        return this.filter.equals(filter);
    }

    public Object extract(T value) {
        return this.extractor.apply(value);
    }
}
