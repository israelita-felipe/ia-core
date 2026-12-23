package com.ia.core.llm.service.session;

import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.llm.service.session.port.LlmSessionRepositoryPort;
import com.ia.core.llm.model.session.LlmSessionStatus;
import com.ia.core.llm.model.session.SessionType;
import com.ia.core.llm.service.agente.AgenteRepository;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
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

    private final LlmSessionRepositoryPort llmSessionRepository;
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

        garantirSessionIdInexistente(sessionId);

        LlmSession session = novaSessao(sessionId, parseSessionType(tipoSessao), usuarioId);
        if (agenteId != null) {
            session.setAgente(requireAgente(agenteId));
        }

        LlmSession saved = llmSessionRepository.save(session);
        log.debug("Sessão criada com sucesso: id={}, sessionId={}", saved.getId(),
            saved.getSessionId());

        return LlmSessionMapper.toDTO(saved);
    }

    private void garantirSessionIdInexistente(String sessionId) {
        if (llmSessionRepository.existsBySessionId(sessionId)) {
            throw new ServiceException(
                "llm.session.error.sessionId.exists",
                String.format("Sessão já existe com sessionId: %s", sessionId));
        }
    }

    private LlmSession novaSessao(String sessionId, SessionType tipo, String usuarioId) {
        return LlmSession.builder()
            .sessionId(sessionId)
            .tipoSessao(tipo)
            .usuarioId(usuarioId)
            .status(LlmSessionStatus.ATIVA)
            .dataInicio(OffsetDateTime.now())
            .ultimaAtividade(OffsetDateTime.now())
            .build();
    }

    private com.ia.core.llm.model.agente.Agente requireAgente(Long agenteId) {
        return agenteRepository.findById(agenteId)
            .orElseThrow(() -> new ServiceException(
                "llm.session.error.agente.notFound",
                String.format("Agente não encontrado com ID: %d", agenteId)));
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
            .map(LlmSessionMapper::toDTO);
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
            .map(LlmSessionMapper::toDTO)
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
            .map(LlmSessionMapper::toDTO)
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
            .map(LlmSessionMapper::toDTO)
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
                return LlmSessionMapper.toDTO(saved);
            });
    }

    // ========================================================================
    // Métodos para sessões de ontologia (CONVERSA_ONTOLOGIA)
    // ========================================================================







    /**
     * Lê a ontologia de entendimento da sessão.
     *
     * @param sessionId identificador da sessão
     * @return conteúdo da ontologia de entendimento, ou {@code null} se a sessão não existir
     */
    public String getContextoEntendimento(String sessionId) {
        return llmSessionRepository.findBySessionId(sessionId)
            .map(LlmSession::getContextoEntendimento)
            .orElse(null);
    }

    /**
     * Atualiza a ontologia de entendimento da sessão.
     * <p>
     * A ontologia de entendimento é contexto interno: não é devolvida como
     * produto do diálogo.
     *
     * @param sessionId  identificador da sessão
     * @param contexto   conteúdo atualizado da ontologia de entendimento
     * @return sessão atualizada
     * @throws ServiceException se a sessão não existir
     */
    public LlmSessionDTO updateContextoEntendimento(String sessionId, String contexto) {
        LlmSession session = llmSessionRepository.findBySessionId(sessionId)
            .orElseThrow(() -> new ServiceException(
                "llm.session.error.notFound",
                String.format("Sessão não encontrada com sessionId: %s", sessionId)));
        session.setContextoEntendimento(contexto);
        session.setUltimaAtividade(java.time.OffsetDateTime.now());
        return LlmSessionMapper.toDTO(llmSessionRepository.save(session));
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
