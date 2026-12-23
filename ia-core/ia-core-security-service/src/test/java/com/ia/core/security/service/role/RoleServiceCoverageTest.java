package com.ia.core.security.service.role;

import com.ia.core.model.filter.FilterRequest;
import com.ia.core.model.filter.Operator;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.privilege.PrivilegeOperation;
import com.ia.core.security.model.privilege.PrivilegeOperationContext;
import com.ia.core.security.model.role.Role;
import com.ia.core.security.model.role.RolePrivilege;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.role.RoleTranslator;
import com.ia.core.security.service.model.user.UserRoleDTO;
import com.ia.core.security.service.user.UserRoleMapper;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import com.ia.core.security.service.role.port.RoleRepositoryPort;

/**
 * Testes complementares de {@link RoleService}: sincronização de associações e
 * listagem de vínculos usuário-papel.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RoleService")
class RoleServiceCoverageTest {

    @Mock
    private RoleRepositoryPort repository;

    @Mock
    private RoleMapper roleMapper;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    @Mock
    private Translator translator;

    @Mock
    private CoreAuthorizationManager authorizationManager;

    @Mock
    private LogOperationService logOperationService;

    @Mock
    private UserRoleMapper userRoleMapper;

    private RoleService service;

    @BeforeEach
    void setUp() {
        RoleServiceConfig config = new RoleServiceConfig(
            repository, roleMapper, searchRequestMapper, translator, authorizationManager,
            logOperationService, null, null, null, List.of(), null, userRoleMapper);
        service = new RoleService(config);
    }

    @Test
    @DisplayName("synchronize sem privilégios retorna o modelo")
    void synchronizeSemPrivilegios() throws com.ia.core.service.exception.ServiceException {
        Role role = new Role();
        role.setPrivileges(null);

        assertThat(service.synchronize(role)).isSameAs(role);
    }

    @Test
    @DisplayName("synchronize conecta papel, operações e contextos")
    void synchronizeCompleto() throws com.ia.core.service.exception.ServiceException {
        Role role = new Role();
        PrivilegeOperationContext context = PrivilegeOperationContext.builder()
            .contextKey("filial").build();
        PrivilegeOperation operation = PrivilegeOperation.builder()
            .operation(OperationEnum.READ)
            .context(Set.of(context))
            .build();
        RolePrivilege privilege = RolePrivilege.builder()
            .operations(Set.of(operation))
            .build();
        role.setPrivileges(new HashSet<>(Set.of(privilege)));

        Role result = service.synchronize(role);

        assertThat(result).isSameAs(role);
        assertThat(privilege.getRole()).isSameAs(role);
        assertThat(context.getPrivilegeOperation()).isSameAs(operation);
    }

    @Test
    @DisplayName("synchronize tolera operações vazias e contextos nulos")
    void synchronizeComOperacoesNulas() throws com.ia.core.service.exception.ServiceException {
        Role role = new Role();
        RolePrivilege semOperacoes = RolePrivilege.builder().operations(Set.of()).build();
        PrivilegeOperation semContexto = PrivilegeOperation.builder()
            .operation(OperationEnum.READ)
            .context(null)
            .build();
        RolePrivilege comOperacaoSemContexto = RolePrivilege.builder()
            .operations(Set.of(semContexto))
            .build();
        role.setPrivileges(new HashSet<>(Set.of(semOperacoes, comOperacaoSemContexto)));

        assertThat(service.synchronize(role)).isSameAs(role);
    }

    @Test
    @DisplayName("findAllUserRoles rejeita request nulo")
    void findAllUserRolesRequestNulo() {
        assertThatThrownBy(() -> service.findAllUserRoles(null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("findAllUserRoles filtra filtros incompletos e mapeia os papéis")
    void findAllUserRoles() {
        Role role = new Role();
        role.setId(1L);
        UserRoleDTO userRole = new UserRoleDTO();
        when(authorizationManager.canRead(any(), any())).thenReturn(true);
        SearchRequest request = SearchRequest.builder()
            .page(0)
            .size(10)
            .filters(List.of(
                FilterRequest.builder().key("name").operator(Operator.EQUAL).build(),
                FilterRequest.builder().operator(Operator.EQUAL).build()))
            .build();
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(request);
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(role)));
        when(userRoleMapper.toDTO(role)).thenReturn(userRole);

        Page<UserRoleDTO> result = service.findAllUserRoles(SearchRequestDTO.builder().build());

        assertThat(result.getContent()).containsExactly(userRole);
    }

    @Test
    @DisplayName("findAllUserRoles sem autorização retorna página vazia")
    void findAllUserRolesSemAutorizacao() {
        when(authorizationManager.canRead(any(), any())).thenReturn(false);

        Page<UserRoleDTO> result = service.findAllUserRoles(SearchRequestDTO.builder().build());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findAllUserRoles mantém filtros nulos como null")
    void findAllUserRolesFiltrosNulos() {
        Role role = new Role();
        UserRoleDTO userRole = new UserRoleDTO();
        when(authorizationManager.canRead(any(), any())).thenReturn(true);
        SearchRequest request = org.mockito.Mockito.mock(SearchRequest.class);
        when(request.getFilters()).thenReturn(null);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(request);
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(role)));
        when(userRoleMapper.toDTO(role)).thenReturn(userRole);

        Page<UserRoleDTO> result = service.findAllUserRoles(SearchRequestDTO.builder().build());

        assertThat(result.getContent()).containsExactly(userRole);
    }

    @Test
    @DisplayName("getFunctionalityTypeName retorna o nome do papel")
    void functionalityTypeName() {
        assertThat(service.getFunctionalityTypeName()).isEqualTo(RoleTranslator.ROLE);
    }
}
