package com.ia.core.security.service.role;

import com.ia.core.model.filter.FieldType;
import com.ia.core.security.model.role.Role;
import com.ia.core.security.service.context.AbstractContextProvider;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.security.service.model.role.RoleDTO;
import com.ia.core.security.service.model.role.RoleTranslator;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Provedor de contexto de autorização para consultas de {@link com.ia.core.security.model.role.Role}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class RoleContextProvider extends AbstractContextProvider<Role, RoleDTO> {

    public RoleContextProvider(BaseEntityRepository<Role> repository, Mapper<Role, RoleDTO> mapper, SearchRequestMapper searchRequestMapper) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return RoleTranslator.ROLE;
    }

    @Override
    public List<ContextDefinition<RoleDTO>> getContextFilters() {
        return List.of(ContextDefinition.<RoleDTO>builder()
            .filter(FilterRequestDTO.builder()
                .key(RoleDTO.CAMPOS.NAME)
                .fieldType(FieldType.STRING)
                .operator(OperatorDTO.EQUAL)
                .build())
            .extractor(RoleDTO::getName)
            .build());
    }

}
