package com.ia.core.llm.service.chat;

import com.ia.core.llm.model.prompt.FinalidadePromptEnum;
import com.ia.core.llm.service.acp.AcpClient;
import com.ia.core.llm.service.model.acp.AcpChatRequest;
import com.ia.core.llm.service.model.acp.AcpChatResponse;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.chat.ToolInvocationDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.llm.service.model.tool.LlmToolDTO;
import com.ia.core.llm.service.session.LlmSessionService;
import com.ia.core.llm.service.template.PromptTemplateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para {@link LlmChatService} adaptados para usar
 * {@link AcpClient} em vez de {@code LLMCommunicator}.
 * <p>
 * Verifica RN001 (sessão automática) e RN002 (formato de resposta texto/JSON).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmChatService
 * @see AcpClient
 */
@ExtendWith(MockitoExtension.class)
class LlmChatServiceTest {

    @Mock
    private LlmSessionService llmSessionService;

    @Mock
    private AcpClient acpClient;

    @Mock
    private PromptTemplateService promptTemplateService;

    @InjectMocks
    private LlmChatService service;

    private LlmSessionDTO sessionDTO;

    @BeforeEach
    void setUp() {
        sessionDTO = LlmSessionDTO.builder()
            .id(1L)
            .sessionId("sid")
            .tipoSessao("CHAT")
            .status("ATIVA")
            .usuarioId("u")
            .build();
    }

    private AcpChatResponse resposta(String textoResposta) {
        return AcpChatResponse.builder()
            .resposta(textoResposta)
            .sessionId("sid")
            .modelo("llama3")
            .tempoExecucao(100L)
            .build();
    }

    @Test
    @DisplayName("ask com sucesso")
    void ask_sucesso() {
        when(llmSessionService.findBySessionId("sid")).thenReturn(Optional.of(sessionDTO));
        when(llmSessionService.ensureSessionExists("sid", "sistema")).thenReturn(sessionDTO);
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(resposta("resposta do LLM"));

        LlmChatResponseDTO result = service.ask("texto", "sid", null);

        assertThat(result).isNotNull();
        assertThat(result.getSessionId()).isEqualTo("sid");
        assertThat(result.getResposta()).isEqualTo("resposta do LLM");
    }

    @Test
    @DisplayName("ask com texto null lança NPE")
    void askNullTexto() {
        assertThatThrownBy(() -> service.ask(null, "sid", null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("ask com sessionId null lança NPE")
    void askNullSession() {
        assertThatThrownBy(() -> service.ask("texto", null, null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("ask com texto em branco lança")
    void askTextoEmBranco() {
        assertThatThrownBy(() -> service.ask("   ", "sid", null))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("ask com sessionId em branco lança")
    void askSessionEmBranco() {
        assertThatThrownBy(() -> service.ask("texto", "   ", null))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("askWithTemplate com sucesso")
    void askWithTemplate_sucesso() {
        when(llmSessionService.findBySessionId("sid")).thenReturn(Optional.of(sessionDTO));
        when(llmSessionService.ensureSessionExists("sid", "sistema")).thenReturn(sessionDTO);
        when(promptTemplateService.processTemplate(eq("tpl"), any(Map.class))).thenReturn("texto do template");
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(resposta("resposta do LLM"));

        LlmChatResponseDTO result = service.askWithTemplate("tpl", null, "sid");

        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("askWithTemplate com templateId null lança NPE")
    void templateNull() {
        assertThatThrownBy(() -> service.askWithTemplate(null, null, "sid"))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("askWithTemplate com templateId em branco lança")
    void templateEmBranco() {
        assertThatThrownBy(() -> service.askWithTemplate("   ", null, "sid"))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("askWithSystemPrompt com sucesso")
    void askWithSystemPrompt_sucesso() {
        when(llmSessionService.findBySessionId("sid")).thenReturn(Optional.of(sessionDTO));
        when(llmSessionService.ensureSessionExists("sid", "sistema")).thenReturn(sessionDTO);
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(resposta("resposta do LLM"));

        LlmChatResponseDTO result = service.askWithSystemPrompt("texto", "system", "sid");

        assertThat(result).isNotNull();
        // Verifica que PromptTemplateService não é mais chamado para system prompt
        verify(promptTemplateService, never()).createSystemPrompt(
            eq(""), eq("texto"), eq("system"), eq(FinalidadePromptEnum.RESPOSTA_TEXTUAL), any());
    }

    @Test
    @DisplayName("askWithSystemPrompt com texto null lança NPE")
    void systemPromptNullTexto() {
        assertThatThrownBy(() -> service.askWithSystemPrompt(null, "system", "sid"))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("askWithSystemPrompt com systemPrompt null lança NPE")
    void systemPromptNullSystem() {
        assertThatThrownBy(() -> service.askWithSystemPrompt("texto", null, "sid"))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("askWithSystemPrompt com sessionId null lança NPE")
    void systemPromptNullSession() {
        assertThatThrownBy(() -> service.askWithSystemPrompt("texto", "system", null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("askWithSkills com sucesso")
    void askWithSkills_sucesso() {
        when(llmSessionService.findBySessionId("sid")).thenReturn(Optional.of(sessionDTO));
        when(llmSessionService.ensureSessionExists("sid", "sistema")).thenReturn(sessionDTO);
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(resposta("resposta do LLM"));

        LlmChatResponseDTO result = service.askWithSkills("texto", "sid", null, null);

        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("askWithSkills com texto null lança NPE")
    void askWithSkillsNullTexto() {
        assertThatThrownBy(() -> service.askWithSkills(null, "sid", null, null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("askWithSkills com sessionId null lança NPE")
    void askWithSkillsNullSession() {
        assertThatThrownBy(() -> service.askWithSkills("texto", null, null, null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("ask com DTO com sucesso")
    void askDto_sucesso() {
        LlmChatRequestDTO dto = LlmChatRequestDTO.builder()
            .texto("texto")
            .sessionId("sid")
            .build();
        when(llmSessionService.findBySessionId("sid")).thenReturn(Optional.of(sessionDTO));
        when(llmSessionService.ensureSessionExists("sid", "sistema")).thenReturn(sessionDTO);
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(resposta("resposta do LLM"));

        LlmChatResponseDTO result = service.ask(dto);

        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("ask com DTO null lança NPE")
    void askDtoNull() {
        assertThatThrownBy(() -> service.ask(null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("ask com DTO texto em branco lança")
    void askDtoTextoEmBranco() {
        LlmChatRequestDTO dto = LlmChatRequestDTO.builder()
            .texto("   ")
            .sessionId("sid")
            .build();
        assertThatThrownBy(() -> service.ask(dto))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("ask com DTO e systemPromptOverride")
    void askDto_comSystemPromptOverride() {
        LlmChatRequestDTO dto = LlmChatRequestDTO.builder()
            .texto("texto")
            .sessionId("sid")
            .build();
        when(llmSessionService.findBySessionId("sid")).thenReturn(Optional.of(sessionDTO));
        when(llmSessionService.ensureSessionExists("sid", "sistema")).thenReturn(sessionDTO);
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(resposta("resposta do LLM"));

        LlmChatResponseDTO result = service.ask(dto, "system");

        assertThat(result).isNotNull();
        verify(promptTemplateService, never()).createSystemPrompt(
            eq(""), eq("texto"), eq("system"), eq(FinalidadePromptEnum.RESPOSTA_TEXTUAL), any());
    }

    @Test
    @DisplayName("ask com DTO e templateId")
    void askDto_comTemplateId() {
        LlmChatRequestDTO dto = LlmChatRequestDTO.builder()
            .texto("texto")
            .sessionId("sid")
            .templateId("tpl")
            .build();
        when(llmSessionService.findBySessionId("sid")).thenReturn(Optional.of(sessionDTO));
        when(llmSessionService.ensureSessionExists("sid", "sistema")).thenReturn(sessionDTO);
        when(promptTemplateService.processTemplate(eq("tpl"), any(Map.class))).thenReturn("texto do template");
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(resposta("resposta do LLM"));

        LlmChatResponseDTO result = service.ask(dto);

        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("formatResponse retorna JSON válido como está")
    void formatResponse_jsonValido() {
        when(llmSessionService.findBySessionId("sid")).thenReturn(Optional.of(sessionDTO));
        when(llmSessionService.ensureSessionExists("sid", "sistema")).thenReturn(sessionDTO);
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(resposta("{\"chave\": \"valor\"}"));

        LlmChatResponseDTO result = service.ask("texto", "sid", null);
        assertThat(result.getResposta()).isEqualTo("{\"chave\": \"valor\"}");
    }

    @Test
    @DisplayName("formatResponse retorna texto simples quando não é JSON")
    void formatResponse_textoSimples() {
        when(llmSessionService.findBySessionId("sid")).thenReturn(Optional.of(sessionDTO));
        when(llmSessionService.ensureSessionExists("sid", "sistema")).thenReturn(sessionDTO);
        when(acpClient.send(any(AcpChatRequest.class))).thenReturn(resposta("apenas texto"));

        LlmChatResponseDTO result = service.ask("texto", "sid", null);
        assertThat(result.getResposta()).isEqualTo("apenas texto");
    }

    @Test
    @DisplayName("ask com skills transfere IDs para AcpChatRequest")
    void askComSkills_transfereIdsParaAcpRequest() {
        LlmToolDTO skill = LlmToolDTO.builder().id("skill-1").nome("Skill Um").tipo("builtin").build();
        ToolInvocationDTO tool = ToolInvocationDTO.builder().nome("tool-1").build();

        when(llmSessionService.findBySessionId("sid")).thenReturn(Optional.of(sessionDTO));
        when(llmSessionService.ensureSessionExists("sid", "sistema")).thenReturn(sessionDTO);
        when(acpClient.send(any(AcpChatRequest.class)))
            .thenAnswer(inv -> {
                AcpChatRequest req = inv.getArgument(0);
                assertThat(req.getSkills()).containsExactly("skill-1");
                assertThat(req.getTools()).containsExactly("tool-1");
                return resposta("resposta");
            });

        service.askWithSkills("texto", "sid", List.of(skill), List.of(tool));
    }
}
