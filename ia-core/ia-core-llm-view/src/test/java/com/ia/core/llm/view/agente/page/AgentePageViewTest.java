package com.ia.core.llm.view.agente.page;

import com.ia.core.llm.view.LlmVaadinViewTestBase;
import com.ia.core.llm.view.agente.AgenteManager;
import com.ia.core.llm.view.agente.form.AgenteFormView;
import com.ia.core.llm.view.agente.form.AgenteFormViewModel;
import com.ia.core.llm.view.agente.form.AgenteFormViewModelConfig;
import com.ia.core.llm.view.agente.list.AgenteListView;
import com.ia.core.security.view.log.operation.LogOperationManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da {@link AgentePageView}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AgentePageView")
class AgentePageViewTest extends LlmVaadinViewTestBase {

  @Mock
  private AgenteManager manager;

  @Mock
  private LogOperationManager logOperationManager;

  private AgentePageViewModel viewModel;
  private AgentePageView view;

  @BeforeEach
  void setUp() {
    viewModel = new AgentePageViewModel(new AgentePageViewModelConfig(manager, logOperationManager));
    view = new AgentePageView(viewModel, null);
    addToUI(view);
  }

  @Test
  @DisplayName("a página monta a lista de agentes")
  void deveMontarLista() {
    assertThat(view.getListView()).isInstanceOf(AgenteListView.class);
    assertThat(view.getViewModel()).isSameAs(viewModel);
  }

  @Test
  @DisplayName("createFormView cria o formulário de agente")
  void createFormView_deveCriar() {
    AgenteFormViewModel formViewModel = new AgenteFormViewModel(new AgenteFormViewModelConfig(false));
    formViewModel.setModel(viewModel.createNewObject());

    assertThat(view.createFormView(formViewModel)).isInstanceOf(AgenteFormView.class);
  }

  @Test
  @DisplayName("createListView cria a lista de agente")
  void createListView_deveCriar() {
    assertThat(view.createListView(viewModel.getListViewModel())).isInstanceOf(AgenteListView.class);
  }

  @Test
  @DisplayName("o histórico é visível e a página tem ações padrão")
  void acoesPadrao_devemSerCriadas() {
    assertThat(view.isHistoryVisible()).isTrue();
    assertThat(view.createDefaultPageActions()).isNotEmpty();
  }
}
