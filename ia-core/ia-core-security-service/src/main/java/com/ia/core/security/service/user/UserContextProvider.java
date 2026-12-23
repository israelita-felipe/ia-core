package com.ia.core.security.service.user;

import com.ia.core.model.filter.FieldType;
import com.ia.core.security.model.user.User;
import com.ia.core.security.service.context.AbstractContextProvider;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserTranslator;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Provedor de contexto de autorização para consultas de {@link com.ia.core.security.model.user.User}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class UserContextProvider extends AbstractContextProvider<User, UserDTO> {
    
    public UserContextProvider(BaseEntityRepository<User> repository, Mapper<User, UserDTO> mapper, SearchRequestMapper searchRequestMapper) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return UserTranslator.USER;
    }

    @Override
    public List<ContextDefinition<UserDTO>> getContextFilters() {
        return List.of(ContextDefinition.<UserDTO>builder()
            .filter(FilterRequestDTO.builder()
                .key(UserDTO.CAMPOS.USER_NAME)
                .fieldType(FieldType.STRING)
                .operator(OperatorDTO.EQUAL)
                .build())
            .extractor(UserDTO::getUserName)
            .build());
    }

}
