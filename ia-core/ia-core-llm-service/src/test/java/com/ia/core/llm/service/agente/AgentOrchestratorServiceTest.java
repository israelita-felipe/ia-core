package com.ia.core.llm.service.agente;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.config.LlmModuleProperties;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.session.AgentConfirmationDTO;
import com.ia.core.llm.service.model.session.AgentSessionRequestDTO;
import com.ia.core.llm.service.model.session.AgentSessionResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgentOrchestratorServiceTest {

  @Mock
  private LlmChatService llmChatService;

  @Mock
  private LlmConfigurationProvider llmConfigurationProvider;

  private AgentOrchestratorService service;

  @BeforeEach
  void setUp() {
    LlmModuleProperties properties = new LlmModuleProperties();
    properties.getAgent().setOrchestratorId("orquestrador-teste");
    lenient().when(llmConfigurationProvider.getLlmModuleProperties()).thenReturn(properties);
    service = new AgentOrchestratorService(llmChatService, llmConfigurationProvider);
  }

  private LlmChatResponseDTO resposta(String texto) {
    return LlmChatResponseDTO.builder().resposta(texto).build();
  }

  @Test
  @DisplayName("run sem confirmação retorna resposta direta")
  void runSemConfirmacao() {
    when(llmChatService.askWithSystemPrompt(eq("mensagem"), anyString(), eq("sid")))
        .thenReturn(resposta("resposta direta"));

    AgentSessionResponseDTO response = service.run(
        AgentSessionRequestDTO.builder().sessionId("sid").userMessage("mensagem").build());

    assertThat(response.getSessionId()).isEqualTo("sid");
    assertThat(response.getMessage()).isEqualTo("resposta direta");
    assertThat(response.isPendingConfirmation()).isFalse();
  }

  @Test
  @DisplayName("run gera sessionId quando não informado")
  void runSemSessionId() {
    when(llmChatService.askWithSystemPrompt(eq("mensagem"), anyString(), anyString()))
        .thenReturn(resposta("ok"));

    AgentSessionResponseDTO response = service.run(
        AgentSessionRequestDTO.builder().userMessage("mensagem").build());

    assertThat(response.getSessionId()).isNotBlank();
  }

  @Test
  @DisplayName("run marca confirmação pendente quando a resposta contém [[CONFIRM]]")
  void runComConfirmacaoPendente() {
    when(llmChatService.askWithSystemPrompt(eq("mensagem"), anyString(), eq("sid")))
        .thenReturn(resposta("[[CONFIRM]] deseja continuar?"));

    AgentSessionResponseDTO response = service.run(
        AgentSessionRequestDTO.builder().sessionId("sid").userMessage("mensagem").build());

    assertThat(response.isPendingConfirmation()).isTrue();
  }

  @Test
  @DisplayName("confirm de sessão inexistente informa expiração")
  void confirmSessaoInexistente() {
    AgentSessionResponseDTO response = service.confirm(
        AgentConfirmationDTO.builder().sessionId("nao-existe").confirmed(true).build());

    assertThat(response.getMessage()).contains("expirada");
    assertThat(response.isPendingConfirmation()).isFalse();
  }

  @Test
  @DisplayName("confirm não confirmado cancela a ação")
  void confirmCancelado() {
    when(llmChatService.askWithSystemPrompt(eq("mensagem"), anyString(), eq("sid")))
        .thenReturn(resposta("[[CONFIRM]] deseja continuar?"));
    service.run(AgentSessionRequestDTO.builder().sessionId("sid").userMessage("mensagem").build());

    AgentSessionResponseDTO response = service.confirm(
        AgentConfirmationDTO.builder().sessionId("sid").confirmed(false).build());

    assertThat(response.getMessage()).contains("cancelada");
    assertThat(response.isPendingConfirmation()).isFalse();
  }

  @Test
  @DisplayName("confirm confirmado reexecuta com a mensagem pendente")
  void confirmConfirmadoReexecuta() {
    when(llmChatService.askWithSystemPrompt(eq("mensagem"), anyString(), eq("sid")))
        .thenReturn(resposta("[[CONFIRM]] deseja continuar?"));
    when(llmChatService.askWithSystemPrompt(eq("pode continuar"), anyString(), eq("sid")))
        .thenReturn(resposta("feito"));
    service.run(AgentSessionRequestDTO.builder().sessionId("sid").userMessage("mensagem").build());

    AgentSessionResponseDTO response = service.confirm(
        AgentConfirmationDTO.builder().sessionId("sid").confirmed(true).userMessage("pode continuar").build());

    assertThat(response.getMessage()).isEqualTo("feito");
    verify(llmChatService).askWithSystemPrompt(eq("pode continuar"), anyString(), eq("sid"));
  }

  @Test
  @DisplayName("confirm confirmado sem mensagem reusa a mensagem original")
  void confirmConfirmadoSemMensagem() {
    when(llmChatService.askWithSystemPrompt(eq("mensagem original"), anyString(), eq("sid")))
        .thenReturn(resposta("[[CONFIRM]] deseja continuar?"));
    service.run(AgentSessionRequestDTO.builder().sessionId("sid").userMessage("mensagem original").build());
    when(llmChatService.askWithSystemPrompt(eq("mensagem original"), anyString(), eq("sid")))
        .thenReturn(resposta("feito"));

    AgentSessionResponseDTO response = service.confirm(
        AgentConfirmationDTO.builder().sessionId("sid").confirmed(true).build());

    assertThat(response.getMessage()).isEqualTo("feito");
  }
}
