package com.ia.core.llm.service.model.dialogo;

import com.ia.core.service.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Resposta do fluxo de diálogo LLM.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see DialogoRequestDTO
 * @see FlowMode
 */
@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class DialogoResponseDTO implements DTO<Serializable> {

  private static final long serialVersionUID = 1L;

  /**
   * Identificador da sessão do diálogo.
   */
  private String sessionId;

  /**
   * Resposta do agente.
   */
  private String resposta;

  /**
   * Agente responsável (quando informado).
   */
  private Long agenteId;

  /**
   * Modo do fluxo executado.
   */
  private FlowMode flowMode;

  /**
   * Tokens consumidos (quando informado pelo provider).
   */
  private Integer tokensUsados;

  /**
   * Tempo de execução em milissegundos (quando informado).
   */
  private Long tempoExecucao;

  /**
   * Instante da resposta.
   */
  private LocalDateTime dataHora;

  /**
   * @return cópia deste DTO
   */
  @Override
  public DialogoResponseDTO cloneObject() {
    return toBuilder().build();
  }
}
