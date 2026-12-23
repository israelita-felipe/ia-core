package com.ia.core.llm.service.dialogo;

import com.ia.core.llm.model.ontologia.OntologyFormat;
import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.agente.RequisicaoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.ontologia.EstatisticasOntologiaDTO;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.llm.service.session.LlmSessionService;
import com.ia.core.llm.service.session.OntologiaSessaoService;
import com.ia.core.service.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Fluxo de construção de ontologia de domínio por diálogo (F3).
 * <p>
 * Estende o fluxo de entendimento: a ontologia de entendimento direciona a
 * conversa (perguntas e contexto) e a ontologia de domínio é o produto final,
 * persistida exclusivamente no banco (coluna {@code contexto_ontologia} da
 * sessão). Nenhum arquivo OWL/TTL é gravado em filesystem.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see EntendimentoOntologiaService
 * @see LlmSessionService
 */
@Service
@RequiredArgsConstructor
public class ConstrucaoOntologiaService {

  /**
   * Status de job em andamento.
   */
  public static final String STATUS_EM_ANDAMENTO = "EM_ANDAMENTO";

  /**
   * Status de job concluído.
   */
  public static final String STATUS_CONCLUIDO = "CONCLUIDO";

  /**
   * Status de job cancelado.
   */
  public static final String STATUS_CANCELADO = "CANCELADO";

  private static final String USUARIO_SISTEMA = "sistema";

  private static final String DOMINIO_PADRAO = "dominio";

  private static final Pattern AXIOMA = Pattern.compile(
      "^(Class|ObjectProperty|DataProperty|Individual|AnnotationProperty|Datatype):\\s*.+$",
      Pattern.MULTILINE);

  private static final String SYSTEM_PROMPT = """
      Você é um agente construtor de ontologias OWL em sintaxe Manchester.
      Guie a conversa com perguntas curtas para entender o domínio do usuário e,
      a cada resposta, proponha axiomas Manchester válidos (Class:, ObjectProperty:,
      DataProperty:, Individual:, ...). Responda em português, de forma concisa.
      A ontologia de entendimento é contexto interno: não a exiba ao usuário.""";

  private final LlmChatService llmChatService;
  private final EntendimentoOntologiaService entendimentoOntologiaService;
  private final LlmSessionService llmSessionService;
  private final OntologiaSessaoService ontologiaSessaoService;

  private final Map<String, JobConstrucao> jobs = new ConcurrentHashMap<>();

  /**
   * Inicia um job de construção de ontologia.
   *
   * @param requisicao parâmetros da construção
   * @return estado inicial do job
   */
  public ResultadoConstrucaoOntologiaDTO iniciar(RequisicaoConstrucaoOntologiaDTO requisicao) {
    Objects.requireNonNull(requisicao, "requisicao não pode ser null");
    String jobId = UUID.randomUUID().toString();
    String dominio = requisicao.getDomain() != null ? requisicao.getDomain() : DOMINIO_PADRAO;
    ontologiaSessaoService.createOntologySession(jobId, USUARIO_SISTEMA, dominio);
    jobs.put(jobId, new JobConstrucao());
    return resultado(jobId, STATUS_EM_ANDAMENTO, null, null);
  }

  /**
   * Executa um turno da conversa de construção.
   *
   * @param jobId    identificador do job (sessão)
   * @param mensagem mensagem do usuário
   * @return progresso após o turno, com a mensagem do agente
   * @throws ServiceException se o job estiver cancelado ou houver erro de LLM
   */
  public ResultadoConstrucaoOntologiaDTO conversar(String jobId, String mensagem)
      throws ServiceException {
    Objects.requireNonNull(mensagem, "mensagem não pode ser null");
    JobConstrucao job = garantirJob(jobId);
    if (STATUS_CANCELADO.equals(job.status)) {
      throw new ServiceException("CONSTRUCAO_CANCELADA",
          "Job de construção cancelado: " + jobId);
    }
    String entendimento = entendimentoOntologiaService.getContextoAtual(jobId);
    String systemPrompt = SYSTEM_PROMPT + "\nContexto de entendimento:\n"
        + (entendimento != null && !entendimento.isBlank() ? entendimento : "(vazio)");
    LlmChatResponseDTO resposta = llmChatService.askWithSystemPrompt(
        mensagem, systemPrompt, jobId);
    int axiomas = aplicarAxiomas(jobId, resposta.getResposta());
    entendimentoOntologiaService.atualizar(jobId, mensagem, resposta.getResposta());
    job.turnos++;
    job.axiomas += axiomas;
    return resultado(jobId, STATUS_EM_ANDAMENTO, resposta.getResposta(), null);
  }

  /**
   * Consulta o progresso do job.
   *
   * @param jobId identificador do job
   * @return progresso atual
   */
  public ResultadoConstrucaoOntologiaDTO obterProgresso(String jobId) {
    JobConstrucao job = garantirJob(jobId);
    return resultado(jobId, job.status, null, null);
  }

  /**
   * Obtém o resultado consolidado do job.
   *
   * @param jobId identificador do job
   * @return resultado com a ontologia produto
   */
  public ResultadoConstrucaoOntologiaDTO obterResultado(String jobId) {
    garantirJob(jobId);
    return resultado(jobId, STATUS_CONCLUIDO, null, null);
  }

  /**
   * Cancela o job.
   *
   * @param jobId identificador do job
   * @return estado cancelado
   */
  public ResultadoConstrucaoOntologiaDTO cancelar(String jobId) {
    JobConstrucao job = garantirJob(jobId);
    job.status = STATUS_CANCELADO;
    return resultado(jobId, STATUS_CANCELADO, null, null);
  }

  private JobConstrucao garantirJob(String jobId) {
    Objects.requireNonNull(jobId, "jobId não pode ser null");
    return jobs.computeIfAbsent(jobId, id -> {
      ontologiaSessaoService.createOntologySession(id, USUARIO_SISTEMA, DOMINIO_PADRAO);
      return new JobConstrucao();
    });
  }

  private int aplicarAxiomas(String jobId, String texto) {
    if (texto == null) {
      return 0;
    }
    int total = 0;
    for (String bloco : blocos(texto)) {
      if (AXIOMA.matcher(bloco).find()) {
        ontologiaSessaoService.updateOntology(jobId, bloco);
        total++;
      }
    }
    return total;
  }

  private static List<String> blocos(String texto) {
    List<String> blocos = new ArrayList<>();
    StringBuilder atual = new StringBuilder();
    for (String linha : texto.split("\\R")) {
      if (linha.isBlank()) {
        if (!atual.isEmpty()) {
          blocos.add(atual.toString().trim());
          atual.setLength(0);
        }
      } else {
        atual.append(linha).append('\n');
      }
    }
    if (!atual.isEmpty()) {
      blocos.add(atual.toString().trim());
    }
    return blocos;
  }

  private ResultadoConstrucaoOntologiaDTO resultado(String jobId, String status,
                                                    String mensagem, String erro) {
    LlmSessionDTO session = llmSessionService.findBySessionId(jobId).orElse(null);
    OntologiaDTO ontology = OntologiaDTO.builder()
        .conteudo(session != null ? session.getContextoOntologia() : null)
        .formato(OntologyFormat.MANCHESTER)
        .consistente(Boolean.TRUE.equals(
            session != null ? session.getOntologiaConsistente() : null))
        .dataCriacao(LocalDateTime.now())
        .ultimaModificacao(LocalDateTime.now())
        .build();
    JobConstrucao job = jobs.get(jobId);
    EstatisticasOntologiaDTO estatisticas = EstatisticasOntologiaDTO.builder()
        .axiomCount(job != null ? job.axiomas : 0)
        .iterationsUsed(job != null ? job.turnos : 0)
        .build();
    return ResultadoConstrucaoOntologiaDTO.builder()
        .jobId(jobId)
        .status(status)
        .ontology(ontology)
        .statistics(estatisticas)
        .mensagem(mensagem)
        .errorMessage(erro)
        .build();
  }

  /**
   * Estado em memória de um job de construção.
   */
  private static final class JobConstrucao {

    private String status = STATUS_EM_ANDAMENTO;
    private int turnos;
    private int axiomas;


  }
}
