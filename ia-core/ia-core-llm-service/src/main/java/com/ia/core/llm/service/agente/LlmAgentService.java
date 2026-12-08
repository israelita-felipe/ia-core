package com.ia.core.llm.service.agente;

import com.ia.core.llm.model.agente.Agente;
import com.ia.core.llm.model.ferramenta.Ferramenta;
import com.ia.core.llm.model.skill.Skill;
import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.ferramenta.FerramentaRepository;
import com.ia.core.llm.service.model.agente.LlmAgentDTO;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.skill.SkillDTO;
import com.ia.core.llm.service.model.tool.LlmToolDTO;
import com.ia.core.llm.service.session.LlmSessionService;
import com.ia.core.llm.service.skill.SkillRepository;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.annotations.TransactionalWrite;
import com.ia.core.service.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Serviço unificado de agentes LLM.
 * <p>
 * Consolida em um único serviço as responsabilidades antes dispersas em
 * {@code AgenteService}, {@code AgentOrchestratorService} e
 * {@code ConversationalAgentService}. Fornece operações de CRUD de agentes,
 * execução de agentes com ferramentas autorizadas e confirmação de operações
 * críticas.
 * <p>
 * Regras de negócio implementadas:
 * <ul>
 *   <li><b>RN003</b> — Agente ativo para execução: somente agentes com
 *       {@code ativo == true} podem ser executados.</li>
 *   <li><b>RN004</b> — Ferramentas autorizadas: o agente só pode utilizar as
 *       ferramentas explicitamente associadas a ele.</li>
 *   <li><b>RN005</b> — Confirmação para operações críticas: respostas que
 *       contenham o marcador {@code [[CONFIRM]]} geram uma execução pendente
 *       que aguarda confirmação explícita do usuário.</li>
 * </ul>
 * <p>
 * A execução de chat é delegada ao {@link LlmChatService}, que por sua vez
 * aplica a RN001 (criação automática de sessão) e a RN002 (formato de resposta).
 * A resolução de sessões é delegada ao {@link LlmSessionService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see Agente
 * @see LlmAgentDTO
 * @see LlmChatService
 * @see LlmSessionService
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class LlmAgentService {

    /**
     * Marcador que indica que a resposta do agente propõe uma operação crítica
     * e, portanto, requer confirmação explícita do usuário (RN005).
     */
    static final String CONFIRM_MARKER = "[[CONFIRM]]";

    private final LlmChatService llmChatService;
    private final LlmSessionService llmSessionService;
    private final AgenteRepository agenteRepository;
    private final FerramentaRepository ferramentaRepository;
    private final SkillRepository skillRepository;

    /**
     * Execuções pendentes de confirmação, indexadas pelo identificador da sessão.
     * <p>
     * Cada entrada guarda a ação e os argumentos exatos (mensagem e agente) que
     * aguardam confirmação explícita do usuário, conforme RN005.
     */
    private final Map<String, PendingExecution> pendingExecutions = new ConcurrentHashMap<>();

    /**
     * Cria um novo agente LLM.
     * <p>
     * O identificador único do agente é derivado do nome informado (slug) e as
     * ferramentas e skills são resolvidas a partir de seus respectivos IDs.
     * Caso {@code ativo} seja {@code null}, o agente é criado como ativo.
     *
     * @param nome          nome apresentável do agente (obrigatório)
     * @param instrucoes    instruções do sistema (prompt system) do agente
     * @param modelo        modelo LLM preferido do agente
     * @param ativo         indica se o agente está ativo; {@code null} assume
     *                      {@code true}
     * @param ferramentaIds IDs das ferramentas a associar ao agente (opcional)
     * @param skillIds      IDs das skills a associar ao agente (opcional)
     * @return DTO do agente persistido
     * @throws ServiceException se o nome for inválido ou alguma ferramenta/skill
     *                          informada não for encontrada
     */
    @TransactionalWrite
    public LlmAgentDTO createAgente(String nome, String instrucoes, String modelo,
                                    Boolean ativo, List<Long> ferramentaIds,
                                    List<Long> skillIds) {
        log.debug("Criando agente: nome={}, modelo={}, ativo={}", nome, modelo, ativo);

        if (nome == null || nome.isBlank()) {
            throw new ServiceException(
                "llm.agent.error.nome.required",
                "Nome do agente é obrigatório");
        }

        Set<Ferramenta> ferramentas = resolveFerramentas(ferramentaIds);
        Set<Skill> skills = resolveSkills(skillIds);

        Agente agente = Agente.builder()
            .identificador(slugify(nome))
            .titulo(nome)
            .instrucoes(instrucoes)
            .modelo(modelo)
            .ativo(ativo != null ? ativo : Boolean.TRUE)
            .ferramentas(ferramentas)
            .skills(skills)
            .build();

        Agente salvo = agenteRepository.save(agente);
        log.debug("Agente criado com sucesso: id={}, identificador={}",
            salvo.getId(), salvo.getIdentificador());

        return toDTO(salvo);
    }

    /**
     * Busca um agente pelo identificador único.
     *
     * @param id identificador único do agente
     * @return {@link Optional} contendo o DTO do agente, ou vazio se não existir
     */
    @TransactionalReadOnly
    public Optional<LlmAgentDTO> findById(Long id) {
        log.debug("Buscando agente por id: {}", id);
        if (id == null) {
            return Optional.empty();
        }
        return agenteRepository.findById(id).map(this::toDTO);
    }

    /**
     * Lista todos os agentes ativos.
     *
     * @return lista de DTOs de agentes ativos; vazia se não houver agentes ativos
     */
    @TransactionalReadOnly
    public List<LlmAgentDTO> listAtivos() {
        log.debug("Listando agentes ativos");
        return agenteRepository.findByAtivoTrue().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Executa um agente sobre uma mensagem de usuário.
     * <p>
     * Aplica as regras de negócio:
     * <ol>
     *   <li><b>RN003</b> — verifica se o agente existe e está ativo.</li>
     *   <li><b>RN004</b> — coleta apenas as ferramentas autorizadas do agente.</li>
     *   <li><b>RN005</b> — se a resposta contiver {@code [[CONFIRM]]}, registra
     *       uma execução pendente aguardando confirmação.</li>
     * </ol>
     * A execução em si é delegada ao {@link LlmChatService}.
     *
     * @param agenteId  ID do agente a executar
     * @param mensagem  mensagem do usuário
     * @param sessionId ID da sessão; se {@code null} ou vazio, um novo é gerado
     * @return resposta do agente
     * @throws ServiceException se o agente não existir (RN003) ou estiver inativo
     */
    @TransactionalWrite
    public LlmChatResponseDTO run(Long agenteId, String mensagem, String sessionId) {
        log.debug("Executando agente: agenteId={}, sessionId={}", agenteId, sessionId);

        Agente agente = loadAgenteAtivo(agenteId);
        String resolvedSessionId = resolveSessionId(sessionId);

        return execute(agente, mensagem, resolvedSessionId);
    }

    /**
     * Confirma (ou cancela) uma execução pendente de operação crítica (RN005).
     * <p>
     * A confirmação está vinculada à sessão e à ação/argumentos exatos
     * previamente registrados. Se {@code confirmado} for {@code true}, a execução
     * é retomada; caso contrário, é cancelada sem efeito colateral.
     *
     * @param agenteId   ID do agente (usado como fallback caso a pendência não
     *                   tenha agente registrado)
     * @param sessionId  ID da sessão da execução pendente
     * @param confirmado {@code true} para confirmar, {@code false} para cancelar
     * @return resposta do agente após a confirmação/cancelamento
     */
    @TransactionalWrite
    public LlmChatResponseDTO confirm(Long agenteId, String sessionId, Boolean confirmado) {
        log.debug("Confirmando execução: agenteId={}, sessionId={}, confirmado={}",
            agenteId, sessionId, confirmado);

        PendingExecution pending = pendingExecutions.remove(sessionId);
        if (pending == null) {
            log.warn("Nenhuma execução pendente para a sessão: {}", sessionId);
            return LlmChatResponseDTO.builder()
                .resposta("Sessão expirada ou inexistente.")
                .sessionId(sessionId)
                .agenteId(agenteId)
                .build();
        }

        if (!Boolean.TRUE.equals(confirmado)) {
            log.info("Execução cancelada pelo usuário para a sessão: {}", sessionId);
            return LlmChatResponseDTO.builder()
                .resposta("Ação cancelada pelo utilizador.")
                .sessionId(sessionId)
                .agenteId(pending.agenteId() != null ? pending.agenteId() : agenteId)
                .build();
        }

        Long targetAgenteId = pending.agenteId() != null ? pending.agenteId() : agenteId;
        Agente agente = loadAgenteAtivo(targetAgenteId);
        return execute(agente, pending.mensagem(), sessionId);
    }

    /**
     * Associa ferramentas a um agente, adicionando-as ao conjunto autorizado.
     *
     * @param agenteId      ID do agente
     * @param ferramentaIds IDs das ferramentas a associar
     * @throws ServiceException se o agente ou alguma ferramenta não for encontrado
     */
    @TransactionalWrite
    public void associarFerramentas(Long agenteId, List<Long> ferramentaIds) {
        log.debug("Associando ferramentas ao agente {}: {}", agenteId, ferramentaIds);
        Agente agente = loadAgente(agenteId);
        for (Ferramenta ferramenta : resolveFerramentas(ferramentaIds)) {
            agente.adicionarFerramenta(ferramenta);
        }
        agenteRepository.save(agente);
    }

    /**
     * Desassocia ferramentas de um agente, removendo-as do conjunto autorizado.
     *
     * @param agenteId      ID do agente
     * @param ferramentaIds IDs das ferramentas a desassociar
     * @throws ServiceException se o agente ou alguma ferramenta não for encontrado
     */
    @TransactionalWrite
    public void desassociarFerramentas(Long agenteId, List<Long> ferramentaIds) {
        log.debug("Desassociando ferramentas do agente {}: {}", agenteId, ferramentaIds);
        Agente agente = loadAgente(agenteId);
        for (Ferramenta ferramenta : resolveFerramentas(ferramentaIds)) {
            agente.removerFerramenta(ferramenta);
        }
        agenteRepository.save(agente);
    }

    // -------------------------------------------------------------------------
    // Métodos internos
    // -------------------------------------------------------------------------

    /**
     * Executa o fluxo de chat do agente aplicando RN004 e RN005.
     *
     * @param agente    agente já validado como ativo
     * @param mensagem  mensagem do usuário
     * @param sessionId ID da sessão resolvido
     * @return resposta do agente
     */
    private LlmChatResponseDTO execute(Agente agente, String mensagem, String sessionId) {
        // RN004: apenas ferramentas explicitamente associadas ao agente.
        List<LlmToolDTO> ferramentasAutorizadas = agente.getFerramentas().stream()
            .map(this::toToolDTO)
            .collect(Collectors.toList());

        LlmChatRequestDTO request = LlmChatRequestDTO.builder()
            .texto(mensagem)
            .sessionId(sessionId)
            .agenteId(agente.getId())
            .systemPromptOverride(agente.getInstrucoes())
            .skills(ferramentasAutorizadas)
            .build();

        LlmChatResponseDTO response = llmChatService.ask(request);

        // RN005: resposta crítica gera execução pendente de confirmação.
        if (requiresConfirmation(response)) {
            log.info("Resposta requer confirmação (RN005): sessionId={}", sessionId);
            pendingExecutions.put(sessionId,
                new PendingExecution(agente.getId(), mensagem, response.getResposta()));
        }

        return response;
    }

    /**
     * Carrega um agente garantindo que exista e esteja ativo (RN003).
     *
     * @param agenteId ID do agente
     * @return entidade {@link Agente} ativa
     * @throws ServiceException se o agente não existir ou estiver inativo
     */
    private Agente loadAgenteAtivo(Long agenteId) {
        Agente agente = loadAgente(agenteId);
        if (!Boolean.TRUE.equals(agente.getAtivo())) {
            throw new ServiceException(
                "llm.agent.error.inativo",
                String.format("Agente %d não está ativo para execução", agenteId));
        }
        return agente;
    }

    /**
     * Carrega um agente pelo ID.
     *
     * @param agenteId ID do agente
     * @return entidade {@link Agente}
     * @throws ServiceException se o agente não for encontrado
     */
    private Agente loadAgente(Long agenteId) {
        if (agenteId == null) {
            throw new ServiceException(
                "llm.agent.error.id.required",
                "ID do agente é obrigatório");
        }
        return agenteRepository.findById(agenteId)
            .orElseThrow(() -> new ServiceException(
                "llm.agent.error.notFound",
                String.format("Agente não encontrado com ID: %d", agenteId)));
    }

    /**
     * Resolve o ID da sessão, gerando um novo quando ausente.
     *
     * @param sessionId ID da sessão informado
     * @return ID da sessão garantidamente preenchido
     */
    private String resolveSessionId(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return sessionId;
    }

    /**
     * Verifica se a resposta do agente requer confirmação (RN005).
     *
     * @param response resposta do agente
     * @return {@code true} se a resposta contiver o marcador {@code [[CONFIRM]]}
     */
    private boolean requiresConfirmation(LlmChatResponseDTO response) {
        return response != null
            && response.getResposta() != null
            && response.getResposta().contains(CONFIRM_MARKER);
    }

    /**
     * Resolve um conjunto de ferramentas a partir de seus IDs.
     *
     * @param ferramentaIds IDs das ferramentas
     * @return conjunto de entidades {@link Ferramenta} encontradas
     * @throws ServiceException se alguma ferramenta não for encontrada
     */
    private Set<Ferramenta> resolveFerramentas(List<Long> ferramentaIds) {
        Set<Ferramenta> ferramentas = new HashSet<>();
        if (ferramentaIds == null || ferramentaIds.isEmpty()) {
            return ferramentas;
        }
        for (Long id : ferramentaIds) {
            Ferramenta ferramenta = ferramentaRepository.findById(id)
                .orElseThrow(() -> new ServiceException(
                    "llm.agent.error.ferramenta.notFound",
                    String.format("Ferramenta não encontrada com ID: %d", id)));
            ferramentas.add(ferramenta);
        }
        return ferramentas;
    }

    /**
     * Resolve um conjunto de skills a partir de seus IDs.
     *
     * @param skillIds IDs das skills
     * @return conjunto de entidades {@link Skill} encontradas
     * @throws ServiceException se alguma skill não for encontrada
     */
    private Set<Skill> resolveSkills(List<Long> skillIds) {
        Set<Skill> skills = new HashSet<>();
        if (skillIds == null || skillIds.isEmpty()) {
            return skills;
        }
        for (Long id : skillIds) {
            Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ServiceException(
                    "llm.agent.error.skill.notFound",
                    String.format("Skill não encontrada com ID: %d", id)));
            skills.add(skill);
        }
        return skills;
    }

    /**
     * Converte a entidade {@link Agente} para {@link LlmAgentDTO}.
     *
     * @param agente entidade a converter
     * @return DTO preenchido
     */
    private LlmAgentDTO toDTO(Agente agente) {
        List<LlmToolDTO> ferramentas = agente.getFerramentas() != null
            ? agente.getFerramentas().stream()
                .map(this::toToolDTO)
                .collect(Collectors.toList())
            : List.of();

        List<SkillDTO> skills = agente.getSkills() != null
            ? agente.getSkills().stream()
                .map(this::toSkillDTO)
                .collect(Collectors.toList())
            : List.of();

        return LlmAgentDTO.builder()
            .id(agente.getId())
            .nome(agente.getTitulo())
            .instrucoes(agente.getInstrucoes())
            .modelo(agente.getModelo())
            .ativo(agente.getAtivo())
            .ferramentas(ferramentas)
            .skills(skills)
            .build();
    }

    /**
     * Converte a entidade {@link Ferramenta} para {@link LlmToolDTO}.
     *
     * @param ferramenta entidade a converter
     * @return DTO da ferramenta
     */
    private LlmToolDTO toToolDTO(Ferramenta ferramenta) {
        return LlmToolDTO.builder()
            .id(ferramenta.getIdentificador())
            .nome(ferramenta.getTitulo())
            .descricao(ferramenta.getDescricao())
            .tipo(ferramenta.getTipo() != null ? ferramenta.getTipo().name() : null)
            .build();
    }

    /**
     * Converte a entidade {@link Skill} para {@link SkillDTO}.
     *
     * @param skill entidade a converter
     * @return DTO da skill
     */
    private SkillDTO toSkillDTO(Skill skill) {
        return SkillDTO.builder()
            .id(skill.getId())
            .identificador(skill.getIdentificador())
            .titulo(skill.getTitulo())
            .descricao(skill.getDescricao())
            .tipo(skill.getTipo())
            .ativo(skill.getAtivo())
            .build();
    }

    /**
     * Gera um identificador slug a partir de um nome.
     * <p>
     * Converte o nome para minúsculas, substitui espaços e caracteres não
     * alfanuméricos por hífen e limita o tamanho. Se o resultado for vazio,
     * retorna um identificador baseado em {@code UUID}.
     *
     * @param nome nome de origem
     * @return identificador slug
     */
    private String slugify(String nome) {
        String slug = nome.trim().toLowerCase()
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("(^-|-$)", "");
        if (slug.isBlank()) {
            slug = "agente-" + UUID.randomUUID().toString().substring(0, 8);
        }
        if (slug.length() > 100) {
            slug = slug.substring(0, 100);
        }
        return slug;
    }

    /**
     * Representa uma execução de agente pendente de confirmação (RN005).
     *
     * @param agenteId     ID do agente que originou a execução
     * @param mensagem     mensagem original do usuário
     * @param lastResponse resposta que disparou a exigência de confirmação
     */
    private record PendingExecution(Long agenteId, String mensagem, String lastResponse) {
    }
}