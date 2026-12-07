package com.ia.core.llm.service.session;

import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.llm.model.session.LlmSessionRepository;
import com.ia.core.llm.model.session.LlmSessionStatus;
import com.ia.core.llm.model.session.SessionType;
import com.ia.core.llm.service.agente.AgenteRepository;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.owl.service.DefaultOwlService;
import com.ia.core.owl.service.model.axioma.AxiomaDTO;
import com.ia.core.owl.service.exception.OWLParserException;
import com.ia.core.owl.service.model.AnaliseInferenciaDTO;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.annotations.TransactionalWrite;
import com.ia.core.service.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Serviço unificado de sessão LLM.
 * <p>
 * Fornece operações de CRUD e gerenciamento de memória para sessões unificadas
 * do LLM, substituindo {@code ChatSessionCrudService}, {@code ChatSessionService}
 * e {@code AgentSessionService}.
 * <p>
 * Implementa a regra de negócio <b>RN001</b>: sessão de chat é criada
 * automaticamente se não existir, através do método
 * {@link #ensureSessionExists(String, String)}.
 * <p>
 * Para sessões de tipo {@link SessionType#CONVERSA_ONTOLOGIA}, fornece métodos
 * de gerenciamento de ontologia: parsing Manchester OWL, validação de consistência
 * via Openllet Reasoner, contagem de axiomas e correção de inconsistências.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmSession
 * @see LlmSessionDTO
 * @see LlmSessionRepository
 * @see LlmSessionStatus
 * @see SessionType
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LlmSessionService {

    private final LlmSessionRepository llmSessionRepository;
    private final AgenteRepository agenteRepository;

    /**
     * Cria uma nova sessão de chat.
     * <p>
     * Valida se o sessionId já não está em uso e, se um agenteId for informado,
     * verifica se o agente existe antes de persistir.
     *
     * @param sessionId  identificador externo da sessão
     * @param tipoSessao tipo da sessão (ex: CHAT, AGENTE, CONVERSA_ONTOLOGIA)
     * @param usuarioId  ID do usuário proprietário
     * @param agenteId   ID do agente associado (opcional)
     * @return DTO da sessão criada
     * @throws ServiceException se o sessionId já existir, o tipo for inválido
     *                          ou o agente não for encontrado
     */
    @TransactionalWrite
    public LlmSessionDTO createSession(String sessionId, String tipoSessao,
                                       String usuarioId, Long agenteId) {
        log.debug("Criando sessão: sessionId={}, tipoSessao={}, usuarioId={}, agenteId={}",
            sessionId, tipoSessao, usuarioId, agenteId);

        if (llmSessionRepository.existsBySessionId(sessionId)) {
            throw new ServiceException(
                "llm.session.error.sessionId.exists",
                String.format("Sessão já existe com sessionId: %s", sessionId));
        }

        SessionType tipo = parseSessionType(tipoSessao);

        LlmSession session = LlmSession.builder()
            .sessionId(sessionId)
            .tipoSessao(tipo)
            .usuarioId(usuarioId)
            .status(LlmSessionStatus.ATIVA)
            .dataInicio(OffsetDateTime.now())
            .ultimaAtividade(OffsetDateTime.now())
            .build();

        if (agenteId != null) {
            var agente = agenteRepository.findById(agenteId)
                .orElseThrow(() -> new ServiceException(
                    "llm.session.error.agente.notFound",
                    String.format("Agente não encontrado com ID: %d", agenteId)));
            session.setAgente(agente);
        }

        LlmSession saved = llmSessionRepository.save(session);
        log.debug("Sessão criada com sucesso: id={}, sessionId={}", saved.getId(),
            saved.getSessionId());

        return toDTO(saved);
    }

    /**
     * Busca uma sessão pelo sessionId.
     *
     * @param sessionId identificador da sessão
     * @return Optional contendo o DTO da sessão, ou vazio se não encontrada
     */
    @TransactionalReadOnly
    public Optional<LlmSessionDTO> findBySessionId(String sessionId) {
        log.debug("Buscando sessão por sessionId: {}", sessionId);
        return llmSessionRepository.findBySessionId(sessionId)
            .map(this::toDTO);
    }

    /**
     * Lista todas as sessões de um usuário.
     *
     * @param usuarioId ID do usuário
     * @return lista de DTOs de sessão do usuário
     */
    @TransactionalReadOnly
    public List<LlmSessionDTO> findByUsuarioId(String usuarioId) {
        log.debug("Listando sessões do usuário: {}", usuarioId);
        return llmSessionRepository.findByUsuarioId(usuarioId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Lista todas as sessões com um determinado status.
     *
     * @param status status da sessão (ex: ATIVA, ENCERRADA, PAUSADA, PENDENTE)
     * @return lista de DTOs de sessão com o status informado
     * @throws ServiceException se o status for inválido
     */
    @TransactionalReadOnly
    public List<LlmSessionDTO> findByStatus(String status) {
        log.debug("Listando sessões por status: {}", status);
        LlmSessionStatus sessionStatus = parseSessionStatus(status);
        return llmSessionRepository.findByStatus(sessionStatus).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Encerra uma sessão, definindo seu status como ENCERRADA e preenchendo a
     * data de fim.
     *
     * @param sessionId identificador da sessão
     * @throws ServiceException se a sessão não for encontrada
     */
    @TransactionalWrite
    public void endSession(String sessionId) {
        log.debug("Encerrando sessão: sessionId={}", sessionId);

        LlmSession session = llmSessionRepository.findBySessionId(sessionId)
            .orElseThrow(() -> new ServiceException(
                "llm.session.error.notFound",
                String.format("Sessão não encontrada com sessionId: %s", sessionId)));

        session.setStatus(LlmSessionStatus.ENCERRADA);
        session.setDataFim(OffsetDateTime.now());
        session.setUltimaAtividade(OffsetDateTime.now());

        llmSessionRepository.save(session);
        log.debug("Sessão encerrada com sucesso: sessionId={}", sessionId);
    }

    /**
     * Verifica se uma sessão está ativa.
     *
     * @param sessionId identificador da sessão
     * @return {@code true} se a sessão existir e estiver com status ATIVA
     */
    @TransactionalReadOnly
    public boolean isSessionActive(String sessionId) {
        log.debug("Verificando se sessão está ativa: sessionId={}", sessionId);
        return llmSessionRepository.findBySessionId(sessionId)
            .map(session -> session.getStatus() == LlmSessionStatus.ATIVA)
            .orElse(false);
    }

    /**
     * Limpa o histórico de conversa de uma sessão.
     *
     * @param sessionId identificador da sessão
     * @throws ServiceException se a sessão não for encontrada
     */
    @TransactionalWrite
    public void clearSessionHistory(String sessionId) {
        log.debug("Limpando histórico da sessão: sessionId={}", sessionId);

        LlmSession session = llmSessionRepository.findBySessionId(sessionId)
            .orElseThrow(() -> new ServiceException(
                "llm.session.error.notFound",
                String.format("Sessão não encontrada com sessionId: %s", sessionId)));

        session.setHistorico(null);
        session.setUltimaAtividade(OffsetDateTime.now());

        llmSessionRepository.save(session);
        log.debug("Histórico limpo com sucesso: sessionId={}", sessionId);
    }

    /**
     * Garante que uma sessão exista, criando-a automaticamente se necessário.
     * <p>
     * Implementa a regra de negócio <b>RN001</b>: sessão de chat criada
     * automaticamente se não existir.
     *
     * @param sessionId identificador da sessão
     * @param usuarioId ID do usuário proprietário
     * @return DTO da sessão existente ou recém-criada
     */
    @TransactionalWrite
    public LlmSessionDTO ensureSessionExists(String sessionId, String usuarioId) {
        log.debug("Garantindo existência da sessão: sessionId={}, usuarioId={}",
            sessionId, usuarioId);

        return llmSessionRepository.findBySessionId(sessionId)
            .map(this::toDTO)
            .orElseGet(() -> {
                log.debug("Sessão não encontrada, criando nova: sessionId={}", sessionId);
                LlmSession session = LlmSession.builder()
                    .sessionId(sessionId)
                    .tipoSessao(SessionType.CHAT)
                    .usuarioId(usuarioId)
                    .status(LlmSessionStatus.ATIVA)
                    .dataInicio(OffsetDateTime.now())
                    .ultimaAtividade(OffsetDateTime.now())
                    .build();
                LlmSession saved = llmSessionRepository.save(session);
                return toDTO(saved);
            });
    }

    // ========================================================================
    // Métodos para sessões de ontologia (CONVERSA_ONTOLOGIA)
    // ========================================================================

    /**
     * Cria uma nova sessão de conversa guiada por ontologia.
     * <p>
     * Inicializa os contadores de ontologia e cria uma ontologia vazia com IRI,
     * prefixo e namespace baseados no sessionId.
     *
     * @param sessionId identificador externo da sessão
     * @param usuarioId ID do usuário proprietário
     * @param dominio domínio temático da conversação (ex: "biologia", "biblioteca")
     * @return DTO da sessão criada com ontologia inicializada
     * @throws ServiceException se o sessionId já existir
     */
    @TransactionalWrite
    public LlmSessionDTO createOntologySession(String sessionId, String usuarioId, String dominio) {
        log.debug("Criando sessão de ontologia: sessionId={}, usuarioId={}, dominio={}",
            sessionId, usuarioId, dominio);

        if (llmSessionRepository.existsBySessionId(sessionId)) {
            throw new ServiceException(
                "llm.session.error.sessionId.exists",
                String.format("Sessão já existe com sessionId: %s", sessionId));
        }

        // Cria ontologia inicial vazia
        String iri = "http://example.com/ontologia/" + sessionId;
        String prefixo = "ctx";
        String namespace = iri + "#";
        String ontologiaInicial = String.format(
            "Prefix: %s: <%s>\nOntology: <%s>\n\n",
            prefixo, namespace, iri);

        LlmSession session = LlmSession.builder()
            .sessionId(sessionId)
            .tipoSessao(SessionType.CONVERSA_ONTOLOGIA)
            .usuarioId(usuarioId)
            .status(LlmSessionStatus.ATIVA)
            .dominio(dominio)
            .contextoOntologia(ontologiaInicial)
            .totalAxiomasExtraidos(0)
            .ontologiaConsistente(true)
            .inconsistenciasCorrigidas(0)
            .dataInicio(OffsetDateTime.now())
            .ultimaAtividade(OffsetDateTime.now())
            .build();

        LlmSession saved = llmSessionRepository.save(session);
        log.debug("Sessão de ontologia criada com sucesso: id={}, sessionId={}",
            saved.getId(), saved.getSessionId());

        return toDTO(saved);
    }

    /**
     * Busca uma sessão de ontologia pelo sessionId.
     *
     * @param sessionId identificador da sessão
     * @return Optional contendo o DTO da sessão, ou vazio se não encontrada
     *         ou se não for do tipo CONVERSA_ONTOLOGIA
     */
    @TransactionalReadOnly
    public Optional<LlmSessionDTO> findOntologySession(String sessionId) {
        log.debug("Buscando sessão de ontologia por sessionId: {}", sessionId);
        return llmSessionRepository.findBySessionId(sessionId)
            .filter(s -> s.getTipoSessao() == SessionType.CONVERSA_ONTOLOGIA)
            .map(this::toDTO);
    }

    /**
     * Atualiza a ontologia de uma sessão a partir de axioma em sintaxe Manchester OWL.
     * <p>
     * Faz o parsing do axioma, adiciona à ontologia existente, valida consistência
     * via Openllet Reasoner e atualiza contadores de axiomas e inconsistências.
     *
     * @param sessionId identificador da sessão
     * @param manchesterAxiom axioma em sintaxe Manchester OWL
     * @return DTO da sessão atualizada
     * @throws ServiceException se a sessão não for encontrada, não for do tipo
     *                          CONVERSA_ONTOLOGIA, ou o axioma for inválido
     */
    @TransactionalWrite
    public LlmSessionDTO updateOntology(String sessionId, String manchesterAxiom) {
        log.debug("Atualizando ontologia: sessionId={}, axioma={}", sessionId, manchesterAxiom);

        LlmSession session = llmSessionRepository.findBySessionId(sessionId)
            .orElseThrow(() -> new ServiceException(
                "llm.session.error.notFound",
                String.format("Sessão não encontrada com sessionId: %s", sessionId)));

        if (session.getTipoSessao() != SessionType.CONVERSA_ONTOLOGIA) {
            throw new ServiceException(
                "llm.session.error.tipoSessao.invalid",
                String.format("Sessão %s não é do tipo CONVERSA_ONTOLOGIA", sessionId));
        }

        try {
            // Converte string da ontologia para OntologiaDTO
            OntologiaDTO ontologiaDTO = toOntologiaDTO(session);

            // Instancia DefaultOwlService (padrão do projeto)
            DefaultOwlService owlService = new DefaultOwlService();

            // Adiciona axioma à ontologia
            AxiomaDTO axiomaDTO = owlService.addAxiom(ontologiaDTO, manchesterAxiom);

            // O conteúdo da ontologia já foi atualizado pelo addAxiom
            ontologiaDTO.setUltimaModificacao(java.time.LocalDateTime.now());

            // Verifica consistência
            AnaliseInferenciaDTO analise = owlService.checkInferrences(ontologiaDTO);
            boolean consistente = analise.isConsistente();
            int totalAxiomas = analise.getAxiomasInferidos() != null ? analise.getAxiomasInferidos().size() : 0;

            // Atualiza entidade
            session.setContextoOntologia(ontologiaDTO.getConteudo());
            session.setTotalAxiomasExtraidos(totalAxiomas);
            session.setOntologiaConsistente(consistente);
            session.setUltimaAtividade(OffsetDateTime.now());

            if (!consistente) {
                session.setInconsistenciasCorrigidas(
                    session.getInconsistenciasCorrigidas() + 1);
                log.warn("Ontologia da sessão {} ficou inconsistente após adição do axioma",
                    sessionId);
            }

            LlmSession saved = llmSessionRepository.save(session);
            log.debug("Ontologia atualizada com sucesso: sessionId={}, totalAxiomas={}, consistente={}",
                sessionId, totalAxiomas, consistente);

            return toDTO(saved);

        } catch (Exception e) {
            log.error("Erro ao processar axioma Manchester para sessão {}: {}", sessionId, e.getMessage());
            throw new ServiceException(
                "llm.session.error.ontology.parse",
                String.format("Erro ao processar axioma: %s", e.getMessage()));
        }
    }

    /**
     * Atualiza a ontologia de uma sessão a partir de um OntologiaDTO.
     * <p>
     * Substitui completamente a ontologia da sessão pelo conteúdo do DTO,
     * valida consistência e atualiza contadores.
     *
     * @param sessionId identificador da sessão
     * @param ontologiaDTO DTO com dados da ontologia
     * @return DTO da sessão atualizada
     * @throws ServiceException se a sessão não for encontrada, não for do tipo
     *                          CONVERSA_ONTOLOGIA, ou a ontologia for inválida
     */
    @TransactionalWrite
    public LlmSessionDTO updateOntologyFromDTO(String sessionId, OntologiaDTO ontologiaDTO) {
        log.debug("Atualizando ontologia a partir de DTO: sessionId={}", sessionId);

        LlmSession session = llmSessionRepository.findBySessionId(sessionId)
            .orElseThrow(() -> new ServiceException(
                "llm.session.error.notFound",
                String.format("Sessão não encontrada com sessionId: %s", sessionId)));

        if (session.getTipoSessao() != SessionType.CONVERSA_ONTOLOGIA) {
            throw new ServiceException(
                "llm.session.error.tipoSessao.invalid",
                String.format("Sessão %s não é do tipo CONVERSA_ONTOLOGIA", sessionId));
        }

        try {
            String conteudo = ontologiaDTO.getConteudo();
            if (conteudo == null || conteudo.isBlank()) {
                throw new IllegalArgumentException("Conteúdo da ontologia não pode ser vazio");
            }

            // Instancia DefaultOwlService
            DefaultOwlService owlService = new DefaultOwlService();

            // Verifica consistência da nova ontologia
            AnaliseInferenciaDTO analise = owlService.checkInferrences(ontologiaDTO);
            boolean consistente = analise.isConsistente();
            int totalAxiomas = analise.getAxiomasInferidos() != null ? analise.getAxiomasInferidos().size() : 0;

            session.setContextoOntologia(conteudo);
            session.setTotalAxiomasExtraidos(totalAxiomas);
            session.setOntologiaConsistente(consistente);
            session.setUltimaAtividade(OffsetDateTime.now());

            if (!consistente) {
                session.setInconsistenciasCorrigidas(
                    session.getInconsistenciasCorrigidas() + 1);
            }

            LlmSession saved = llmSessionRepository.save(session);
            log.debug("Ontologia atualizada via DTO: sessionId={}, totalAxiomas={}, consistente={}",
                sessionId, totalAxiomas, consistente);

            return toDTO(saved);

        } catch (Exception e) {
            log.error("Erro ao processar ontologia DTO para sessão {}: {}", sessionId, e.getMessage());
            throw new ServiceException(
                "llm.session.error.ontology.parse",
                String.format("Erro ao processar ontologia: %s", e.getMessage()));
        }
    }

    /**
     * Converte a string de ontologia da sessão para OntologiaDTO.
     *
     * @param session a sessão LLM
     * @return OntologiaDTO preenchido
     */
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

    /**
     * Converte uma entidade {@link LlmSession} para seu DTO correspondente.
     *
     * @param session entidade a ser convertida
     * @return DTO preenchido com os dados da entidade
     */
    private LlmSessionDTO toDTO(LlmSession session) {
        return LlmSessionDTO.builder()
            .id(session.getId())
            .sessionId(session.getSessionId())
            .tipoSessao(session.getTipoSessao() != null
                ? session.getTipoSessao().name() : null)
            .status(session.getStatus() != null
                ? session.getStatus().name() : null)
            .usuarioId(session.getUsuarioId())
            .agenteId(session.getAgente() != null ? session.getAgente().getId() : null)
            .contextoInicial(session.getContextoInicial())
            .contextoOntologia(session.getContextoOntologia())
            .dominio(session.getDominio())
            .historico(session.getHistorico())
            .dataInicio(session.getDataInicio())
            .dataFim(session.getDataFim())
            .ultimaAtividade(session.getUltimaAtividade())
            .totalAxiomasExtraidos(session.getTotalAxiomasExtraidos())
            .ontologiaConsistente(session.getOntologiaConsistente())
            .inconsistenciasCorrigidas(session.getInconsistenciasCorrigidas())
            .build();
    }

    /**
     * Converte uma string para o enum {@link SessionType}.
     *
     * @param tipoSessao string representando o tipo de sessão
     * @return enum SessionType correspondente
     * @throws ServiceException se o tipo for inválido ou nulo
     */
    private SessionType parseSessionType(String tipoSessao) {
        if (tipoSessao == null || tipoSessao.isBlank()) {
            throw new ServiceException(
                "llm.session.error.tipoSessao.required",
                "Tipo de sessão é obrigatório");
        }
        try {
            return SessionType.valueOf(tipoSessao.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            String validValues = Arrays.stream(SessionType.values())
                .map(Enum::name)
                .collect(Collectors.joining(", "));
            throw new ServiceException(
                "llm.session.error.tipoSessao.invalid",
                String.format("Tipo de sessão inválido: '%s'. Valores válidos: %s",
                    tipoSessao, validValues));
        }
    }

    /**
     * Converte uma string para o enum {@link LlmSessionStatus}.
     *
     * @param status string representando o status da sessão
     * @return enum LlmSessionStatus correspondente
     * @throws ServiceException se o status for inválido ou nulo
     */
    private LlmSessionStatus parseSessionStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new ServiceException(
                "llm.session.error.status.required",
                "Status é obrigatório");
        }
        try {
            return LlmSessionStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            String validValues = Arrays.stream(LlmSessionStatus.values())
                .map(Enum::name)
                .collect(Collectors.joining(", "));
            throw new ServiceException(
                "llm.session.error.status.invalid",
                String.format("Status inválido: '%s'. Valores válidos: %s",
                    status, validValues));
        }
    }
}
