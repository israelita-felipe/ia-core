package com.ia.core.security.view.log.operation;

import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.security.service.model.log.operation.LogOperationDetailsDTO;
import com.ia.core.security.view.log.operation.form.LogOperationDetailsFormView;
import com.ia.core.security.view.log.operation.form.LogOperationDetailsFormViewModel;
import com.ia.core.security.view.log.operation.form.LogOperationFormView;
import com.ia.core.security.view.log.operation.form.LogOperationFormViewModel;
import com.ia.core.security.view.log.operation.list.AuditOperationListView;
import com.ia.core.security.view.log.operation.list.AuditOperationListViewModel;
import com.ia.core.security.view.log.operation.list.AuditOperationListViewModelConfig;
import com.ia.core.security.view.log.operation.list.LogOperationListView;
import com.ia.core.security.view.log.operation.list.LogOperationListViewModel;
import com.ia.core.security.view.log.operation.list.LogOperationListViewModelConfig;
import com.ia.core.security.view.log.operation.list.OperationItemDetailsListView;
import com.ia.core.security.view.log.operation.list.OperationItemDetailsListViewModel;
import com.ia.core.security.view.log.operation.list.OperationItemDetailsListViewModelConfig;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;

/**
 * Testes das views e view models de log de operações.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Views de log de operação")
class LogOperationViewsTest extends SecurityViewTestSupport {

  @Mock
  private LogOperationManager logOperationManager;

  private LogOperationDTO log;

  /**
   * Subclasse que expõe a criação da view de detalhes.
   */
  private static class TestLogOperationListView extends LogOperationListView {

    TestLogOperationListView(LogOperationListViewModel viewModel) {
      super(viewModel);
    }

    LogOperationFormView details(LogOperationDTO item) {
      return createDetails(item);
    }
  }

  /**
   * Subclasse que expõe a criação da view de detalhes de auditoria.
   */
  private static class TestAuditOperationListView extends AuditOperationListView {

    TestAuditOperationListView(AuditOperationListViewModel viewModel) {
      super(viewModel);
    }

    LogOperationFormView details(LogOperationDTO item) {
      return createDetails(item);
    }
  }

  @BeforeEach
  void setUpLog() {
    log = LogOperationDTO.builder()
        .userName("Usuario")
        .userCode("u1")
        .type("Usuario")
        .valueId(1L)
        .operation(OperationEnum.UPDATE)
        .oldValue("{\"nome\":\"antigo\"}")
        .newValue("{\"nome\":\"novo\"}")
        .dateTimeOperation(LocalDateTime.now())
        .build();
    lenient().when(logOperationManager.findAll(any(SearchRequestDTO.class)))
        .thenReturn(Page.empty());
    lenient().when(logOperationManager.count(any(SearchRequestDTO.class))).thenReturn(0);
  }

  @Test
  @DisplayName("LogOperationListView renderiza e atualiza o filtro de log")
  void deveConstruirLogOperationListView() {
    LogOperationListViewModel viewModel = new LogOperationListViewModel(
        new LogOperationListViewModelConfig(true, logOperationManager));

    TestLogOperationListView view = new TestLogOperationListView(viewModel);
    addToUI(view);

    viewModel.refreshLog(LogOperationDTO.class, 1L);

    assertThat(view.details(log)).isNotNull();
    assertThat(view.getColumns()).hasSize(3);
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(viewModel.getLogSearchRequest().getFilters()).hasSize(2);
  }

  @Test
  @DisplayName("AuditOperationListView renderiza e atualiza o filtro de auditoria")
  void deveConstruirAuditOperationListView() {
    AuditOperationListViewModel viewModel = new AuditOperationListViewModel(
        new AuditOperationListViewModelConfig(false, logOperationManager));

    TestAuditOperationListView view = new TestAuditOperationListView(viewModel);
    addToUI(view);

    viewModel.refreshAudit("u1");

    assertThat(view.details(log)).isNotNull();
    assertThat(view.getColumns()).hasSize(3);
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(viewModel.getAuditSearchRequest().getFilters()).hasSize(1);
  }

  @Test
  @DisplayName("LogOperationFormView exibe os dados do log")
  void deveConstruirLogOperationFormView() {
    LogOperationFormViewModel viewModel = new LogOperationFormViewModel(
        new FormViewModelConfig<>(true));
    viewModel.setModel(log);

    LogOperationFormView view = new LogOperationFormView(viewModel, viewFactory);
    addToUI(view);

    assertThat(viewModel.getOperations()).containsExactly(OperationEnum.UPDATE);
    assertThat(viewModel.getLogOperationDetailsViewModel()).isNotNull();

    viewModel.setReadOnly(false);
    assertThat(viewModel.isReadOnly()).isFalse();
  }

  @Test
  @DisplayName("LogOperationDetailsFormView exibe os itens alterados")
  void deveConstruirLogOperationDetailsFormView() {
    LogOperationDetailsFormViewModel viewModel = new LogOperationDetailsFormViewModel(
        new FormViewModelConfig<>(false));
    viewModel.setModel(new LogOperationDetailsDTO(log));

    LogOperationDetailsFormView view = new LogOperationDetailsFormView(viewModel,
        viewFactory);
    addToUI(view);

    assertThat(viewModel.getLogOperationItensDetails()).isNotEmpty();
    assertThat(viewModel.getLogOperationItemDetailsListViewModel()).isNotNull();
    viewModel.setReadOnly(true);
    assertThat(viewModel.isReadOnly()).isTrue();
  }

  @Test
  @DisplayName("OperationItemDetailsListView renderiza a lista de detalhes")
  void deveConstruirOperationItemDetailsListView() {
    OperationItemDetailsListViewModel viewModel = new OperationItemDetailsListViewModel(
        new OperationItemDetailsListViewModelConfig(true));

    OperationItemDetailsListView view = new OperationItemDetailsListView(viewModel);
    addToUI(view);

    assertThat(view.getColumns()).hasSize(3);
  }
}
