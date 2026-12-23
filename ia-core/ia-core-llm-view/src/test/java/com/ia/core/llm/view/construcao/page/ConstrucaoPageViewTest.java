package com.ia.core.llm.view.construcao.page;

import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.ontologia.EstatisticasOntologiaDTO;
import com.ia.core.view.CoreVaadinViewBase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes da tela de construção de ontologia (camada Vaadin).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tela de construção de ontologia")
class ConstrucaoPageViewTest extends CoreVaadinViewBase {

  @Mock
  private ConstrucaoPageViewModel viewModel;

  private ConstrucaoPageView view;

  @BeforeEach
  void setUp() {
    view = new ConstrucaoPageView(viewModel);
    addToUI(view);
  }

  private ResultadoConstrucaoOntologiaDTO resultado(String status, String mensagem) {
    return ResultadoConstrucaoOntologiaDTO.builder()
        .jobId("job-1")
        .status(status)
        .mensagem(mensagem)
        .statistics(EstatisticasOntologiaDTO.builder()
            .axiomCount(2).iterationsUsed(1).build())
        .build();
  }

  @Test
  @DisplayName("renderiza os controles do job")
  void deveRenderizarControles() {
    assertThat(view.getDominioField()).isNotNull();
    assertThat(view.getMensagemField()).isNotNull();
    assertThat(view.getIniciarButton()).isNotNull();
    assertThat(view.getEnviarButton()).isNotNull();
    assertThat(view.getCancelarButton()).isNotNull();
    assertThat(view.getProgressoField().getText()).contains("Inicie um job");
  }

  @Test
  @DisplayName("iniciar exibe job, status, axiomas e turnos")
  void iniciar_deveExibirProgresso() {
    when(viewModel.iniciar("igreja")).thenReturn(resultado("EM_ANDAMENTO", "Vamos começar"));
    view.getDominioField().setValue("igreja");

    view.getIniciarButton().click();

    String texto = view.getProgressoField().getText();
    assertThat(texto).contains("job-1", "EM_ANDAMENTO", "axiomas: 2", "turnos: 1", "Vamos começar");
  }

  @Test
  @DisplayName("enviar e cancelar delegam ao view model")
  void enviarECancelar_devemDelegar() {
    when(viewModel.enviar("Quero escalas")).thenReturn(resultado("EM_ANDAMENTO", "ok"));
    when(viewModel.cancelar()).thenReturn(resultado("CANCELADO", "cancelado"));
    view.getMensagemField().setValue("Quero escalas");

    view.getEnviarButton().click();
    view.getCancelarButton().click();

    verify(viewModel).enviar("Quero escalas");
    verify(viewModel).cancelar();
    assertThat(view.getProgressoField().getText()).contains("CANCELADO");
  }

  @Test
  @DisplayName("sem job, enviar exibe aviso")
  void enviarSemJob_deveExibirAviso() {
    view.getMensagemField().setValue("x");
    when(viewModel.enviar("x")).thenReturn(null);

    view.getEnviarButton().click();

    assertThat(view.getProgressoField().getText()).contains("Inicie um job");
  }

  @Test
  @DisplayName("resultado sem estatísticas exibe axiomas e turnos zerados e erro")
  void iniciarSemEstatisticas_deveExibirZeros() {
    view.getDominioField().setValue("igreja");
    when(viewModel.iniciar("igreja")).thenReturn(ResultadoConstrucaoOntologiaDTO.builder()
        .jobId("job-2")
        .status("ERRO")
        .errorMessage("falha")
        .build());

    view.getIniciarButton().click();

    String texto = view.getProgressoField().getText();
    assertThat(texto).contains("job-2", "ERRO", "axiomas: 0", "turnos: 0", "erro: falha");
  }

  @Test
  @DisplayName("atualizar progresso delega ao view model")
  void atualizar_deveDelegar() {
    when(viewModel.atualizarProgresso()).thenReturn(resultado("EM_ANDAMENTO", "ok"));

    button("Atualizar progresso").click();

    verify(viewModel).atualizarProgresso();
    assertThat(view.getProgressoField().getText()).contains("EM_ANDAMENTO");
  }

  private Button button(String text) {
    return descendants(view, Button.class).stream()
        .filter(b -> text.equals(b.getText()))
        .findFirst()
        .orElseThrow();
  }

  private static <T extends Component> List<T> descendants(Component root, Class<T> type) {
    List<T> result = new ArrayList<>();
    collect(root, type, result);
    return result;
  }

  private static <T extends Component> void collect(Component component, Class<T> type, List<T> result) {
    if (type.isInstance(component)) {
      result.add(type.cast(component));
    }
    component.getChildren().forEach(child -> collect(child, type, result));
  }
}
