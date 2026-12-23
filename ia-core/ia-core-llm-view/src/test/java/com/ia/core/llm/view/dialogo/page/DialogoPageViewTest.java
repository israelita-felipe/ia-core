package com.ia.core.llm.view.dialogo.page;

import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.llm.service.model.dialogo.FlowMode;
import com.ia.core.view.CoreVaadinViewBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes da tela de diálogo LLM (camada Vaadin).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tela de diálogo LLM")
class DialogoPageViewTest extends CoreVaadinViewBase {

  @Mock
  private DialogoPageViewModel viewModel;

  private DialogoPageView view;

  @BeforeEach
  void setUp() {
    view = new DialogoPageView(viewModel);
    addToUI(view);
  }

  @Test
  @DisplayName("renderiza os componentes conforme especificado")
  void deveRenderizarComponentes() {
    assertThat(view.getTextoField()).isNotNull();
    assertThat(view.getFlowModeField().getValue()).isEqualTo(FlowMode.DIALOGO);
    assertThat(view.getEnviarButton()).isNotNull();
    assertThat(view.getRespostaField()).isNotNull();
  }

  @Test
  @DisplayName("aviso do entendimento aparece somente no modo ENTENDIMENTO")
  void aviso_deveRefletirModo() {
    assertThat(view.getAvisoField().getText()).isEmpty();

    view.getFlowModeField().setValue(FlowMode.ENTENDIMENTO);

    assertThat(view.getAvisoField().getText()).contains("não é exibida");
  }

  @Test
  @DisplayName("clicar em enviar sem resposta limpa o texto e a resposta")
  void enviarSemResultado_deveLimparCampos() {
    when(viewModel.enviar("Oi", FlowMode.DIALOGO)).thenReturn(null);
    view.getTextoField().setValue("Oi");

    view.getEnviarButton().click();

    assertThat(view.getRespostaField().getText()).isEmpty();
    assertThat(view.getTextoField().getValue()).isEmpty();
  }

  @Test
  @DisplayName("resposta nula do view model exibe vazio")
  void enviarComRespostaNula_deveExibirVazio() {
    when(viewModel.enviar("Oi", FlowMode.DIALOGO))
        .thenReturn(DialogoResponseDTO.builder().build());
    view.getTextoField().setValue("Oi");

    view.getEnviarButton().click();

    assertThat(view.getRespostaField().getText()).isEmpty();
  }

  @Test
  @DisplayName("clicar em enviar delega ao view model e exibe a resposta")
  void enviar_deveAtualizarResposta() {
    when(viewModel.enviar("Oi", FlowMode.DIALOGO))
        .thenReturn(DialogoResponseDTO.builder().resposta("Olá!").build());
    view.getTextoField().setValue("Oi");

    view.getEnviarButton().click();

    verify(viewModel).enviar("Oi", FlowMode.DIALOGO);
    assertThat(view.getRespostaField().getText()).isEqualTo("Olá!");
    assertThat(view.getTextoField().getValue()).isEmpty();
  }
}
