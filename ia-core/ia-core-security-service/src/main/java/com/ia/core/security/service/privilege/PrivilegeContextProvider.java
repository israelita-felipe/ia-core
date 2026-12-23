package com.ia.core.security.service.privilege;

import com.ia.core.model.filter.FieldType;
import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.security.service.context.AbstractContextProvider;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeTranslator;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Provedor de contexto de autorização para consultas de {@link com.ia.core.security.model.privilege.Privilege}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class PrivilegeContextProvider extends AbstractContextProvider<Privilege, PrivilegeDTO> {

    public PrivilegeContextProvider(BaseEntityRepository<Privilege> repository, Mapper<Privilege, PrivilegeDTO> mapper, SearchRequestMapper searchRequestMapper) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return PrivilegeTranslator.PRIVILEGE;
    }

    @Override
    public List<ContextDefinition<PrivilegeDTO>> getContextFilters() {
        return List.of(
            ContextDefinition.<PrivilegeDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(PrivilegeDTO.CAMPOS.NAME)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(PrivilegeDTO::getName)
                .build(),
            ContextDefinition.<PrivilegeDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(PrivilegeDTO.CAMPOS.TYPE)
                    .fieldType(FieldType.ENUM)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(dto -> dto.getType() != null ? dto.getType().name() : null)
                .build());
    }

}
