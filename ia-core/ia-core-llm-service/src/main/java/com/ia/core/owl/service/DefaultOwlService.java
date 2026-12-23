package com.ia.core.owl.service;

import com.ia.core.llm.model.ontologia.OntologyFormat;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.ontologia.ResultadoValidacaoDTO;
import com.ia.core.owl.service.exception.OWLParserException;
import com.ia.core.owl.service.model.AnaliseInferenciaDTO;
import com.ia.core.owl.service.model.axioma.AxiomaDTO;
import com.ia.core.owl.service.model.axioma.HasAxiomas;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.formats.ManchesterSyntaxDocumentFormat;
import org.semanticweb.owlapi.formats.OWLXMLDocumentFormat;
import org.semanticweb.owlapi.formats.RDFXMLDocumentFormat;
import org.semanticweb.owlapi.formats.TurtleDocumentFormat;
import org.semanticweb.owlapi.io.StringDocumentSource;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDocumentFormat;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.model.OWLOntologyID;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.model.OWLOntologyStorageException;
import org.semanticweb.owlapi.model.PrefixManager;
import org.semanticweb.owlapi.util.DefaultPrefixManager;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Serviço para manipulação de ontologias OWL.
 * <p>
 * Implementação unificada que combina as operações de CoreOWLService,
 * OWLOntologyManagementService e OWLParsingService para fornecer uma interface
 * completa para manipulação de ontologias OWL.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Service
public class DefaultOwlService implements CoreOWLService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DefaultOwlService.class);


  private OWLReasoningService reasonerService;

  public DefaultOwlService() {
    this.reasonerService = new OpenlletReasonerService(this);
  }

  /**
   * @param ontology
   * @param manager
   * @param prefix
   * @param uri
   * @return
   */
  public CoreBidirectionalShortFormProvider createBidirectionalShorFormProvider(OWLOntologyManager manager,
                                                                                OWLOntology ontology,
                                                                                String prefix,
                                                                                String uri) {
    return new CoreBidirectionalShortFormProvider(manager, ontology
        .getImportsClosure(), createPrefixManager(prefix, uri));
  }

  /**
   * Creates and initializes the OWL reasoning service.
   *
   * @param manager the ontology manager
   * @param ontology the ontology to reason over
   * @param prefixManager the prefix manager
   * @return the initialized reasoning service
   */
  public OWLReasoningService createReasoningService(OWLOntologyManager manager,
                                                     OWLOntology ontology,
                                                     PrefixManager prefixManager) {
    OWLReasoningService service = new OpenlletReasonerService(this);
    service.refreshReasoner(ontology);
    return service;
  }

  /**
   * @param uri
   * @param prefix
   * @return
   */
  public DefaultPrefixManager createPrefixManager(String prefix,
                                                  String uri) {
    DefaultPrefixManager prefixManager = new DefaultPrefixManager(uri
        + "#");
    prefixManager.setPrefix(prefix + ":", uri + "#");
    prefixManager.setDefaultPrefix(prefix + ":");
    return prefixManager;
  }

  /**
   * @return novo gerenciador de ontologias OWL
   */
  public OWLOntologyManager createOntologyManager() {
    return OWLManager.createConcurrentOWLOntologyManager();
  }

  /**
   * Cria a fábrica de dados OWL.
   *
   * @param manager gerenciador de ontologias
   * @return fábrica de dados
   */
  public OWLDataFactory createDataFactory(OWLOntologyManager manager) {
    return manager.getOWLDataFactory();
  }

  /**
   * Cria uma ontologia vazia.
   *
   * @param manager gerenciador de ontologias
   * @param uri     IRI da ontologia
   * @param version versão da ontologia
   * @return ontologia criada
   */
  public OWLOntology createOntology(OWLOntologyManager manager, String uri,
                                    String version)
    throws OWLOntologyCreationException {
    return manager.createOntology(new OWLOntologyID(IRI.create(uri),
                                                    IRI.create(version)));
  }

  /**
   * @return serviço de raciocínio OWL
   */
  public OWLReasoningService getReasoningService() {
    return this.reasonerService;
  }

  /**
   * Sets the reasoning service to use.
   *
   * @param reasonerService the reasoning service
   */
  public void setReasoningService(OWLReasoningService reasonerService) {
    this.reasonerService = reasonerService;
  }

  /**
   * Carrega uma ontologia a partir de uma coleção de axiomas e inicializa o
   * reasoner.
   *
   * @param ontologiaDTO the ontology DTO
   * @param hasAxiomas objecto que possui coleção de axiomas para construir a
   *                   ontologia (não pode ser nula)
   * @throws OWLParserException           se ocorrer erro no parsing dos axiomas
   * @throws OWLOntologyCreationException se ocorrer erro na criação da
   *                                      ontologia
   * @throws IllegalArgumentException     se a coleção de axiomas for nula
   */
  /**
   * Adiciona os axiomas de uma ontologia.
   *
   * @param ontologiaDTO ontologia de origem
   * @param hasAxiomas   fornecedor dos axiomas
   */
  @Override
  public void addAxioms(OntologiaDTO ontologiaDTO, HasAxiomas hasAxiomas)
    throws OWLParserException, OWLOntologyCreationException {

    Objects.requireNonNull(ontologiaDTO, "ontologiaDTO cannot be null");
    Objects.requireNonNull(hasAxiomas, "Axiomas collection cannot be null");

    // Convert OntologiaDTO to OWLOntology
    OWLOntology ontology = parseOntology(
        ontologiaDTO.getFormato().name(),
        ontologiaDTO.getConteudo(),
        ontologiaDTO.getPrefixo(),
        ontologiaDTO.getIri()
    );
    OWLOntologyManager manager = ontology.getOWLOntologyManager();

    String cabecalho = cabecalhoAxioma(ontologiaDTO);
    for (AxiomaDTO axiom : hasAxiomas.getAxiomas()) {
      StringDocumentSource source = new StringDocumentSource(cabecalho
          + axiom.getExpressao()) {
        @Override
        public Optional<OWLDocumentFormat> getFormat() {
          return Optional.of(createDocumentFormat());
        }
      };
      // Um gerenciador temporário evita conflito de IRI com a ontologia de destino.
      OWLOntologyManager axiomManager = OWLManager.createConcurrentOWLOntologyManager();
      OWLOntology axiomsOntology = axiomManager
          .loadOntologyFromOntologyDocument(source);
      manager.addAxioms(ontology, axiomsOntology.getAxioms());
    }

    // Update the OntologiaDTO content with the updated ontology
    String updatedContent = saveOntologyToString(ontology);
    ontologiaDTO.setConteudo(updatedContent);
    ontologiaDTO.setUltimaModificacao(LocalDateTime.now());

  }

  /**
   * Monta o cabeçalho Manchester (prefixo e ontologia) usado ao carregar um
   * axioma isolado como documento de ontologia.
   *
   * @param ontologiaDTO ontologia de origem do axioma
   * @return cabeçalho Manchester terminado por linha em branco
   */
  private String cabecalhoAxioma(OntologiaDTO ontologiaDTO) {
    StringBuilder cabecalho = new StringBuilder();
    String prefixo = ontologiaDTO.getPrefixo();
    String namespace = ontologiaDTO.getNamespace() != null && !ontologiaDTO.getNamespace().isBlank()
        ? ontologiaDTO.getNamespace()
        : ontologiaDTO.getIri();
    if (prefixo != null && !prefixo.isBlank() && namespace != null && !namespace.isBlank()) {
      cabecalho.append("Prefix: ").append(prefixo).append(": <").append(namespace).append(">\n");
    }
    if (ontologiaDTO.getIri() != null && !ontologiaDTO.getIri().isBlank()) {
      cabecalho.append("Ontology: <").append(ontologiaDTO.getIri()).append(">\n");
    }
    return cabecalho.append('\n').toString();
  }

  @Override
  public AnaliseInferenciaDTO checkInferrences(OntologiaDTO ontologiaDTO) {
    try {
      Objects.requireNonNull(ontologiaDTO, "ontologiaDTO cannot be null");
      Objects.requireNonNull(reasonerService, "reasonerService must be set before calling this method");

      // Convert OntologiaDTO to OWLOntology
      OWLOntology ontology = parseOntology(
          ontologiaDTO.getFormato().name(),
          ontologiaDTO.getConteudo(),
          ontologiaDTO.getPrefixo(),
          ontologiaDTO.getIri()
      );
      OWLOntologyManager manager = ontology.getOWLOntologyManager();

      // Carrega a ontologia no reasoner
      reasonerService.refreshReasoner(ontology);

      boolean isConsistent = reasonerService.isConsistent();

      if (isConsistent) {
        List<AxiomaDTO> axiomasInferidos = extractInferredAxioms(ontology, reasonerService
            .performInferences(ontology));
        AnaliseInferenciaDTO resultado = new AnaliseInferenciaDTO(isConsistent,
                                                                  new ArrayList<>(),
                                                                  axiomasInferidos,
                                                                  axiomasInferidos
                                                                      .size());
        reasonerService.classify();
        return resultado;
      }
      return new AnaliseInferenciaDTO(false,
                                      reasonerService
                                          .detectInconsistencies(ontology),
                                      new ArrayList<>(), 0);

    } catch (org.semanticweb.owlapi.reasoner.InconsistentOntologyException e) {
      return new AnaliseInferenciaDTO(false, Arrays.asList(String
          .format("Expressão: %s\nErro: %s", new ArrayList<>(),
                  e.getLocalizedMessage())), new ArrayList<>(), 0);
    } catch (org.semanticweb.owlapi.reasoner.ReasonerInterruptedException e) {
      return new AnaliseInferenciaDTO(false, Arrays.asList(String
          .format("Expressão: %s\nErro: %s", new ArrayList<>(),
                  e.getLocalizedMessage())), new ArrayList<>(), 0);
    } catch (OWLParserException | OWLOntologyCreationException e) {
        return new AnaliseInferenciaDTO(false, Arrays.asList(String
            .format("Expressão: %s\nErro: %s", new ArrayList<>(),
                e.getLocalizedMessage())), new ArrayList<>(), 0);
    }
  }

  /**
   * Cria um objeto AxiomaDTO com as propriedades padrão.
   *
   * @param expressao a expressão Manchester (não pode ser nula ou vazia)
   * @return o AxiomaDTO configurado
   * @throws IllegalArgumentException se expressao ou tipo forem nulos
   */
  @Override
  public AxiomaDTO criarAxioma(String expressao, String uri, String prefix, String version) {
    Objects.requireNonNull(expressao, "Expressão não pode ser nula");

    AxiomaDTO dto = new AxiomaDTO();
    dto.setExpressao(expressao);
    dto.setConsistente(true);
    dto.setInferido(false);
    dto.setAtivo(true);
    dto.setUri(uri);
    dto.setPrefix(prefix);
    dto.setUriVersion(version);
    return dto;
  }

  /**
   * Extrai axiomas inferidos que não estavam presentes na ontologia original.
   *
   * @param axioms conjunto de axiomas da ontologia inferida
   * @return lista de novos axiomas inferidos
   * @throws OWLParserException
   */
  public List<AxiomaDTO> extractInferredAxioms(OWLOntology ontology, Set<OWLAxiom> axioms)
    throws OWLParserException {
    Objects.requireNonNull(ontology, "ontology cannot be null");
    List<AxiomaDTO> inferredAxioms = new ArrayList<>();
    for (OWLAxiom axiom : axioms) {
      if (!ontology.containsAxiom(axiom)) {
        convertAndAddInferredAxiom(axiom, inferredAxioms);
      }
    }

    return inferredAxioms;
  }

  /**
   * Converte um axioma OWL para formato Manchester e o adiciona à lista de
   * axiomas inferidos.
   *
   * @param axiom         o axioma OWL a ser convertido (não pode ser nulo)
   * @param currentAxioms lista onde o axioma convertido será adicionado
   * @throws OWLParserException
   */
  private AxiomaDTO convertAndAddInferredAxiom(OWLAxiom axiom,
                                               List<AxiomaDTO> currentAxioms)
    throws OWLParserException {
    AxiomaDTO inferredAxiom = convertOWLAxiomToDTO(axiom, "", "", "");
    if (inferredAxiom != null) {
      inferredAxiom.setInferido(true);
      currentAxioms.add(inferredAxiom);
    }
    return inferredAxiom;
  }

  /**
   * Converte um axioma OWL para o formato Manchester.
   *
   * @param axiom o axioma OWL a ser convertido (não pode ser nulo)
   * @return o axioma convertido para formato Manchester, ou {@code null} se o
   *         tipo não for suportado
   * @throws IllegalArgumentException se o axioma for nulo
   */
  public AxiomaDTO convertOWLAxiomToDTO(OWLAxiom axiom, String uri, String prefix, String version)
    throws OWLParserException {
    try {
      Objects.requireNonNull(axiom, "Axiom cannot be null");
      OWLOntologyManager manager = OWLManager
          .createConcurrentOWLOntologyManager();
      OWLOntology tempOntology = createOntology(manager, uri, version);
      tempOntology.addAxiom(axiom);
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      manager.saveOntology(tempOntology, createDocumentFormat(), baos);
      manager.clearOntologies();
      return criarAxioma(baos.toString(), uri, prefix, version);
    } catch (OWLOntologyStorageException e) {
      throw new OWLParserException(e.getLocalizedMessage(), e);
    } catch (org.semanticweb.owlapi.model.OWLOntologyCreationException e) {
      throw new OWLParserException(e.getLocalizedMessage(), e);
    }
  }

  /**
   * @return
   */
  @Override
  public OWLDocumentFormat createDocumentFormat() {
    return new ManchesterSyntaxDocumentFormat();
  }

  @Override
  public void addAxiom(OntologiaDTO ontologiaDTO, HasAxiomas hasAxiomas, AxiomaDTO axioma) {
    try {
      Objects.requireNonNull(ontologiaDTO, "ontologiaDTO cannot be null");
      Objects.requireNonNull(hasAxiomas, "hasAxiomas cannot be null");
      Objects.requireNonNull(axioma, "axioma cannot be null");

      // Convert OntologiaDTO to OWLOntology
      OWLOntology ontology = parseOntology(
          ontologiaDTO.getFormato().name(),
          ontologiaDTO.getConteudo(),
          ontologiaDTO.getPrefixo(),
          ontologiaDTO.getIri()
      );
      OWLOntologyManager manager = ontology.getOWLOntologyManager();

      addAxioms(ontologiaDTO, () -> Arrays.asList(axioma));
      checkInferrences(ontologiaDTO);
      hasAxiomas.getAxiomas().add(axioma);
    } catch (OWLParserException e) {
      axioma.setConsistente(false);
      throw new IllegalArgumentException("AxiomaDTO inválido: "
          + e.getMessage(), e);
    } catch (OWLOntologyCreationException e) {
      axioma.setConsistente(false);
      throw new IllegalArgumentException("AxiomaDTO inválido: "
          + e.getMessage(), e);
    }
  }

  /**
   * Adiciona um axioma em sintaxe Manchester.
   *
   * @param ontologiaDTO   ontologia de destino
   * @param manchesterAxiom axioma em Manchester
   * @return axioma persistido
   */
  @Override
  public AxiomaDTO addAxiom(OntologiaDTO ontologiaDTO, String manchesterAxiom)
    throws OWLParserException, OWLOntologyCreationException {
    Objects.requireNonNull(ontologiaDTO, "ontologiaDTO cannot be null");
    Objects.requireNonNull(manchesterAxiom, "manchesterAxiom cannot be null");

    try {
      // Create AxiomaDTO from Manchester syntax
      AxiomaDTO axiomaDTO = criarAxioma(
          manchesterAxiom,
          ontologiaDTO.getIri(),
          ontologiaDTO.getPrefixo(),
          ontologiaDTO.getVersao() != null ? ontologiaDTO.getVersao() : "1.0"
      );

      // Add the axiom to the ontology using the existing addAxiom method
      var hasAxiomas = new HasAxiomas() {
        @Override
        public List<AxiomaDTO> getAxiomas() {
          return new ArrayList<>();
        }
      };

      addAxiom(ontologiaDTO, hasAxiomas, axiomaDTO);

      return axiomaDTO;
    } catch (RuntimeException e) {
      throw new OWLParserException("Failed to add Manchester axiom: " + e.getMessage(), e);
    }
  }

  /**
   * Executa add axiom.
   *
   * @param manager gerenciador
   * @param ontology ontologia
   * @param hasAxiomas fornecedor de axiomas
   * @param axioma axioma
   */
  public void addAxiom(OWLOntologyManager manager, OWLOntology ontology, HasAxiomas hasAxiomas, AxiomaDTO axioma) {
    // Convert OWL API objects to DTO and call DTO-based method
    try {
      String content = saveOntologyToString(ontology);
      OntologiaDTO ontologiaDTO = OntologiaDTO.builder()
          .conteudo(content)
          .formato(OntologyFormat.MANCHESTER)
          .iri(ontology.getOntologyID().getOntologyIRI().toString())
          .prefixo("ex")
          .dataCriacao(LocalDateTime.now())
          .ultimaModificacao(LocalDateTime.now())
          .build();

      addAxiom(ontologiaDTO, hasAxiomas, axioma);
    } catch (RuntimeException e) {
      throw new RuntimeException("Failed to add axiom using OWL API objects", e);
    }
  }

  /**
   * Adiciona os axiomas ao gerenciador/ontologia OWL.
   *
   * @param manager   gerenciador de ontologias
   * @param ontology  ontologia de destino
   * @param hasAxiomas fornecedor dos axiomas
   */
  public void addAxioms(OWLOntologyManager manager, OWLOntology ontology, HasAxiomas hasAxiomas)
    throws OWLParserException, OWLOntologyCreationException {
    // Convert OWL API objects to DTO and call DTO-based method
    String content = saveOntologyToString(ontology);
    OntologiaDTO ontologiaDTO = OntologiaDTO.builder()
        .conteudo(content)
        .formato(OntologyFormat.MANCHESTER)
        .iri(ontology.getOntologyID().getOntologyIRI().toString())
        .prefixo("ex")
        .dataCriacao(LocalDateTime.now())
        .ultimaModificacao(LocalDateTime.now())
        .build();

    addAxioms(ontologiaDTO, hasAxiomas);
  }

  /**
   * Realiza inferências sobre a ontologia OWL.
   *
   * @param manager  gerenciador de ontologias
   * @param ontology ontologia a analisar
   * @return análise das inferências
   */
  public AnaliseInferenciaDTO checkInferrences(OWLOntologyManager manager, OWLOntology ontology) {
    // Convert OWL API objects to DTO and call DTO-based method
    String content = saveOntologyToString(ontology);
    OntologiaDTO ontologiaDTO = OntologiaDTO.builder()
        .conteudo(content)
        .formato(OntologyFormat.MANCHESTER)
        .iri(ontology.getOntologyID().getOntologyIRI().toString())
        .prefixo("ex")
        .dataCriacao(LocalDateTime.now())
        .ultimaModificacao(LocalDateTime.now())
        .build();

    return checkInferrences(ontologiaDTO);
  }

  /**
   * Carrega uma ontologia a partir de um conjunto de axiomas.
   *
   * @param manager gerenciador de ontologias
   * @param axiomas axiomas de origem
   * @return ontologia carregada
   */
  public OWLOntology loadOntologyFromAxioms(OWLOntologyManager manager, Set<OWLAxiom> axiomas)
    throws OWLOntologyCreationException {
    Objects.requireNonNull(manager, "manager cannot be null");
    Objects.requireNonNull(axiomas, "Axiomas cannot be null");
    OWLOntology newOntology = manager.createOntology();
    manager.addAxioms(newOntology, axiomas);
    return newOntology;
  }

  private String saveOntologyToString(OWLOntology ontology) {
    try {
      java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
      ontology.getOWLOntologyManager().saveOntology(ontology, createDocumentFormat(), baos);
      return baos.toString();
    } catch (OWLOntologyStorageException e) {
      throw new RuntimeException("Failed to save ontology to string", e);
    }
  }

  /**
   * Interpreta o conteúdo textual de uma ontologia.
   *
   * @param format formato do conteúdo
   * @param content conteúdo da ontologia
   * @param prefix prefixo do documento
   * @param uri     IRI da ontologia
   * @return ontologia interpretada
   */
  public OWLOntology parseOntology(String format, String content, String prefix, String uri)
    throws OWLParserException, OWLOntologyCreationException {
    Objects.requireNonNull(format, "Format cannot be null");
    Objects.requireNonNull(content, "Content cannot be null");
    Objects.requireNonNull(prefix, "Prefix cannot be null");
    Objects.requireNonNull(uri, "URI cannot be null");

    OWLOntologyManager tempManager = OWLManager.createConcurrentOWLOntologyManager();
    OWLDocumentFormat documentFormat = determineDocumentFormat(format);

    StringDocumentSource source = new StringDocumentSource(content) {
      @Override
      public Optional<OWLDocumentFormat> getFormat() {
        return Optional.of(documentFormat);
      }
    };

    try {
      OWLOntology parsedOntology = tempManager.loadOntologyFromOntologyDocument(source);

      // Set up prefix manager for the parsed ontology
      DefaultPrefixManager prefixManager = createPrefixManager(prefix, uri);
      CoreBidirectionalShortFormProvider shortFormProvider =
        new CoreBidirectionalShortFormProvider(tempManager, parsedOntology.getImportsClosure(), prefixManager);

      return parsedOntology;
    } catch (OWLOntologyCreationException e) {
      throw new OWLParserException("Failed to parse ontology: " + e.getLocalizedMessage(), e);
    }
  }

  private OWLDocumentFormat determineDocumentFormat(String format) throws OWLParserException {
    String normalizedFormat = format.toUpperCase().trim();

    switch (normalizedFormat) {
      case "MANCHESTER":
      case "MANCHESTER_SYNTAX":
        return new ManchesterSyntaxDocumentFormat();
      case "RDF":
      case "RDF/XML":
      case "RDFXML":
        return new RDFXMLDocumentFormat();
      case "TURTLE":
      case "TTL":
        return new TurtleDocumentFormat();
      case "OWL":
      case "OWL/XML":
      case "OWLXML":
        return new OWLXMLDocumentFormat();
      default:
        throw new OWLParserException("Unsupported ontology format: " + format);
    }
  }




  /**
   * Valida a consistência de um axioma isolado.
   *
   * @param axiom axioma a validar
   * @return resultado da validação
   */
  public ResultadoValidacaoDTO validarAxioma(AxiomaDTO axiom) {
    long inicio = System.currentTimeMillis();
    log.debug("Validando axioma: {}", axiom);
    try {
      return validarOntologiaTemporaria(axiom.getExpressao(), inicio,
          "Axioma é consistente com a ontologia atual",
          "Axioma causa inconsistência na ontologia");
    } catch (RuntimeException e) {
      return resultadoErro(e, inicio);
    }
  }

  /**
   * Valida a consistência de uma lista de axiomas.
   *
   * @param axioms lista de axiomas a validar
   * @return resultado da validação
   */
  public ResultadoValidacaoDTO validarAxiomas(List<AxiomaDTO> axioms) {
    long inicio = System.currentTimeMillis();
    log.debug("Validando {} axiomas", axioms.size());
    try {
      StringBuilder conteudo = new StringBuilder();
      for (AxiomaDTO axiom : axioms) {
        conteudo.append(axiom.getExpressao()).append('\n');
      }
      return validarOntologiaTemporaria(conteudo.toString(), inicio,
          "Todos os axiomas são consistentes com a ontologia atual",
          "Axiomas causam inconsistência na ontologia");
    } catch (RuntimeException e) {
      return resultadoErro(e, inicio);
    }
  }

  /**
   * Valida a consistência da ontologia atual.
   *
   * @param ontologiaDTO ontologia a validar
   * @return resultado da validação
   */
  public ResultadoValidacaoDTO validarOntologiaAtual(OntologiaDTO ontologiaDTO) {
    long inicio = System.currentTimeMillis();
    log.debug("Validando ontologia atual");
    try {
      return analisar(ontologiaDTO, inicio,
          "Ontologia é consistente", "Ontologia contém inconsistências");
    } catch (RuntimeException e) {
      return resultadoErro(e, inicio);
    }
  }

  private ResultadoValidacaoDTO validarOntologiaTemporaria(String expressao, long inicio,
      String explicacaoConsistente, String explicacaoInconsistente) {
    OntologiaDTO ontologiaDTO = OntologiaDTO.builder()
        .conteudo("Prefix: ex: <http://example.com/>\nOntology: <http://example.com/>\n\n"
            + expressao)
        .formato(OntologyFormat.MANCHESTER)
        .iri("http://example.com/")
        .prefixo("ex")
        .dataCriacao(LocalDateTime.now())
        .ultimaModificacao(LocalDateTime.now())
        .build();
    return analisar(ontologiaDTO, inicio, explicacaoConsistente, explicacaoInconsistente);
  }

  private ResultadoValidacaoDTO analisar(OntologiaDTO ontologiaDTO, long inicio,
      String explicacaoConsistente, String explicacaoInconsistente) {
    var analise = checkInferrences(ontologiaDTO);
    long tempo = System.currentTimeMillis() - inicio;
    if (analise.isConsistente()) {
      log.debug(explicacaoConsistente);
      return ResultadoValidacaoDTO.builder()
          .consistente(true)
          .explicacao(explicacaoConsistente)
          .iteracoesUsadas(1)
          .tempoProcessamentoMs(tempo)
          .build();
    }
    log.warn("{}: {}", explicacaoInconsistente, analise.getInconsistencias());
    return ResultadoValidacaoDTO.builder()
        .consistente(false)
        .classesInsatisfativeis(analise.getInconsistencias())
        .explicacao(explicacaoInconsistente)
        .iteracoesUsadas(1)
        .tempoProcessamentoMs(tempo)
        .build();
  }

  private ResultadoValidacaoDTO resultadoErro(RuntimeException e, long inicio) {
    log.error("Erro na validação de ontologia", e);
    return ResultadoValidacaoDTO.builder()
        .consistente(false)
        .explicacao("Erro na validação: " + e.getMessage())
        .iteracoesUsadas(1)
        .tempoProcessamentoMs(System.currentTimeMillis() - inicio)
        .build();
  }
}
