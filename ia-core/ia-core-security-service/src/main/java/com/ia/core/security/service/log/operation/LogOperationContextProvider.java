package com.ia.core.security.service.log.operation;

import com.ia.core.model.filter.FieldType;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.context.AbstractContextProvider;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.security.service.model.log.operation.LogOperationTranslator;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Provedor de contexto de autorização para consultas de {@link com.ia.core.security.model.log.operation.LogOperation}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class LogOperationContextProvider extends AbstractContextProvider<LogOperation, LogOperationDTO> {

    public LogOperationContextProvider(BaseEntityRepository<LogOperation> repository, Mapper<LogOperation, LogOperationDTO> mapper, SearchRequestMapper searchRequestMapper) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return LogOperationTranslator.LOG_OPERATION;
    }

    @Override
    public List<ContextDefinition<LogOperationDTO>> getContextFilters() {
        return List.of(
            ContextDefinition.<LogOperationDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(LogOperationDTO.CAMPOS.TYPE)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(LogOperationDTO::getType)
                .build(),
            ContextDefinition.<LogOperationDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(LogOperationDTO.CAMPOS.VALUE_ID)
                    .fieldType(FieldType.LONG)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(LogOperationDTO::getValueId)
                .build(),
            ContextDefinition.<LogOperationDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(LogOperationDTO.CAMPOS.USER_CODE)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(LogOperationDTO::getUserCode)
                .build());
    }

}
