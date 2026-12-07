package com.ia.core.llm.service.agente;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.agente.RespostaAgenteDTO;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.llm.service.model.template.TemplateDTO;
import com.ia.core.llm.service.session.LlmSessionService;
import com.ia.core.llm.service.template.TemplateService;
import com.ia.core.llm.service.tool.owl.OwlTool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes para {@link ConversationalAgentService}.
 *
 * @author Israel Araújo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ConversationalAgentService")
class ConversationalAgentServiceTest {

    @Mock
    private LlmChatService llmChatService;

    @Mock
    private LlmSessionService llmSessionService;

    @Mock
    private TemplateService templateService;

    @Mock
    private OwlTool owlTool;

    private ConversationalAgentService service;

    @BeforeEach
    void setUp() {
        service = new ConversationalAgentService(llmChatService, llmSessionService, templateService, owlTool);
    }

    @Nested
    @DisplayName("createSession")
    class TestesCreateSession {

        @Test
        @DisplayName("Deve criar nova sessão conversacional")
        void deveCriarNovaSessaoConversacional() {
            // Dado
            String userId = "user-456";
            String dominio = "biologia";

      LlmSessionDTO contexto = LlmSessionDTO.builder()
          .sessionId("session-123")
          .usuarioId(userId)
          .dominio(dominio)
          .tipoSessao("CONVERSA_ONTOLOGIA")
          .status("ATIVA")
          .ontologiaConsistente(true)
          .totalAxiomasExtraidos(0)
          .build();

            when(llmSessionService.createOntologySession(anyString(), eq(userId), eq(dominio)))
                .thenReturn(contexto);

            // Quando
            LlmSessionDTO result = service.createSession(userId, dominio);

            // Então
            assertThat(result).isNotNull();
            assertThat(result.getUsuarioId()).isEqualTo(userId);
            assertThat(result.getDominio()).isEqualTo(dominio);
            verify(llmSessionService).createOntologySession(anyString(), eq(userId), eq(dominio));
        }
    }

    @Nested
    @DisplayName("processMessage")
    class TestesProcessMessage {

        @Test
        @DisplayName("Deve processar mensagem do usuário")
        void deveProcessarMensagemDoUsuario() {
            // Dado
            String sessionId = "session-123";
            String mensagem = "O que é um cachorro?";
            String response = "Um cachorro é um mamífero domesticado.";

            LlmSessionDTO contexto = LlmSessionDTO.builder()
                .sessionId(sessionId)
                .dominio("biologia")
                .contextoOntologia("Ontologia de teste")
                .ontologiaConsistente(true)
                .totalAxiomasExtraidos(0)
                .build();
            TemplateDTO template = TemplateDTO.builder()
                .conteudo("Prompt para {dominio}")
                .build();

            when(llmSessionService.findOntologySession(sessionId)).thenReturn(Optional.of(contexto));
            LlmChatResponseDTO responseDto = LlmChatResponseDTO.builder()
                .resposta(response)
                .sessionId(sessionId)
                .build();
            when(llmChatService.ask(any(LlmChatRequestDTO.class))).thenReturn(responseDto);

            // Quando
            RespostaAgenteDTO result = service.processMessage(sessionId, mensagem);

            // Então
            assertThat(result).isNotNull();
            assertThat(result.getAgentResponse()).isEqualTo(response);
            verify(llmSessionService).findOntologySession(sessionId);
            verify(llmChatService).ask(any(LlmChatRequestDTO.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando sessão não existe")
        void deveLancarExcecaoQuandoSessaoNaoExiste() {
            // Dado
            String sessionId = "session-123";
            String mensagem = "O que é um cachorro?";

            when(llmSessionService.findOntologySession(sessionId)).thenReturn(Optional.empty());

            // Quando/Então
            assertThatThrownBy(() -> service.processMessage(sessionId, mensagem))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Sessão não encontrada");
        }

        @Test
        @DisplayName("Deve usar prompt padrão quando template não disponível")
        void deveUsarPromptPadraoQuandoTemplateNaoDisponivel() {
            // Dado
            String sessionId = "session-123";
            String mensagem = "O que é um cachorro?";
            String response = "Um cachorro é um mamífero.";

      LlmSessionDTO contexto = LlmSessionDTO.builder()
          .sessionId(sessionId)
          .dominio("biologia")
          .ontologiaConsistente(true)
          .totalAxiomasExtraidos(0)
          .build();
            TemplateDTO template = TemplateDTO.builder()
                .conteudo("Prompt para {dominio}")
                .build();

            when(llmSessionService.findOntologySession(sessionId)).thenReturn(Optional.of(contexto));
            LlmChatResponseDTO responseDto = LlmChatResponseDTO.builder()
                .resposta(response)
                .sessionId(sessionId)
                .build();
            when(llmChatService.ask(any(LlmChatRequestDTO.class))).thenReturn(responseDto);

            // Quando
            RespostaAgenteDTO result = service.processMessage(sessionId, mensagem);

            // Então
            assertThat(result).isNotNull();
            assertThat(result.getAgentResponse()).isEqualTo(response);
            verify(llmChatService).ask(any(LlmChatRequestDTO.class));
        }
    }

    @Nested
    @DisplayName("endSession")
    class TestesEndSession {

        @Test
        @DisplayName("Deve encerrar sessão conversacional")
        void deveEncerrarSessaoConversacional() {
            // Dado
            String sessionId = "session-123";

            // Quando
            service.endSession(sessionId);

            // Então
            verify(llmSessionService).endSession(sessionId);
        }
    }
}
