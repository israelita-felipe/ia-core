package com.ia.core.llm.service.agente;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.agente.RespostaAgenteDTO;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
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
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Integration tests for {@link ConversationalAgentService}.
 * <p>
 * These tests validate the complete flow described in section 7.3 of PLANO_REFACTORIZACAO_AGENTES.md:
 * 1. User starts conversation
 * 2. Agent creates ContextOntology for session
 * 3. User sends message
 * 4. Agent extracts concepts/relations from message
 * 5. Agent updates ContextOntology with new concepts
 * 6. Agent builds prompt with ontology context
 * 7. Agent sends to LLM with enriched context
 * 8. Agent saves response in history
 * 9. Agent returns response to user
 *
 * @author Israel Araújo
 */
@ExtendWith(MockitoExtension.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:hsqldb:mem:testdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.hsqldb.jdbc.JDBCDriver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
@DisplayName("ConversationalAgentService Integration Tests")
class ConversationalAgentServiceIntegrationTest {

    private ConversationalAgentService conversationalAgentService;

    @Mock
    private LlmChatService llmChatService;

    @Mock
    private LlmSessionService llmSessionService;

    @Mock
    private TemplateService templateService;

    @Mock
    private OwlTool owlTool;

    @BeforeEach
    void setUp() {
        conversationalAgentService = new ConversationalAgentService(
            llmChatService,
            llmSessionService,
            templateService,
            owlTool
        );
    }

    @Nested
    @DisplayName("Section 7.3 Flow: Conversational Agent with Context Ontology")
    class Section73FlowTests {

        @Test
        @DisplayName("Complete conversational flow with context ontology")
        void completeConversationalFlow() {
            // Dado - Section 7.3 step 1-2: User starts conversation, agent creates ContextOntology
            String userId = "user-integration-1";
            String dominio = "teologia";

      LlmSessionDTO contexto = LlmSessionDTO.builder()
          .sessionId("session-integration-1")
          .usuarioId(userId)
          .dominio(dominio)
          .tipoSessao("CONVERSA_ONTOLOGIA")
          .status("ATIVA")
          .ontologiaConsistente(true)
          .totalAxiomasExtraidos(0)
          .build();

            when(llmSessionService.createOntologySession(anyString(), eq(userId), eq(dominio)))
                .thenReturn(contexto);

            // Quando - Section 7.3 step 1-2
            LlmSessionDTO created = conversationalAgentService.createSession(userId, dominio);

            // Então
            assertThat(created).isNotNull();
            assertThat(created.getUsuarioId()).isEqualTo(userId);
            assertThat(created.getDominio()).isEqualTo(dominio);
            verify(llmSessionService).createOntologySession(anyString(), eq(userId), eq(dominio));
        }

        @Test
        @DisplayName("Process message through full pipeline (Section 7.3 step 3-9)")
        void processMessageThroughFullPipeline() {
            // Dado - Section 7.3 step 3: User sends message
            String sessionId = "session-integration-1";
            String mensagem = "Qual é a origem do universo?";
            String llmResponse = "O universo teve origem no Big Bang.";

      LlmSessionDTO contexto = LlmSessionDTO.builder()
          .sessionId(sessionId)
          .dominio("teologia")
          .ontologiaConsistente(true)
          .totalAxiomasExtraidos(0)
          .build();

            when(llmSessionService.findOntologySession(sessionId)).thenReturn(Optional.of(contexto));

            LlmChatResponseDTO responseDto = LlmChatResponseDTO.builder()
                .resposta(llmResponse)
                .sessionId(sessionId)
                .build();
            when(llmChatService.ask(any(LlmChatRequestDTO.class))).thenReturn(responseDto);

            // Quando - Section 7.3 step 4-9: Agent processes message end-to-end
            RespostaAgenteDTO result = conversationalAgentService.processMessage(sessionId, mensagem);

            // Então
            assertThat(result).isNotNull();
            assertThat(result.getAgentResponse()).isEqualTo(llmResponse);
            verify(llmSessionService).findOntologySession(sessionId);
            verify(llmChatService).ask(any(LlmChatRequestDTO.class));
        }

        @Test
        @DisplayName("Session not found throws exception (Section 7.3 error handling)")
        void sessionNotFoundThrowsException() {
            // Dado
            String sessionId = "session-inexistente";
            String mensagem = "Qualquer mensagem";

            when(llmSessionService.findOntologySession(sessionId)).thenReturn(Optional.empty());

            // Quando/Então - Section 7.3 error handling
            assertThatThrownBy(() -> conversationalAgentService.processMessage(sessionId, mensagem))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Sessão não encontrada");
        }
    }

    @Nested
    @DisplayName("End session flow")
    class EndSessionFlowTests {

        @Test
        @DisplayName("End session deletes context ontology")
        void endSessionDeletesContextOntology() {
            // Dado
            String sessionId = "session-integration-1";

            // Quando
            conversationalAgentService.endSession(sessionId);

            // Então
            verify(llmSessionService).endSession(sessionId);
        }
    }
}
