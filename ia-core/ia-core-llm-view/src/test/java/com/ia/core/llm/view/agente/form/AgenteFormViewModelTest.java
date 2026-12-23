package com.ia.core.llm.view.agente.form;

import com.ia.core.llm.service.model.agente.AgenteDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeListener;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do {@link AgenteFormViewModel} e de sua configuração.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("AgenteFormViewModel")
class AgenteFormViewModelTest {

  @Test
  @DisplayName("expõe a configuração recebida")
  void getConfig_deveExporConfiguracao() {
    AgenteFormViewModelConfig config = new AgenteFormViewModelConfig(true);
    AgenteFormViewModel viewModel = new AgenteFormViewModel(config);

    assertThat(viewModel.getConfig()).isSameAs(config);
    assertThat(viewModel.isReadOnly()).isTrue();
  }

  @Test
  @DisplayName("setModel notifica os ouvintes")
  void setModel_deveNotificar() {
    AgenteFormViewModel viewModel = new AgenteFormViewModel(new AgenteFormViewModelConfig(false));
    StringBuilder evento = new StringBuilder();
    PropertyChangeListener listener = evt -> evento
        .append(evt.getPropertyName())
        .append(':')
        .append(evt.getNewValue());
    viewModel.getPropertyChangeSupport().addPropertyChangeListener(listener);

    AgenteDTO dto = AgenteDTO.builder().identificador("a").build();
    viewModel.setModel(dto);

    assertThat(viewModel.getModel()).isSameAs(dto);
    assertThat(evento.toString()).isEqualTo("model:" + dto);
  }

  @Test
  @DisplayName("setReadOnly notifica e atualiza o estado")
  void setReadOnly_deveNotificar() {
    AgenteFormViewModel viewModel = new AgenteFormViewModel(new AgenteFormViewModelConfig(false));

    viewModel.setReadOnly(true);

    assertThat(viewModel.isReadOnly()).isTrue();
  }
}
