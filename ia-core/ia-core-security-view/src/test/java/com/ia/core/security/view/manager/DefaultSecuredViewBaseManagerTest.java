package com.ia.core.security.view.manager;

import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeUseCase;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes dos comportamentos padrão dos managers seguros de view.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("DefaultSecuredViewBaseManager")
class DefaultSecuredViewBaseManagerTest {

  private CoreSecurityAuthorizationManager authorizationManager;
  private PrivilegeUseCase useCase;
  private DefaultSecuredViewBaseManager<PrivilegeDTO> manager;

  @BeforeEach
  void setUp() {
    authorizationManager = mock(CoreSecurityAuthorizationManager.class);
    useCase = mock(PrivilegeUseCase.class);
    manager = new DefaultSecuredViewBaseManager<>(
        new DefaultSecuredViewBaseMangerConfig<>(useCase, authorizationManager)) {
      @Override
      public String getFunctionalityTypeName() {
        return "Privilegio";
      }
    };
  }

  @Test
  @DisplayName("delega as decisões de acesso ao gerenciador de autorização")
  void deveDelegarDecisoes() {
    when(authorizationManager.canRead(any(), any())).thenReturn(true);
    when(authorizationManager.canDelete(any(), any())).thenReturn(true);
    when(authorizationManager.canUpdate(any(), any())).thenReturn(true);
    when(authorizationManager.canCreate(any(), any())).thenReturn(true);
    SearchRequestDTO request = SearchRequestDTO.builder().build();
    PrivilegeDTO dto = PrivilegeDTO.builder().build();

    assertThat(manager.canCount(request)).isTrue();
    assertThat(manager.canList(request)).isTrue();
    assertThat(manager.canFind(1L)).isTrue();
    assertThat(manager.canDelete(1L)).isTrue();
    assertThat(manager.canEdit(dto)).isTrue();
    assertThat(manager.canInsert(dto)).isTrue();
  }

  @Test
  @DisplayName("nega as operações quando o gerenciador não autoriza")
  void deveNegarOperacoes() {
    when(authorizationManager.canRead(any(), any())).thenReturn(false);
    when(authorizationManager.canDelete(any(), any())).thenReturn(false);
    when(authorizationManager.canUpdate(any(), any())).thenReturn(false);
    when(authorizationManager.canCreate(any(), any())).thenReturn(false);

    assertThat(manager.canCount(SearchRequestDTO.builder().build())).isFalse();
    assertThat(manager.canList(SearchRequestDTO.builder().build())).isFalse();
    assertThat(manager.canFind(1L)).isFalse();
    assertThat(manager.canDelete(1L)).isFalse();
    assertThat(manager.canEdit(PrivilegeDTO.builder().build())).isFalse();
    assertThat(manager.canInsert(PrivilegeDTO.builder().build())).isFalse();
  }

  @Test
  @DisplayName("expõe caso de uso, configuração e gerenciador de autorização")
  void deveExporDependencias() {
    assertThat(manager.getUseCase()).isSameAs(useCase);
    assertThat(manager.getAuthorizationManager()).isSameAs(authorizationManager);
    assertThat(manager.getConfig()).isNotNull();
    assertThat(manager.registryFunctionalities(
        mock(com.ia.core.security.service.model.functionality.FunctionalityManager.class)))
        .isEqualTo(Set.<Functionality>of());
  }
}
