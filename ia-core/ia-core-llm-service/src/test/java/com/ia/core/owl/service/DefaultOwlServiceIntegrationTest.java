package com.ia.core.owl.service;

import com.ia.core.llm.model.ontologia.OntologyFormat;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.ontologia.ResultadoValidacaoDTO;
import com.ia.core.owl.service.exception.OWLParserException;
import com.ia.core.owl.service.model.AnaliseInferenciaDTO;
import com.ia.core.owl.service.model.axioma.AxiomaDTO;
import com.ia.core.owl.service.model.axioma.HasAxiomas;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyID;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.util.DefaultPrefixManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integração com a OWL API para os fluxos de
 * {@link DefaultOwlService} que não são cobertos pelos testes unitários básicos.
 */
class DefaultOwlServiceIntegrationTest {

  private static final String ONTOLOGIA_MANCHESTER =
      "Prefix: ex: <http://example.com/#>\nOntology: <http://example.com/>\n\nClass: ex:Base\n";

  private static final String ONTOLOGIA_INCONSISTENTE =
      "Prefix: ex: <http://example.com/#>\nOntology: <http://example.com/>\n\n"
          + "Class: ex:A\nClass: ex:B\nDisjointClasses: ex:A, ex:B\n"
          + "Individual: ex:x\n  Types: ex:A, ex:B\n";

  private final DefaultOwlService service = new DefaultOwlService();

  private OntologiaDTO ontologia(String conteudo, OntologyFormat formato) {
    return OntologiaDTO.builder()
        .conteudo(conteudo)
        .formato(formato)
        .iri("http://example.com/")
        .prefixo("ex")
        .versao("1.0")
        .dataCriacao(LocalDateTime.now())
        .ultimaModificacao(LocalDateTime.now())
        .build();
  }

  private OWLOntology ontologiaComIri(OWLOntologyManager manager) throws Exception {
    return manager.createOntology(new OWLOntologyID(
        IRI.create("http://example.com/ontologia"),
        IRI.create("http://example.com/ontologia/1.0")));
  }

  @Test
  @DisplayName("createBidirectionalShorFormProvider cria o provedor de formas curtas")
  void createBidirectionalShorFormProvider() throws Exception {
    OWLOntologyManager manager = service.createOntologyManager();
    OWLOntology ontology = ontologiaComIri(manager);

    CoreBidirectionalShortFormProvider provider =
        service.createBidirectionalShorFormProvider(manager, ontology, "ex", "http://example.com/");

    assertThat(provider).isNotNull();
  }

  @Test
  @DisplayName("createReasoningService cria o reasoner já inicializado")
  void createReasoningService() throws Exception {
    OWLOntologyManager manager = service.createOntologyManager();
    OWLOntology ontology = ontologiaComIri(manager);
    DefaultPrefixManager prefixManager = service.createPrefixManager("ex", "http://example.com/");

    OWLReasoningService reasoning = service.createReasoningService(manager, ontology, prefixManager);

    assertThat(reasoning).isNotNull();
    assertThat(reasoning.getReasoner()).isNotNull();
    reasoning.dispose();
  }

  @Test
  @DisplayName("addAxioms acrescenta os axiomas ao conteúdo da ontologia")
  void addAxioms() throws Exception {
    OntologiaDTO dto = ontologia(ONTOLOGIA_MANCHESTER, OntologyFormat.MANCHESTER);
    HasAxiomas axiomas = () -> List.of(service.criarAxioma("Class: <http://example.com/Novo>", "http://example.com/", "ex", "1.0"));

    service.addAxioms(dto, axiomas);

    assertThat(dto.getConteudo()).contains("Novo");
    assertThat(dto.getUltimaModificacao()).isNotNull();
  }

  @Test
  @DisplayName("addAxioms rejeita argumentos nulos")
  void addAxiomsNulos() {
    OntologiaDTO dto = ontologia(ONTOLOGIA_MANCHESTER, OntologyFormat.MANCHESTER);
    HasAxiomas axiomas = List::of;

    assertThatThrownBy(() -> service.addAxioms(null, axiomas)).isInstanceOf(NullPointerException.class);
    assertThatThrownBy(() -> service.addAxioms(dto, null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  @DisplayName("checkInferrences identifica ontologia inconsistente")
  void checkInferrencesInconsistente() {
    AnaliseInferenciaDTO analise = service.checkInferrences(
        ontologia(ONTOLOGIA_INCONSISTENTE, OntologyFormat.MANCHESTER));

    assertThat(analise.isConsistente()).isFalse();
    assertThat(analise.getInconsistencias()).isNotEmpty();
  }

  @Test
  @DisplayName("checkInferrences devolve análise de erro para conteúdo inválido")
  void checkInferrencesConteudoInvalido() {
    AnaliseInferenciaDTO analise = service.checkInferrences(
        ontologia("conteúdo que não é uma ontologia", OntologyFormat.MANCHESTER));

    assertThat(analise.isConsistente()).isFalse();
    assertThat(analise.getInconsistencias()).isNotEmpty();
  }

  @Test
  @DisplayName("checkInferrences rejeita ontologia nula")
  void checkInferrencesNula() {
    assertThatThrownBy(() -> service.checkInferrences((OntologiaDTO) null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  @DisplayName("parseOntology interpreta os formatos RDF/XML, Turtle e OWL/XML")
  void parseOntologyFormatos() throws Exception {
    String rdfXml = "<?xml version=\"1.0\"?>\n"
        + "<rdf:RDF xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"\n"
        + "         xmlns:owl=\"http://www.w3.org/2002/07/owl#\"\n"
        + "         xmlns:ex=\"http://example.com/\">\n"
        + "  <owl:Ontology rdf:about=\"http://example.com/\"/>\n"
        + "  <owl:Class rdf:about=\"http://example.com/A\"/>\n"
        + "</rdf:RDF>\n";
    String turtle = "@prefix : <http://example.com/> .\n"
        + "@prefix owl: <http://www.w3.org/2002/07/owl#> .\n"
        + "<http://example.com/> a owl:Ontology .\n"
        + ":A a owl:Class .\n";
    String owlXml = "<?xml version=\"1.0\"?>\n"
        + "<Ontology xmlns=\"http://www.w3.org/2002/07/owl#\" ontologyIRI=\"http://example.com/\">\n"
        + "  <Prefix name=\"ex\" IRI=\"http://example.com/#\"/>\n"
        + "  <Declaration><Class IRI=\"http://example.com/A\"/></Declaration>\n"
        + "</Ontology>\n";

    OWLOntology rdf = service.parseOntology("RDF/XML", rdfXml, "ex", "http://example.com/");
    OWLOntology ttl = service.parseOntology("TTL", turtle, "ex", "http://example.com/");
    OWLOntology owlxml = service.parseOntology("OWLXML", owlXml, "ex", "http://example.com/");

    assertThat(rdf.getClassesInSignature()).isNotEmpty();
    assertThat(ttl.getClassesInSignature()).isNotEmpty();
    assertThat(owlxml.getClassesInSignature()).isNotEmpty();
  }

  @Test
  @DisplayName("parseOntology rejeita conteúdo inválido")
  void parseOntologyConteudoInvalido() {
    assertThatThrownBy(() -> service.parseOntology("MANCHESTER", "conteúdo inválido", "ex", "http://example.com/"))
        .isInstanceOf(OWLParserException.class);
  }

  @Test
  @DisplayName("validarAxiomas com axiomas válidos retorna consistente")
  void validarAxiomas() {
    List<AxiomaDTO> axiomas = List.of(
        service.criarAxioma("Class: ex:A", "http://example.com/", "ex", "1.0"),
        service.criarAxioma("Class: ex:B", "http://example.com/", "ex", "1.0"));

    ResultadoValidacaoDTO resultado = service.validarAxiomas(axiomas);

    assertThat(resultado.isConsistente()).isTrue();
    assertThat(resultado.getExplicacao()).contains("consistentes");
  }

  @Test
  @DisplayName("validarOntologiaAtual com ontologia inconsistente retorna inconsistente")
  void validarOntologiaAtualInconsistente() {
    ResultadoValidacaoDTO resultado = service.validarOntologiaAtual(
        ontologia(ONTOLOGIA_INCONSISTENTE, OntologyFormat.MANCHESTER));

    assertThat(resultado.isConsistente()).isFalse();
    assertThat(resultado.getExplicacao()).contains("inconsistências");
    assertThat(resultado.getClassesInsatisfativeis()).isNotEmpty();
  }

  @Test
  @DisplayName("addAxiom via DTO atualiza a lista de axiomas e a ontologia")
  void addAxiomViaDto() throws Exception {
    OntologiaDTO dto = ontologia(ONTOLOGIA_MANCHESTER, OntologyFormat.MANCHESTER);
    List<AxiomaDTO> axiomas = new ArrayList<>();
    HasAxiomas hasAxiomas = () -> axiomas;
    AxiomaDTO axioma = service.criarAxioma("Class: <http://example.com/Novo>", "http://example.com/", "ex", "1.0");

    service.addAxiom(dto, hasAxiomas, axioma);

    assertThat(axiomas).containsExactly(axioma);
    assertThat(dto.getConteudo()).contains("Novo");
  }

  @Test
  @DisplayName("addAxiom marca o axioma como inconsistente quando o conteúdo é inválido")
  void addAxiomConteudoInvalido() {
    OntologiaDTO dto = ontologia("conteúdo inválido", OntologyFormat.MANCHESTER);
    AxiomaDTO axioma = service.criarAxioma("Class: <http://example.com/Novo>", "http://example.com/", "ex", "1.0");

    assertThatThrownBy(() -> service.addAxiom(dto, List::of, axioma))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(axioma.getConsistente()).isFalse();
  }

  @Test
  @DisplayName("addAxiom em sintaxe Manchester retorna o axioma criado")
  void addAxiomManchester() throws Exception {
    OntologiaDTO dto = ontologia(ONTOLOGIA_MANCHESTER, OntologyFormat.MANCHESTER);

    AxiomaDTO axioma = service.addAxiom(dto, "Class: <http://example.com/Novo>");

    assertThat(axioma.getExpressao()).isEqualTo("Class: <http://example.com/Novo>");
    assertThat(dto.getConteudo()).contains("Novo");
  }

  @Test
  @DisplayName("addAxiom em sintaxe Manchester converte erro em OWLParserException")
  void addAxiomManchesterInvalido() {
    OntologiaDTO dto = ontologia("conteúdo inválido", OntologyFormat.MANCHESTER);

    assertThatThrownBy(() -> service.addAxiom(dto, "Class: <http://example.com/Novo>"))
        .isInstanceOf(OWLParserException.class);
  }

  @Test
  @DisplayName("addAxiom com objetos da OWL API delega para o fluxo baseado em DTO")
  void addAxiomComObjetosOwlApi() throws Exception {
    OWLOntologyManager manager = service.createOntologyManager();
    OWLOntology ontology = ontologiaComIri(manager);
    List<AxiomaDTO> axiomas = new ArrayList<>();
    HasAxiomas hasAxiomas = () -> axiomas;
    AxiomaDTO axioma = service.criarAxioma("Class: <http://example.com/Novo>", "http://example.com/", "ex", "1.0");

    service.addAxiom(manager, ontology, hasAxiomas, axioma);

    assertThat(axiomas).containsExactly(axioma);
  }

  @Test
  @DisplayName("addAxioms com objetos da OWL API delega para o fluxo baseado em DTO")
  void addAxiomsComObjetosOwlApi() throws Exception {
    OWLOntologyManager manager = service.createOntologyManager();
    OWLOntology ontology = ontologiaComIri(manager);
    HasAxiomas hasAxiomas = () -> List.of(service.criarAxioma("Class: <http://example.com/Novo>", "http://example.com/", "ex", "1.0"));

    service.addAxioms(manager, ontology, hasAxiomas);

    assertThat(ontology).isNotNull();
  }

  @Test
  @DisplayName("checkInferrences com objetos da OWL API retorna análise")
  void checkInferrencesComObjetosOwlApi() throws Exception {
    OWLOntologyManager manager = service.createOntologyManager();
    OWLOntology ontology = ontologiaComIri(manager);

    AnaliseInferenciaDTO analise = service.checkInferrences(manager, ontology);

    assertThat(analise).isNotNull();
    assertThat(analise.isConsistente()).isTrue();
  }

  @Test
  @DisplayName("convertOWLAxiomToDTO converte um axioma OWL para Manchester")
  void convertOWLAxiomToDTO() throws Exception {
    OWLOntologyManager manager = service.createOntologyManager();
    var df = manager.getOWLDataFactory();
    var axioma = df.getOWLSubClassOfAxiom(
        df.getOWLClass(IRI.create("http://example.com/A")),
        df.getOWLClass(IRI.create("http://example.com/B")));

    AxiomaDTO dto = service.convertOWLAxiomToDTO(axioma, "http://example.com/", "ex", "1.0");

    assertThat(dto.getExpressao()).contains("SubClassOf");
    assertThat(dto.getUri()).isEqualTo("http://example.com/");
  }

  @Test
  @DisplayName("convertOWLAxiomToDTO rejeita axioma nulo")
  void convertOWLAxiomToDTONulo() {
    assertThatThrownBy(() -> service.convertOWLAxiomToDTO(null, "uri", "ex", "1.0"))
        .isInstanceOf(NullPointerException.class);
  }
}
