package com.ia.core.llm.service.dialogo;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.dialogo.DialogoRequestDTO;
import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.llm.service.model.dialogo.FlowMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de lógica do {@link DialogoService} (F1/F2/F3).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Fluxo de diálogo LLM")
class DialogoServiceTest {

  @Mock
  private LlmChatService llmChatService;

  @Mock
  private EntendimentoOntologiaService entendimentoOntologiaService;

  @Mock
  private ConstrucaoOntologiaService construcaoOntologiaService;

  private DialogoService service;

  @BeforeEach
  void setUp() {
    service = new DialogoService(llmChatService, entendimentoOntologiaService,
        construcaoOntologiaService);
  }

  private LlmChatResponseDTO resposta(String texto) {
    return LlmChatResponseDTO.builder().sessionId("s1").resposta(texto).build();
  }

  @Test
  @DisplayName("requisição nula é rejeitada")
  void dialogar_nulo_deveFalhar() {
    assertThatThrownBy(() -> service.dialogar(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  @DisplayName("modo DIALOGO delega ao chat com system prompt")
  void dialogar_dialogo_comSystemPrompt() {
    when(llmChatService.askWithSystemPrompt(eq("Oi"), eq("seja direto"), eq("s1")))
        .thenReturn(resposta("Olá"));

    DialogoResponseDTO dto = service.dialogar(DialogoRequestDTO.builder()
        .texto("Oi").sessionId("s1").systemPrompt("seja direto").build());

    assertThat(dto.getResposta()).isEqualTo("Olá");
    assertThat(dto.getFlowMode()).isEqualTo(FlowMode.DIALOGO);
    verify(llmChatService).askWithSystemPrompt("Oi", "seja direto", "s1");
  }

  @Test
  @DisplayName("modo ENTENDIMENTO usa a ontologia como contexto e não a devolve")
  void dialogar_entendimento_naoDeveExporOntologia() {
    when(entendimentoOntologiaService.getContextoAtual("s1"))
        .thenReturn("Class: Assunto");
    when(llmChatService.askWithSystemPrompt(eq("Oi"), anyString(), eq("s1")))
        .thenReturn(resposta("Olá"));

    DialogoResponseDTO dto = service.dialogar(DialogoRequestDTO.builder()
        .texto("Oi").sessionId("s1").flowMode(FlowMode.ENTENDIMENTO).build());

    ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
    verify(llmChatService).askWithSystemPrompt(eq("Oi"), prompt.capture(), eq("s1"));
    assertThat(prompt.getValue()).contains("Class: Assunto");
    assertThat(dto.getResposta()).isEqualTo("Olá");
    assertThat(dto.toString()).doesNotContain("Class: Assunto");
    verify(entendimentoOntologiaService).atualizar("s1", "Oi", "Olá");
  }

  @Test
  @DisplayName("modo CONSTRUCAO delega ao serviço de construção e devolve a mensagem")
  void dialogar_construcao() {
    when(construcaoOntologiaService.conversar("s1", "Quero escalas"))
        .thenReturn(ResultadoConstrucaoOntologiaDTO.builder()
            .jobId("s1").status("EM_ANDAMENTO").mensagem("Vamos começar").build());

    DialogoResponseDTO dto = service.dialogar(DialogoRequestDTO.builder()
        .texto("Quero escalas").sessionId("s1").flowMode(FlowMode.CONSTRUCAO).build());

    assertThat(dto.getFlowMode()).isEqualTo(FlowMode.CONSTRUCAO);
    assertThat(dto.getResposta()).isEqualTo("Vamos começar");
    verify(construcaoOntologiaService).conversar("s1", "Quero escalas");
  }
}
