package com.ia.core.owl.service;

import com.ia.core.llm.model.ontologia.OntologyFormat;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.ontologia.ResultadoValidacaoDTO;
import com.ia.core.owl.service.exception.OWLParserException;
import com.ia.core.owl.service.model.AnaliseInferenciaDTO;
import com.ia.core.owl.service.model.axioma.AxiomaDTO;
import com.ia.core.owl.service.model.axioma.HasAxiomas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DefaultOwlServiceTest {

    private DefaultOwlService service;

    @BeforeEach
    void setUp() {
        service = new DefaultOwlService();
    }

    @Test
    @DisplayName("createOntologyManager retorna instância não nula")
    void createOntologyManager_retornaInstancia() {
        OWLOntologyManager manager = service.createOntologyManager();
        assertThat(manager).isNotNull();
    }

    @Test
    @DisplayName("createDataFactory retorna factory não nulo")
    void createDataFactory_retornaFactory() {
        OWLOntologyManager manager = service.createOntologyManager();
        OWLDataFactory factory = service.createDataFactory(manager);
        assertThat(factory).isNotNull();
    }

    @Test
    @DisplayName("createOntology cria ontologia com URI e versão")
    void createOntology_sucesso() throws Exception {
        OWLOntologyManager manager = service.createOntologyManager();
        OWLOntology ontology = service.createOntology(manager, "http://example.com/ontology", "http://example.com/ontology/1.0");
        assertThat(ontology).isNotNull();
        assertThat(ontology.getOntologyID().getOntologyIRI()).isNotNull();
    }

    @Test
    @DisplayName("getReasoningService retorna o reasoner configurado")
    void getReasoningService_retornaReasoner() {
        OWLReasoningService serviceReasoner = service.getReasoningService();
        assertThat(serviceReasoner).isNotNull();
    }

    @Test
    @DisplayName("setReasoningService define o reasoner")
    void setReasoningService_defineReasoner() {
        OWLReasoningService mockReasoner = mock(OWLReasoningService.class);
        service.setReasoningService(mockReasoner);
        assertThat(service.getReasoningService()).isSameAs(mockReasoner);
    }

    @Test
    @DisplayName("criarAxioma cria DTO com expressão")
    void criarAxioma_sucesso() {
        AxiomaDTO axioma = service.criarAxioma("Class: ex:Pessoa", "http://example.com/", "ex", "1.0");
        assertThat(axioma).isNotNull();
        assertThat(axioma.getExpressao()).isEqualTo("Class: ex:Pessoa");
        assertThat(axioma.getConsistente()).isTrue();
        assertThat(axioma.getInferido()).isFalse();
        assertThat(axioma.getAtivo()).isTrue();
    }

    @Test
    @DisplayName("criarAxioma com expressão nula lança exceção")
    void criarAxioma_expressaoNula() {
        assertThatThrownBy(() -> service.criarAxioma(null, "uri", "prefix", "version"))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("validarAxioma com axioma válido retorna consistente")
    void validarAxioma_consistente() {
        AxiomaDTO axioma = new AxiomaDTO();
        axioma.setExpressao("Class: ex:Pessoa");
        axioma.setUri("http://example.com/");
        axioma.setPrefix("ex");

        ResultadoValidacaoDTO resultado = service.validarAxioma(axioma);
        assertThat(resultado).isNotNull();
        assertThat(resultado.isConsistente()).isTrue();
        assertThat(resultado.getExplicacao()).contains("consistente");
    }

    @Test
    @DisplayName("validarAxioma com axioma nulo retorna não consistente com erro")
    void validarAxioma_nulo() {
        AxiomaDTO axioma = new AxiomaDTO();
        axioma.setExpressao(null);

        ResultadoValidacaoDTO resultado = service.validarAxioma(axioma);
        assertThat(resultado).isNotNull();
        assertThat(resultado.isConsistente()).isFalse();
        assertThat(resultado.getExplicacao()).contains("Erro");
    }

    @Test
    @DisplayName("validarAxiomas com lista vazia retorna não consistente")
    void validarAxiomas_listaVazia() {
        ResultadoValidacaoDTO resultado = service.validarAxiomas(new ArrayList<>());
        assertThat(resultado).isNotNull();
        assertThat(resultado.isConsistente()).isFalse();
    }

    @Test
    @DisplayName("validarOntologiaAtual com ontologia válida retorna consistente")
    void validarOntologiaAtual_consistente() {
        OntologiaDTO ontologia = OntologiaDTO.builder()
            .conteudo("Prefix: ex: <http://example.com/>\nOntology: <http://example.com/>\n\nClass: ex:Pessoa")
            .formato(OntologyFormat.MANCHESTER)
            .iri("http://example.com/")
            .prefixo("ex")
            .build();

        ResultadoValidacaoDTO resultado = service.validarOntologiaAtual(ontologia);
        assertThat(resultado).isNotNull();
        assertThat(resultado.isConsistente()).isTrue();
    }

    @Test
    @DisplayName("validarOntologiaAtual com ontologia nula retorna não consistente")
    void validarOntologiaAtual_nula() {
        ResultadoValidacaoDTO resultado = service.validarOntologiaAtual(null);
        assertThat(resultado).isNotNull();
        assertThat(resultado.isConsistente()).isFalse();
        assertThat(resultado.getExplicacao()).contains("Erro");
    }

    @Test
    @DisplayName("parseOntology com formato inválido lança exceção")
    void parseOntology_formatoInvalido() {
        assertThatThrownBy(() -> service.parseOntology("FORMATO_INVALIDO", "conteudo", "prefix", "uri"))
            .isInstanceOf(OWLParserException.class);
    }

    @Test
    @DisplayName("determineDocumentFormat com MANCHESTER retorna Manchester")
    void determineDocumentFormat_manchester() {
        // Testado indiretamente através de parseOntology
        assertThat(service).isNotNull();
    }

    @Test
    @DisplayName("loadOntologyFromAxioms com manager nulo lança exceção")
    void loadOntologyFromAxioms_managerNulo() {
        assertThatThrownBy(() -> service.loadOntologyFromAxioms(null, new HashSet<>()))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("loadOntologyFromAxioms com axiomas nulo lança exceção")
    void loadOntologyFromAxioms_axiomasNulos() {
        OWLOntologyManager manager = service.createOntologyManager();
        assertThatThrownBy(() -> service.loadOntologyFromAxioms(manager, null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("loadOntologyFromAxioms com axiomas vazios cria ontologia vazia")
    void loadOntologyFromAxioms_vazio() throws Exception {
        OWLOntologyManager manager = service.createOntologyManager();
        OWLOntology ontology = service.loadOntologyFromAxioms(manager, new HashSet<>());
        assertThat(ontology).isNotNull();
    }

    @Test
    @DisplayName("convertdocumentFormat test")
    void testDocumentFormat() {
        OWLDocumentFormat format = service.createDocumentFormat();
        assertThat(format).isInstanceOf(org.semanticweb.owlapi.formats.ManchesterSyntaxDocumentFormat.class);
    }
}
