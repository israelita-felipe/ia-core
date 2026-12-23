package com.ia.core.security.service.context;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.FieldType;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.security.model.privilege.PrivilegeType;
import com.ia.core.security.model.role.Role;
import com.ia.core.security.model.user.User;
import com.ia.core.security.service.log.operation.LogOperationContextProvider;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.role.RoleDTO;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.privilege.PrivilegeContextProvider;
import com.ia.core.security.service.role.RoleContextProvider;
import com.ia.core.security.service.user.UserContextProvider;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Testes dos {@link ContextProvider} concretos: nome do contexto, filtros
 * expostos e extratores de valor.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("ContextProviders")
class ContextProvidersTest {

    @SuppressWarnings("unchecked")
    private static <T extends BaseEntity, D extends com.ia.core.service.dto.DTO<?>> Mapper<T, D> mapper() {
        return mock(Mapper.class);
    }

    @SuppressWarnings("unchecked")
    private static <T extends BaseEntity> BaseEntityRepository<T> repository() {
        return mock(BaseEntityRepository.class);
    }

    private static SearchRequestMapper searchRequestMapper() {
        return mock(SearchRequestMapper.class);
    }

    private static Object extractor(List<? extends ContextDefinition<?>> definitions, String key) {
        return definitions.stream().filter(d -> key.equals(d.getFilter().getKey())).findFirst().orElseThrow();
    }

    @Nested
    @DisplayName("PrivilegeContextProvider")
    class PrivilegeProvider {

        @Test
        @DisplayName("Expõe nome do contexto, filtros e extratores")
        void provider() {
            PrivilegeContextProvider provider = new PrivilegeContextProvider(
                repository(), mapper(), searchRequestMapper());

            assertThat(provider.getContextName()).isEqualTo("privilege");
            List<ContextDefinition<PrivilegeDTO>> definitions = provider.getContextFilters();
            assertThat(definitions).extracting(d -> d.getFilter().getKey())
                .containsExactlyInAnyOrder(PrivilegeDTO.CAMPOS.NAME, PrivilegeDTO.CAMPOS.TYPE);
            assertThat(definitions).extracting(d -> d.getFilter().getFieldType())
                .containsExactlyInAnyOrder(FieldType.STRING, FieldType.ENUM);
            assertThat(definitions).extracting(d -> d.getFilter().getOperator())
                .containsOnly(OperatorDTO.EQUAL);

            PrivilegeDTO dto = PrivilegeDTO.builder()
                .name("ADMIN")
                .type(PrivilegeType.SYSTEM)
                .build();
            assertThat(((ContextDefinition<PrivilegeDTO>) extractor(definitions, PrivilegeDTO.CAMPOS.NAME)).extract(dto))
                .isEqualTo("ADMIN");
            assertThat(((ContextDefinition<PrivilegeDTO>) extractor(definitions, PrivilegeDTO.CAMPOS.TYPE)).extract(dto))
                .isEqualTo("SYSTEM");
            dto.setType(null);
            assertThat(((ContextDefinition<PrivilegeDTO>) extractor(definitions, PrivilegeDTO.CAMPOS.TYPE)).extract(dto))
                .isNull();
        }
    }

    @Nested
    @DisplayName("RoleContextProvider")
    class RoleProvider {

        @Test
        @DisplayName("Expõe nome do contexto, filtro e extrator")
        void provider() {
            RoleContextProvider provider = new RoleContextProvider(
                repository(), mapper(), searchRequestMapper());

            assertThat(provider.getContextName()).isEqualTo("role");
            List<ContextDefinition<RoleDTO>> definitions = provider.getContextFilters();
            assertThat(definitions).hasSize(1);
            assertThat(definitions.getFirst().getFilter().getKey()).isEqualTo(RoleDTO.CAMPOS.NAME);
            assertThat(definitions.getFirst().getFilter().getFieldType()).isEqualTo(FieldType.STRING);

            RoleDTO dto = RoleDTO.builder().name("ADMIN").build();
            assertThat(definitions.getFirst().extract(dto)).isEqualTo("ADMIN");
        }
    }

    @Nested
    @DisplayName("UserContextProvider")
    class UserProvider {

        @Test
        @DisplayName("Expõe nome do contexto, filtro e extrator")
        void provider() {
            UserContextProvider provider = new UserContextProvider(
                repository(), mapper(), searchRequestMapper());

            assertThat(provider.getContextName()).isEqualTo("user");
            List<ContextDefinition<UserDTO>> definitions = provider.getContextFilters();
            assertThat(definitions).hasSize(1);
            assertThat(definitions.getFirst().getFilter().getKey()).isEqualTo(UserDTO.CAMPOS.USER_NAME);

            UserDTO dto = UserDTO.builder().userName("joao").build();
            assertThat(definitions.getFirst().extract(dto)).isEqualTo("joao");
        }
    }

    @Nested
    @DisplayName("LogOperationContextProvider")
    class LogOperationProvider {

        @Test
        @DisplayName("Expõe nome do contexto, filtros e extratores")
        void provider() {
            LogOperationContextProvider provider = new LogOperationContextProvider(
                repository(), mapper(), searchRequestMapper());

            assertThat(provider.getContextName()).isEqualTo("log.operation");
            List<ContextDefinition<LogOperationDTO>> definitions = provider.getContextFilters();
            assertThat(definitions).extracting(d -> d.getFilter().getKey())
                .containsExactlyInAnyOrder(
                    LogOperationDTO.CAMPOS.TYPE,
                    LogOperationDTO.CAMPOS.VALUE_ID,
                    LogOperationDTO.CAMPOS.USER_CODE);

            LogOperationDTO dto = LogOperationDTO.builder()
                .type("UserDTO")
                .valueId(7L)
                .userCode("joao")
                .build();
            assertThat(((ContextDefinition<LogOperationDTO>) extractor(definitions, LogOperationDTO.CAMPOS.TYPE)).extract(dto))
                .isEqualTo("UserDTO");
            assertThat(((ContextDefinition<LogOperationDTO>) extractor(definitions, LogOperationDTO.CAMPOS.VALUE_ID)).extract(dto))
                .isEqualTo(7L);
            assertThat(((ContextDefinition<LogOperationDTO>) extractor(definitions, LogOperationDTO.CAMPOS.USER_CODE)).extract(dto))
                .isEqualTo("joao");
        }
    }

    @Test
    @DisplayName("Os filtros usam os tipos de campo declarados")
    void tiposDeCampo() {
        LogOperationContextProvider provider = new LogOperationContextProvider(
            repository(), mapper(), searchRequestMapper());

        assertThat(provider.getContextFilters())
            .extracting(d -> d.getFilter().getFieldType())
            .containsExactly(FieldType.STRING, FieldType.LONG, FieldType.STRING);
    }

    @Test
    @DisplayName("As entidades de contexto referenciadas são BaseEntity")
    void entidades() {
        assertThat(LogOperation.class).isAssignableTo(BaseEntity.class);
        assertThat(Privilege.class).isAssignableTo(BaseEntity.class);
        assertThat(Role.class).isAssignableTo(BaseEntity.class);
        assertThat(User.class).isAssignableTo(BaseEntity.class);
    }
}
