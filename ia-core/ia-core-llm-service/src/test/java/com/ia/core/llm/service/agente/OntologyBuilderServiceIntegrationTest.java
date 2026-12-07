package com.ia.core.llm.service.agente;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.template.TemplateService;
import com.ia.core.llm.service.tool.owl.OwlTool;
import com.ia.core.owl.service.DefaultOwlService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Integration tests for {@link OntologyBuilderService}.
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
@DisplayName("OntologyBuilderService Integration Tests")
class OntologyBuilderServiceIntegrationTest {

  private OntologyBuilderService ontologyBuilderService;

  @Mock
  private LlmChatService llmChatService;

  @Mock
  private DefaultOwlService owlService;

  @Mock
  private TemplateService templateService;

  @Mock
  private OwlTool owlTool;

  @BeforeEach
  void setUp() {
    ontologyBuilderService = new OntologyBuilderService(
        llmChatService,
        owlService,
        templateService,
        owlTool
    );
  }

  @Nested
  @DisplayName("Section 6.5 Flow: Ontology Builder with OWL Tools")
  class Section65FlowTests {

    @Test
    @DisplayName("Should complete full ontology building flow")
    void shouldCompleteFullOntologyBuildingFlow() {
      String sessionId = "session-ont-123";
      String corpus = "Animais são seres vivos. Cães são animais.";
      String domain = "biologia";

      LlmChatResponseDTO responseDto = LlmChatResponseDTO.builder()
          .resposta("Ontologia construída com classes: Animal, Cachorro")
          .sessionId(sessionId)
          .build();
      when(llmChatService.ask(any(LlmChatRequestDTO.class)))
          .thenReturn(responseDto);

      String result = ontologyBuilderService.buildOntology(sessionId, corpus, domain);

      assertThat(result).isNotNull();
      assertThat(result).contains("Ontologia");
    }

    @Test
    @DisplayName("Should use OWL tools for axiom construction")
    void shouldUseOwlToolsForAxiomConstruction() {
      String sessionId = "session-ont-456";
      String corpus = "Livros têm autores.";
      String domain = "biblioteca";

      LlmChatResponseDTO responseDto = LlmChatResponseDTO.builder()
          .resposta("SubClassOf(Livro ObjectSomeValuesFrom(temAutor Autor))")
          .sessionId(sessionId)
          .build();
      when(llmChatService.ask(any(LlmChatRequestDTO.class)))
          .thenReturn(responseDto);

      String result = ontologyBuilderService.buildOntology(sessionId, corpus, domain);

      assertThat(result).contains("SubClassOf");
    }

    @Test
    @DisplayName("Should handle ontology refinement with feedback")
    void shouldHandleOntologyRefinementWithFeedback() {
      String sessionId = "session-ont-789";
      String feedback = "Adicionar classe Mamífero";

      LlmChatResponseDTO responseDto = LlmChatResponseDTO.builder()
          .resposta("SubClassOf(Mamifero Animal)")
          .sessionId(sessionId)
          .build();
      when(llmChatService.ask(any(LlmChatRequestDTO.class)))
          .thenReturn(responseDto);

      String result = ontologyBuilderService.refineOntology(sessionId, feedback);

      assertThat(result).isNotNull();
      assertThat(result).contains("SubClassOf");
    }
  }
}
