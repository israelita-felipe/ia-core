package com.ia.core.llm.view.ontologia.form;

import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.view.ontologia.OntologiaManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do {@link OntologiaFormViewModel} e de sua configuração.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OntologiaFormViewModel")
class OntologiaFormViewModelTest {

  @Mock
  private OntologiaManager manager;

  @Test
  @DisplayName("expõe a configuração e o manager")
  void getConfig_deveExporConfiguracao() {
    OntologiaFormViewModelConfig config = new OntologiaFormViewModelConfig(false, manager);
    OntologiaFormViewModel viewModel = new OntologiaFormViewModel(config);

    assertThat(viewModel.getConfig()).isSameAs(config);
    assertThat(viewModel.getConfig().getOntologiaManager()).isSameAs(manager);
  }

  @Test
  @DisplayName("modelo é lido e escrito")
  void model_deveSerLidoEEscrito() {
    OntologiaFormViewModel viewModel =
        new OntologiaFormViewModel(new OntologiaFormViewModelConfig(false, manager));
    OntologiaDTO dto = OntologiaDTO.builder().nome("Onto").build();

    viewModel.setModel(dto);

    assertThat(viewModel.getModel()).isSameAs(dto);
  }
}
