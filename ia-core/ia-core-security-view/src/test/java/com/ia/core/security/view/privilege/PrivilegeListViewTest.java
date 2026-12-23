package com.ia.core.security.view.privilege;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.view.privilege.list.PrivilegeListView;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes da lista de privilégios.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("PrivilegeListView")
class PrivilegeListViewTest extends SecurityViewTestSupport {

  @Test
  @DisplayName("cria as colunas configuradas")
  void deveCriarColunas() {
    @SuppressWarnings("unchecked")
    IListViewModel<PrivilegeDTO> viewModel = mock(IListViewModel.class);
    when(viewModel.getType()).thenReturn(PrivilegeDTO.class);

    PrivilegeListView view = new PrivilegeListView(viewModel);

    addToUI(view);

    assertThat(view.getColumns()).hasSize(2);
  }
}
