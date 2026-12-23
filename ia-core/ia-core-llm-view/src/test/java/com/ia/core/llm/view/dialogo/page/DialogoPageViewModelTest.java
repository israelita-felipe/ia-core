package com.ia.core.llm.view.dialogo.page;

import com.ia.core.llm.service.model.dialogo.DialogoRequestDTO;
import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.llm.service.model.dialogo.FlowMode;
import com.ia.core.llm.view.dialogo.DialogoManager;
import com.ia.core.view.CoreVaadinManagerBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes Vaadin do {@link DialogoPageViewModel} (fluxo base F1).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Diálogo - fluxo base")
class DialogoPageViewModelTest extends CoreVaadinManagerBase {

  @Mock
  private DialogoManager manager;

  private DialogoPageViewModel viewModel;

  @BeforeEach
  void setUp() {
    viewModel = new DialogoPageViewModel(manager);
  }

  @Test
  @DisplayName("enviar delega ao manager com texto, sessão e modo")
  void enviar_deveDelegarAoManager() {
    when(manager.dialogar(any(DialogoRequestDTO.class)))
        .thenReturn(DialogoResponseDTO.builder().resposta("Olá!").build());

    DialogoResponseDTO result = viewModel.enviar("Oi", FlowMode.DIALOGO);

    ArgumentCaptor<DialogoRequestDTO> captor = ArgumentCaptor.forClass(DialogoRequestDTO.class);
    verify(manager).dialogar(captor.capture());
    DialogoRequestDTO request = captor.getValue();
    assertThat(request.getTexto()).isEqualTo("Oi");
    assertThat(request.getSessionId()).isNotBlank();
    assertThat(request.getFlowMode()).isEqualTo(FlowMode.DIALOGO);
    assertThat(result.getResposta()).isEqualTo("Olá!");
  }

  @Test
  @DisplayName("modo nulo usa DIALOGO")
  void enviar_semModo_usaDialogo() {
    viewModel.enviar("Oi", null);

    ArgumentCaptor<DialogoRequestDTO> captor = ArgumentCaptor.forClass(DialogoRequestDTO.class);
    verify(manager).dialogar(captor.capture());
    assertThat(captor.getValue().getFlowMode()).isEqualTo(FlowMode.DIALOGO);
  }

  @Test
  @DisplayName("modo ENTENDIMENTO é enviado ao manager")
  void enviar_modoEntendimento_deveSerEnviado() {
    viewModel.enviar("Oi", FlowMode.ENTENDIMENTO);

    ArgumentCaptor<DialogoRequestDTO> captor = ArgumentCaptor.forClass(DialogoRequestDTO.class);
    verify(manager).dialogar(captor.capture());
    assertThat(captor.getValue().getFlowMode()).isEqualTo(FlowMode.ENTENDIMENTO);
  }

  @Test
  @DisplayName("modo CONSTRUCAO é enviado ao manager")
  void enviar_modoConstrucao_deveSerEnviado() {
    viewModel.enviar("Quero modelar escalas", FlowMode.CONSTRUCAO);

    ArgumentCaptor<DialogoRequestDTO> captor = ArgumentCaptor.forClass(DialogoRequestDTO.class);
    verify(manager).dialogar(captor.capture());
    assertThat(captor.getValue().getFlowMode()).isEqualTo(FlowMode.CONSTRUCAO);
  }

  @Test
  @DisplayName("a sessão é estável entre turnos")
  void sessionId_deveSerEstavel() {
    String sessionId = viewModel.getSessionId();
    viewModel.enviar("Primeira", FlowMode.DIALOGO);
    viewModel.enviar("Segunda", FlowMode.DIALOGO);

    ArgumentCaptor<DialogoRequestDTO> captor = ArgumentCaptor.forClass(DialogoRequestDTO.class);
    verify(manager, org.mockito.Mockito.times(2)).dialogar(captor.capture());
    assertThat(captor.getAllValues()).allMatch(r -> sessionId.equals(r.getSessionId()));
  }

  @Test
  @DisplayName("readOnly reflete o estado definido")
  void readOnly_deveRefletir() {
    viewModel.setReadOnly(true);
    assertThat(viewModel.isReadOnly()).isTrue();
  }
}
