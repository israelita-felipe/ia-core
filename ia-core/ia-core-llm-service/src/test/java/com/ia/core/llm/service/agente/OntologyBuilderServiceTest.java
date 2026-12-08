package com.ia.core.llm.service.agente;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.template.TemplateService;
import com.ia.core.llm.service.tool.owl.OwlTool;
import com.ia.core.owl.service.DefaultOwlService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OntologyBuilderServiceTest {

    @Mock
    private LlmChatService llmChatService;
    @Mock
    private DefaultOwlService owlService;
    @Mock
    private TemplateService templateService;
    @Mock
    private OwlTool owlTool;

    private OntologyBuilderService service;

    @BeforeEach
    void setUp() {
        service = new OntologyBuilderService(llmChatService, owlService, templateService, owlTool);
    }

    @Test
    @DisplayName("buildOntology com template encontrado no banco")
    void buildOntology_comTemplate() {
        // Arrange
        when(templateService.loadById("ontology-builder-system"))
            .thenReturn(java.util.Optional.of(
                com.ia.core.llm.service.model.template.TemplateDTO.builder()
                .identificador("ontology-builder-system")
                .conteudo("Template para {domain}")
                .build()));
        when(templateService.processTemplate(
            com.ia.core.llm.service.model.template.TemplateDTO.builder()
            .identificador("ontology-builder-system")
            .conteudo("Template para {domain}")
            .build(),
            java.util.Map.of("domain", "biologia")))
            .thenReturn("Template para biologia");
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Ontologia construída com sucesso")
            .sessionId("session-1")
            .build());

        // Act
        String resultado = service.buildOntology("session-1", "corpo do texto", "biologia");

        // Assert
        assertThat(resultado).isEqualTo("Ontologia construída com sucesso");
    }

    @Test
    @DisplayName("buildOntology com template não encontrado usa prompt padrão")
    void buildOntology_semTemplate() {
        // Arrange
        when(templateService.loadById("ontology-builder-system"))
            .thenReturn(java.util.Optional.empty());
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Ontologia construída com prompt padrão")
            .sessionId("session-1")
            .build());

        // Act
        String resultado = service.buildOntology("session-1", "corpo do texto", "biologia");

        // Assert
        assertThat(resultado).isEqualTo("Ontologia construída com prompt padrão");
    }

    @Test
    @DisplayName("buildOntology com erro ao obter template usa prompt padrão")
    void buildOntology_erroTemplate() {
        // Arrange
        when(templateService.loadById("ontology-builder-system"))
            .thenThrow(new RuntimeException("Erro de conexão"));
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Ontologia construída após erro")
            .sessionId("session-1")
            .build());

        // Act
        String resultado = service.buildOntology("session-1", "corpo do texto", "biologia");

        // Assert
        assertThat(resultado).isEqualTo("Ontologia construída após erro");
    }

    @Test
    @DisplayName("refineOntology com sucesso")
    void refineOntology_sucesso() {
        // Arrange
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Ontologia refinada com sucesso")
            .sessionId("session-1")
            .build());

        // Act
        String resultado = service.refineOntology("session-1", "adicionar novo conceito");

        // Assert
        assertThat(resultado).isEqualTo("Ontologia refinada com sucesso");
    }

    @Test
    @DisplayName("buildOntology com corpus vazio")
    void buildOntology_corpusVazio() {
        // Arrange
        when(templateService.loadById("ontology-builder-system"))
            .thenReturn(java.util.Optional.empty());
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Ontologia vazia")
            .sessionId("session-1")
            .build());

        // Act
        String resultado = service.buildOntology("session-1", "", "biologia");

        // Assert
        assertThat(resultado).isEqualTo("Ontologia vazia");
    }

    @Test
    @DisplayName("buildOntology com sessionId nulo")
    void buildOntology_sessionIdNulo() {
        // Arrange
        when(templateService.loadById("ontology-builder-system"))
            .thenReturn(java.util.Optional.empty());
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Resultado sem session")
            .sessionId(null)
            .build());

        // Act
        String resultado = service.buildOntology(null, "corpo", "biologia");

        // Assert
        assertThat(resultado).isEqualTo("Resultado sem session");
    }

    @Test
    @DisplayName("buildOntology com domain nulo usa prompt padrão")
    void buildOntology_domainNulo() {
        // Arrange
        when(templateService.loadById("ontology-builder-system"))
            .thenReturn(java.util.Optional.empty());
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Ontologia sem domain")
            .sessionId("session-1")
            .build());

        // Act
        String resultado = service.buildOntology("session-1", "corpo", null);

        // Assert
        assertThat(resultado).isEqualTo("Ontologia sem domain");
    }

    @Test
    @DisplayName("refineOntology com feedback vazio")
    void refineOntology_feedbackVazio() {
        // Arrange
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Refinamento vazio")
            .sessionId("session-1")
            .build());

        // Act
        String resultado = service.refineOntology("session-1", "");

        // Assert
        assertThat(resultado).isEqualTo("Refinamento vazio");
    }
}
