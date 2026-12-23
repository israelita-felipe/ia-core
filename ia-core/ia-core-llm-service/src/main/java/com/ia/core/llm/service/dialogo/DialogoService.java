package com.ia.core.llm.service.dialogo;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.dialogo.DialogoRequestDTO;
import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.llm.service.model.dialogo.FlowMode;
import com.ia.core.service.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Serviço do fluxo de diálogo LLM.
 * <p>
 * Camada de fluxo sobre {@link LlmChatService}: resolve o {@link FlowMode} e
 * delega a conversa ao caminho ACP.
 * <ul>
 *   <li><b>F1 (DIALOGO)</b>: conversa simples.</li>
 *   <li><b>F2 (ENTENDIMENTO)</b>: mantém a ontologia de entendimento da sessão
 *       como contexto do prompt, sem devolvê-la como produto.</li>
 *   <li><b>F3 (CONSTRUCAO)</b>: disponível na fase de construção de ontologia.</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see EntendimentoOntologiaService
 */
@Service
@RequiredArgsConstructor
public class DialogoService {

  private final LlmChatService llmChatService;
  private final EntendimentoOntologiaService entendimentoOntologiaService;
  private final ConstrucaoOntologiaService construcaoOntologiaService;

  /**
   * Executa um turno de diálogo conforme o modo do fluxo.
   *
   * @param request requisição do diálogo
   * @return resposta do diálogo
   * @throws ServiceException se o modo ainda não estiver disponível ou houver
   *                          erro no processamento do LLM
   */
  public DialogoResponseDTO dialogar(DialogoRequestDTO request) throws ServiceException {
    Objects.requireNonNull(request, "Requisição de diálogo não pode ser null");
    FlowMode mode = request.getFlowMode() != null ? request.getFlowMode() : FlowMode.DIALOGO;
    return switch (mode) {
      case DIALOGO -> executarDialogo(request);
      case ENTENDIMENTO -> executarEntendimento(request);
      case CONSTRUCAO -> executarConstrucao(request);
    };
  }

  /**
   * Executa o diálogo simples delegando ao serviço de chat (ACP).
   *
   * @param request requisição do diálogo
   * @return resposta do diálogo
   */
  private DialogoResponseDTO executarDialogo(DialogoRequestDTO request) {
    LlmChatResponseDTO resposta;
    if (request.getSystemPrompt() != null && !request.getSystemPrompt().isBlank()) {
      resposta = llmChatService.askWithSystemPrompt(request.getTexto(),
          request.getSystemPrompt(), request.getSessionId());
    } else {
      resposta = llmChatService.ask(request.getTexto(), request.getSessionId(),
          request.getAgenteId());
    }
    return toResponse(resposta, FlowMode.DIALOGO);
  }

  /**
   * Executa o diálogo usando a ontologia de entendimento como contexto.
   * <p>
   * A ontologia de entendimento é atualizada com o turno e nunca é devolvida
   * na resposta.
   *
   * @param request requisição do diálogo
   * @return resposta conversacional
   */
  private DialogoResponseDTO executarEntendimento(DialogoRequestDTO request) {
    String contexto = entendimentoOntologiaService.getContextoAtual(request.getSessionId());
    LlmChatResponseDTO resposta = llmChatService.askWithSystemPrompt(request.getTexto(),
        montarSystemPrompt(request.getSystemPrompt(), contexto), request.getSessionId());
    DialogoResponseDTO dto = toResponse(resposta, FlowMode.ENTENDIMENTO);
    entendimentoOntologiaService.atualizar(request.getSessionId(), request.getTexto(),
        dto.getResposta());
    return dto;
  }

  /**
   * Executa o turno de construção de ontologia (F3).
   * <p>
   * O entendimento direciona a conversa e a ontologia de domínio é o produto,
   * persistido no banco. A ontologia de entendimento não é devolvida.
   *
   * @param request requisição do diálogo
   * @return resposta conversacional do turno
   */
  private DialogoResponseDTO executarConstrucao(DialogoRequestDTO request) {
    ResultadoConstrucaoOntologiaDTO resultado = construcaoOntologiaService.conversar(
        request.getSessionId(), request.getTexto());
    return DialogoResponseDTO.builder()
        .sessionId(request.getSessionId())
        .resposta(resultado.getMensagem())
        .flowMode(FlowMode.CONSTRUCAO)
        .dataHora(LocalDateTime.now())
        .build();
  }

  /**
   * Monta o system prompt incluindo a ontologia de entendimento como contexto interno.
   *
   * @param base     system prompt informado pelo usuário (opcional)
   * @param contexto ontologia de entendimento atual (opcional)
   * @return system prompt efetivo
   */
  private String montarSystemPrompt(String base, String contexto) {
    StringBuilder prompt = new StringBuilder();
    if (base != null && !base.isBlank()) {
      prompt.append(base).append('\n');
    }
    prompt.append("Contexto da conversa (ontologia de entendimento, uso interno):\n");
    prompt.append(contexto != null && !contexto.isBlank()
        ? contexto
        : "(sem conceitos registrados ainda)");
    return prompt.toString();
  }

  private DialogoResponseDTO toResponse(LlmChatResponseDTO resposta, FlowMode mode) {
    return DialogoResponseDTO.builder()
        .sessionId(resposta.getSessionId())
        .resposta(resposta.getResposta())
        .agenteId(resposta.getAgenteId())
        .tokensUsados(resposta.getTokensUsados())
        .tempoExecucao(resposta.getTempoExecucao())
        .flowMode(mode)
        .dataHora(LocalDateTime.now())
        .build();
  }
}
