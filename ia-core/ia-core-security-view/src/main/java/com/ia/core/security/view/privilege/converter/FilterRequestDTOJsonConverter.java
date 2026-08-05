package com.ia.core.security.view.privilege.converter;

import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.util.JsonUtil;
import com.vaadin.flow.data.binder.Result;
import com.vaadin.flow.data.binder.ValueContext;
import com.vaadin.flow.data.converter.Converter;

public class FilterRequestDTOJsonConverter implements Converter<FilterRequestDTO, String> {

    @Override
    public Result<String> convertToModel(FilterRequestDTO value, ValueContext context) {
        if (value == null ) {
            return Result.ok(null);
        }
        return Result.ok(JsonUtil.toJson(value));
    }

    @Override
    public FilterRequestDTO convertToPresentation(String value, ValueContext context) {
        if (value == null) {
            return null;
        }
        return JsonUtil.fromJson(value, FilterRequestDTO.class);
    }
}
