package com.ia.core.security.view.log.operation;

import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.security.service.model.log.operation.LogOperationDetailsDTO;
import com.ia.core.security.service.model.log.operation.OperationItemDetailsDTO;
import com.ia.core.security.service.model.user.UserDTO;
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
import com.ia.core.view.translator.CoreViewTranslator;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.Rendering;
import com.vaadin.flow.data.renderer.Renderer;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.internal.JacksonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import tools.jackson.databind.node.ObjectNode;

import java.time.LocalDateTime;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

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

  @Test
  @DisplayName("OperationItemDetailsListView traduz property pelo DTO de origem e mantém fallback")
  void deveTraduzirPropertyNaOperationItemDetailsListView() {
    CoreViewTranslator translator = new CoreViewTranslator("i18n/translations_security_service_model");
    UI.getCurrent().setLocale(Locale.of("pt", "BR"));
    when(i18nProvider.getTranslation(anyString(), any(Locale.class), any(Object[].class)))
        .thenAnswer(invocation -> {
          String key = invocation.getArgument(0);
          Locale locale = invocation.getArgument(1);
          return translator.getTranslation(key, locale);
        });

    OperationItemDetailsListViewModel viewModel = new OperationItemDetailsListViewModel(
        new OperationItemDetailsListViewModelConfig(true));
    OperationItemDetailsListView view = new OperationItemDetailsListView(viewModel);
    addToUI(view);

    OperationItemDetailsDTO translated = OperationItemDetailsDTO.builder()
        .property(UserDTO.CAMPOS.USER_NAME)
        .oldValue("antigo")
        .newValue("novo")
        .entityType(UserDTO.class.getCanonicalName())
        .build();
    OperationItemDetailsDTO fallback = OperationItemDetailsDTO.builder()
        .property(UserDTO.CAMPOS.USER_NAME)
        .oldValue("antigo")
        .newValue("novo")
        .entityType("User")
        .build();

    assertThat(view.getColumns()).hasSize(3);
    assertThat(view.getColumnByKey(OperationItemDetailsDTO.CAMPOS.PROPERTY)).isNotNull();
    assertThat(renderProperty(view, translated)).isEqualTo("Nome do usuário");
    assertThat(renderProperty(view, fallback)).isEqualTo(UserDTO.CAMPOS.USER_NAME);
  }

  @SuppressWarnings("unchecked")
  private String renderProperty(OperationItemDetailsListView view,
                                OperationItemDetailsDTO item) {
    Grid.Column<OperationItemDetailsDTO> column =
        view.getColumnByKey(OperationItemDetailsDTO.CAMPOS.PROPERTY);
    Renderer<OperationItemDetailsDTO> renderer = column.getRenderer();
    Rendering<OperationItemDetailsDTO> rendering =
        renderer.render(new Element("div"), null, "property-column");
    ObjectNode node = JacksonUtils.createObjectNode();
    rendering.getDataGenerator().orElseThrow().generateData(item, node);
    return node.properties().iterator().next().getValue().asString();
  }
}
