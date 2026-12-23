package com.ia.core.llm.view.ontologia.page;

import com.ia.core.llm.view.LlmVaadinViewTestBase;
import com.ia.core.llm.view.ontologia.OntologiaManager;
import com.ia.core.llm.view.ontologia.form.OntologiaFormView;
import com.ia.core.llm.view.ontologia.form.OntologiaFormViewModel;
import com.ia.core.llm.view.ontologia.form.OntologiaFormViewModelConfig;
import com.ia.core.llm.view.ontologia.list.OntologiaListView;
import com.ia.core.security.view.log.operation.LogOperationManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da {@link OntologiaPageView}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OntologiaPageView")
class OntologiaPageViewTest extends LlmVaadinViewTestBase {

  @Mock
  private OntologiaManager manager;

  @Mock
  private LogOperationManager logOperationManager;

  private OntologiaPageViewModel viewModel;
  private OntologiaPageView view;

  @BeforeEach
  void setUp() {
    viewModel = new OntologiaPageViewModel(
        new OntologiaPageViewModelConfig(manager, logOperationManager));
    view = new OntologiaPageView(viewModel, null);
    addToUI(view);
  }

  @Test
  @DisplayName("a página monta a lista de ontologias")
  void deveMontarLista() {
    assertThat(view.getListView()).isInstanceOf(OntologiaListView.class);
    assertThat(view.getViewModel()).isSameAs(viewModel);
  }

  @Test
  @DisplayName("createFormView cria o formulário de ontologia")
  void createFormView_deveCriar() {
    OntologiaFormViewModel formViewModel =
        new OntologiaFormViewModel(new OntologiaFormViewModelConfig(false, manager));
    formViewModel.setModel(viewModel.createNewObject());

    assertThat(view.createFormView(formViewModel)).isInstanceOf(OntologiaFormView.class);
  }

  @Test
  @DisplayName("createListView cria a lista de ontologia")
  void createListView_deveCriar() {
    assertThat(view.createListView(viewModel.getListViewModel()))
        .isInstanceOf(OntologiaListView.class);
  }

  @Test
  @DisplayName("o histórico é visível e a página tem ações padrão")
  void acoesPadrao_devemSerCriadas() {
    assertThat(view.isHistoryVisible()).isTrue();
    assertThat(view.createDefaultPageActions()).isNotEmpty();
  }
}
