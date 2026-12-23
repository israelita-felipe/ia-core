package com.ia.core.security.view.privilege;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeOperationDTO;
import com.ia.core.security.service.model.role.RolePrivilegeDTO;
import com.ia.core.security.service.model.user.UserPrivilegeDTO;
import com.ia.core.security.view.role.privilege.form.RolePrivilegeFormView;
import com.ia.core.security.view.role.privilege.form.RolePrivilegeFormViewModel;
import com.ia.core.security.view.role.privilege.form.RolePrivilegeFormViewModelConfig;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.ia.core.security.view.user.privilege.form.UserPrivilegeFormView;
import com.ia.core.security.view.user.privilege.form.UserPrivilegeFormViewModel;
import com.ia.core.security.view.user.privilege.form.UserPrivilegeFormViewModelConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes dos formulários de privilégios de usuário e de papel.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Formulários de privilégio")
class PrivilegeFormViewsTest extends SecurityViewTestSupport {

  @Mock
  private PrivilegeManager privilegeManager;

  private PrivilegeDTO privilege;

  @BeforeEach
  void setUp() {
    privilege = PrivilegeDTO.builder().name("Usuario").build();
  }

  @Test
  @DisplayName("UserPrivilegeFormView renderiza as operações do privilégio")
  void userPrivilegeFormDeveRenderizar() {
    UserPrivilegeFormViewModel viewModel = new UserPrivilegeFormViewModel(
        new UserPrivilegeFormViewModelConfig(false, privilegeManager));
    viewModel.setModel(UserPrivilegeDTO.builder()
        .privilege(privilege)
        .operations(new HashSet<>(Set.of(PrivilegeOperationDTO.builder().build())))
        .build());

    UserPrivilegeFormView view = new UserPrivilegeFormView(viewModel, viewFactory);
    addToUI(view);

    assertThat(viewModel.getPrivilege()).isSameAs(privilege);
    assertThat(viewModel.getPrivilegeOperations()).hasSize(1);
    assertThat(viewModel.getPrivilegeOperationPageViewModel()).isNotNull();
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(view.createPrivilegeField("p", "a", PrivilegeDTO::getName, privilegeManager))
        .isNotNull();

    viewModel.setReadOnly(true);
    assertThat(viewModel.isReadOnly()).isTrue();
    assertThat(viewModel.getConfig()).isNotNull();
  }

  @Test
  @DisplayName("RolePrivilegeFormView renderiza as operações do privilégio")
  void rolePrivilegeFormDeveRenderizar() {
    RolePrivilegeFormViewModel viewModel = new RolePrivilegeFormViewModel(
        new RolePrivilegeFormViewModelConfig(false, privilegeManager));
    viewModel.setModel(RolePrivilegeDTO.builder()
        .privilege(privilege)
        .operations(new HashSet<>(Set.of(PrivilegeOperationDTO.builder().build())))
        .build());

    RolePrivilegeFormView view = new RolePrivilegeFormView(viewModel, viewFactory);
    addToUI(view);

    assertThat(viewModel.getPrivilege()).isSameAs(privilege);
    assertThat(viewModel.getPrivilegeOperations()).hasSize(1);
    assertThat(viewModel.getPrivilegeOperationPageViewModel()).isNotNull();
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(view.createPrivilegeField("p", "a", PrivilegeDTO::getName, privilegeManager))
        .isNotNull();

    viewModel.setReadOnly(true);
    assertThat(viewModel.isReadOnly()).isTrue();
    assertThat(viewModel.getConfig().getPrivilegeManager()).isSameAs(privilegeManager);
  }
}
