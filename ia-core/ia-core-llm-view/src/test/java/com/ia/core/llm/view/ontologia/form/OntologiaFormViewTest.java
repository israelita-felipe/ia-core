package com.ia.core.llm.view.ontologia.form;

import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.view.LlmVaadinViewTestBase;
import com.ia.core.llm.view.ontologia.OntologiaManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da {@link OntologiaFormView}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OntologiaFormView")
class OntologiaFormViewTest extends LlmVaadinViewTestBase {

  @Mock
  private OntologiaManager manager;

  private OntologiaFormViewModel viewModel;
  private OntologiaFormView view;

  @BeforeEach
  void setUp() {
    viewModel = new OntologiaFormViewModel(new OntologiaFormViewModelConfig(false, manager));
    viewModel.setModel(OntologiaDTO.builder().build());
    view = new OntologiaFormView(viewModel, null);
    addToUI(view);
  }

  @Test
  @DisplayName("vincula os quatro campos ao binder")
  void deveVincularCampos() {
    assertThat(view.getBinder().getFields()).hasSize(4);
  }

  @Test
  @DisplayName("o view model mantém o manager na configuração")
  void getViewModel_deveExporConfig() {
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(viewModel.getConfig().getOntologiaManager()).isSameAs(manager);
  }

  @Test
  @DisplayName("o modelo é acessível pelo binder")
  void binder_deveUsarModelo() {
    OntologiaDTO dto = OntologiaDTO.builder().iri("http://x").nome("X").build();

    viewModel.setModel(dto);

    assertThat(view.getBinder().getBean().getModel()).isSameAs(dto);
  }
}
