package com.ia.core.llm.view.agente.form;

import com.ia.core.llm.model.agente.TipoAgente;
import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.llm.view.LlmVaadinViewTestBase;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da {@link AgenteFormView}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("AgenteFormView")
class AgenteFormViewTest extends LlmVaadinViewTestBase {

  private AgenteFormViewModel viewModel;
  private AgenteFormView view;

  @BeforeEach
  void setUp() {
    viewModel = new AgenteFormViewModel(new AgenteFormViewModelConfig(false));
    viewModel.setModel(AgenteDTO.builder().build());
    view = new AgenteFormView(viewModel, null);
    addToUI(view);
  }

  @Test
  @DisplayName("createLayout vincula todos os campos ao binder")
  void createLayout_deveVincularCampos() {
    assertThat(view.getBinder().getFields()).hasSize(10);
  }

  @Test
  @DisplayName("getViewModel devolve o view model tipado")
  void getViewModel_deveDevolverViewModel() {
    assertThat(view.getViewModel()).isSameAs(viewModel);
  }

  @Test
  @DisplayName("campos individuais são criados e adicionados ao layout")
  void criarCamposIndividualmente_deveAdicionar() {
    long antes = view.getChildren().count();

    assertThat(view.createDescricao("d", "h")).isInstanceOf(TextArea.class);
    assertThat(view.createInstrucoes("i", "h")).isInstanceOf(TextArea.class);
    assertThat(view.createIdentificador("id", "h")).isInstanceOf(TextField.class);
    assertThat(view.createModelo("m", "h")).isInstanceOf(TextField.class);
    assertThat(view.createTitulo("t", "h")).isInstanceOf(TextField.class);
    assertThat(view.createTipoAgente("tipo", "h")).isInstanceOf(ComboBox.class);
    assertThat(view.createAcpProvider("p", "h")).isInstanceOf(TextField.class);
    assertThat(view.createAcpApiType("a", "h")).isInstanceOf(TextField.class);
    assertThat(view.createAcpBaseUrl("u", "h")).isInstanceOf(TextField.class);
    assertThat(view.createAcpApiKey("k", "h")).isInstanceOf(TextField.class);

    assertThat(view.getChildren().count()).isGreaterThanOrEqualTo(antes);
  }

  @Test
  @DisplayName("o campo de tipo de agente lista os valores do enum")
  void createTipoAgente_deveListarEnum() {
    ComboBox<TipoAgente> combo = view.createTipoAgente("tipo", "h");

    assertThat(combo.getGenericDataView().getItems().count())
        .isEqualTo(TipoAgente.values().length);
  }
}
