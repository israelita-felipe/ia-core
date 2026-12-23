package com.ia.core.llm.service.session;

import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.llm.service.session.port.LlmSessionRepositoryPort;
import com.ia.core.llm.model.session.LlmSessionStatus;
import com.ia.core.llm.model.session.SessionType;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.owl.service.DefaultOwlService;
import com.ia.core.owl.service.model.axioma.AxiomaDTO;
import com.ia.core.owl.service.exception.OWLParserException;
import com.ia.core.owl.service.model.AnaliseInferenciaDTO;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.annotations.TransactionalWrite;
import com.ia.core.service.exception.ServiceException;
import org.semanticweb.owlapi.model.OWLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * Sessões de ontologia: criação, consulta e atualização da ontologia de uma
 * sessão (axiomas Manchester, checagem de consistência OWL e contadores).
 * <p>
 * Extraído de {@link LlmSessionService} para manter responsabilidades separadas
 * (SRP): o ciclo de vida da sessão fica em {@link LlmSessionService} e o
 * processamento ontológico fica aqui.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmSessionService
 * @see DefaultOwlService
 */
@Service
public class OntologiaSessaoService {

  private static final Logger log = LoggerFactory.getLogger(OntologiaSessaoService.class);

  private final LlmSessionRepositoryPort llmSessionRepository;
  private final DefaultOwlService owlService;

  /**
   * @param llmSessionRepository repositório de sessões LLM
   * @param owlService           serviço OWL
   */
  public OntologiaSessaoService(LlmSessionRepositoryPort llmSessionRepository,
                                DefaultOwlService owlService) {
    this.llmSessionRepository = llmSessionRepository;
    this.owlService = owlService;
  }

  /**
   * Cria uma sessão do tipo {@link SessionType#CONVERSA_ONTOLOGIA} com uma
   * ontologia inicial vazia.
   *
   * @param sessionId identificador da sessão
   * @param usuarioId ID do usuário proprietário
   * @param dominio   domínio temático da conversação
   * @return DTO da sessão criada
   * @throws ServiceException se o sessionId já existir
   */
  @TransactionalWrite
  public LlmSessionDTO createOntologySession(String sessionId, String usuarioId,
                                             String dominio) {
    log.debug("Criando sessão de ontologia: sessionId={}, usuarioId={}, dominio={}",
        sessionId, usuarioId, dominio);

    if (llmSessionRepository.existsBySessionId(sessionId)) {
      throw new ServiceException(
          "llm.session.error.sessionId.exists",
          String.format("Sessão já existe com sessionId: %s", sessionId));
    }

    LlmSession saved = llmSessionRepository.save(novaSessaoOntologia(sessionId, usuarioId, dominio));
    log.debug("Sessão de ontologia criada: id={}, sessionId={}", saved.getId(), saved.getSessionId());
    return LlmSessionMapper.toDTO(saved);
  }

  private LlmSession novaSessaoOntologia(String sessionId, String usuarioId, String dominio) {
    return LlmSession.builder()
        .sessionId(sessionId)
        .tipoSessao(SessionType.CONVERSA_ONTOLOGIA)
        .usuarioId(usuarioId)
        .status(LlmSessionStatus.ATIVA)
        .dominio(dominio)
        .contextoOntologia(ontologiaInicial(sessionId))
        .totalAxiomasExtraidos(0)
        .ontologiaConsistente(true)
        .inconsistenciasCorrigidas(0)
        .dataInicio(OffsetDateTime.now())
        .ultimaAtividade(OffsetDateTime.now())
        .build();
  }

  private static String ontologiaInicial(String sessionId) {
    String iri = "http://example.com/ontologia/" + sessionId;
    return String.format("Prefix: ctx: <%s#>\nOntology: <%s>\n\n", iri, iri);
  }

  /**
   * Busca uma sessão de ontologia pelo sessionId.
   *
   * @param sessionId identificador da sessão
   * @return sessão, ou vazio se não encontrada ou não for do tipo CONVERSA_ONTOLOGIA
   */
  @TransactionalReadOnly
  public Optional<LlmSessionDTO> findOntologySession(String sessionId) {
    return llmSessionRepository.findBySessionId(sessionId)
        .filter(s -> s.getTipoSessao() == SessionType.CONVERSA_ONTOLOGIA)
        .map(LlmSessionMapper::toDTO);
  }

  /**
   * Atualiza a ontologia de uma sessão a partir de um axioma Manchester:
   * faz o parsing, adiciona à ontologia, valida consistência via Openllet e
   * atualiza os contadores.
   *
   * @param sessionId       identificador da sessão
   * @param manchesterAxiom axioma em sintaxe Manchester OWL
   * @return DTO da sessão atualizada
   * @throws ServiceException se a sessão não for encontrada, não for do tipo
   *                          CONVERSA_ONTOLOGIA ou o axioma for inválido
   */
  @TransactionalWrite
  public LlmSessionDTO updateOntology(String sessionId, String manchesterAxiom) {
    log.debug("Atualizando ontologia: sessionId={}", sessionId);
    LlmSession session = requireOntologySession(sessionId);
    try {
      OntologiaDTO ontologiaDTO = toOntologiaDTO(session);
      AxiomaDTO axiomaDTO = owlService.addAxiom(ontologiaDTO, manchesterAxiom);
      ontologiaDTO.setUltimaModificacao(java.time.LocalDateTime.now());
      AnaliseInferenciaDTO analise = owlService.checkInferrences(ontologiaDTO);
      boolean consistente = analise.isConsistente();
      int totalAxiomas = analise.getAxiomasInferidos() != null
          ? analise.getAxiomasInferidos().size() : 0;
      aplicarResultado(session, ontologiaDTO.getConteudo(), consistente, totalAxiomas);
      LlmSession saved = llmSessionRepository.save(session);
      log.debug("Ontologia atualizada: sessionId={}, axioma={}, consistente={}",
          sessionId, axiomaDTO.getUri(), consistente);
      return LlmSessionMapper.toDTO(saved);
    } catch (OWLParserException | OWLException | RuntimeException e) {
      log.error("Erro ao processar axioma Manchester para sessão {}: {}", sessionId, e.getMessage());
      throw new ServiceException(
          "llm.session.error.ontology.parse",
          String.format("Erro ao processar axioma: %s", e.getMessage()));
    }
  }

  /**
   * Substitui a ontologia da sessão pelo conteúdo de um {@link OntologiaDTO},
   * valida consistência e atualiza os contadores.
   *
   * @param sessionId    identificador da sessão
   * @param ontologiaDTO ontologia a aplicar
   * @return DTO da sessão atualizada
   * @throws ServiceException se a sessão não for encontrada, não for do tipo
   *                          CONVERSA_ONTOLOGIA ou a ontologia for inválida
   */
  @TransactionalWrite
  public LlmSessionDTO updateOntologyFromDTO(String sessionId, OntologiaDTO ontologiaDTO) {
    log.debug("Atualizando ontologia a partir de DTO: sessionId={}", sessionId);
    LlmSession session = requireOntologySession(sessionId);
    try {
      String conteudo = ontologiaDTO.getConteudo();
      if (conteudo == null || conteudo.isBlank()) {
        throw new IllegalArgumentException("Conteúdo da ontologia não pode ser vazio");
      }
      AnaliseInferenciaDTO analise = owlService.checkInferrences(ontologiaDTO);
      boolean consistente = analise.isConsistente();
      int totalAxiomas = analise.getAxiomasInferidos() != null
          ? analise.getAxiomasInferidos().size() : 0;
      aplicarResultado(session, conteudo, consistente, totalAxiomas);
      LlmSession saved = llmSessionRepository.save(session);
      log.debug("Ontologia atualizada via DTO: sessionId={}, consistente={}", sessionId, consistente);
      return LlmSessionMapper.toDTO(saved);
    } catch (RuntimeException e) {
      log.error("Erro ao processar ontologia DTO para sessão {}: {}", sessionId, e.getMessage());
      throw new ServiceException(
          "llm.session.error.ontology.parse",
          String.format("Erro ao processar ontologia: %s", e.getMessage()));
    }
  }

  private LlmSession requireOntologySession(String sessionId) {
    LlmSession session = llmSessionRepository.findBySessionId(sessionId)
        .orElseThrow(() -> new ServiceException(
            "llm.session.error.notFound",
            String.format("Sessão não encontrada com sessionId: %s", sessionId)));
    if (session.getTipoSessao() != SessionType.CONVERSA_ONTOLOGIA) {
      throw new ServiceException(
          "llm.session.error.tipoSessao.invalid",
          String.format("Sessão %s não é do tipo CONVERSA_ONTOLOGIA", sessionId));
    }
    return session;
  }

  private void aplicarResultado(LlmSession session, String conteudo, boolean consistente,
                                int totalAxiomas) {
    session.setContextoOntologia(conteudo);
    session.setTotalAxiomasExtraidos(totalAxiomas);
    session.setOntologiaConsistente(consistente);
    session.setUltimaAtividade(OffsetDateTime.now());
    if (!consistente) {
      session.setInconsistenciasCorrigidas(session.getInconsistenciasCorrigidas() + 1);
      log.warn("Ontologia da sessão {} inconsistente após atualização", session.getSessionId());
    }
  }

  private OntologiaDTO toOntologiaDTO(LlmSession session) {
    String conteudo = session.getContextoOntologia();
    if (conteudo == null || conteudo.isBlank()) {
      conteudo = String.format(
          "Prefix: ctx: <http://example.com/ontologia/%s#>\nOntology: <http://example.com/ontologia/%s>\n\n",
          session.getSessionId(), session.getSessionId());
    }
    return OntologiaDTO.builder()
        .conteudo(conteudo)
        .formato(com.ia.core.llm.model.ontologia.OntologyFormat.MANCHESTER)
        .iri("http://example.com/ontologia/" + session.getSessionId())
        .prefixo("ctx")
        .namespace("http://example.com/ontologia/" + session.getSessionId() + "#")
        .versao("1.0")
        .consistente(session.getOntologiaConsistente())
        .dataCriacao(java.time.LocalDateTime.now())
        .ultimaModificacao(java.time.LocalDateTime.now())
        .build();
  }
}
