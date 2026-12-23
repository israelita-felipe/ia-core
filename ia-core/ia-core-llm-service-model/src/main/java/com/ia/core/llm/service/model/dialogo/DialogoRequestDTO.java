package com.ia.core.llm.service.model.dialogo;

import com.ia.core.service.dto.DTO;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Requisição do fluxo de diálogo LLM.
 * <p>
 * Carrega o texto do usuário, a sessão e os parâmetros opcionais de
 * template/system prompt, além do modo do fluxo ({@link FlowMode}).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see FlowMode
 */
@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class DialogoRequestDTO implements DTO<Serializable> {

  private static final long serialVersionUID = 1L;

  /**
   * Texto enviado pelo usuário.
   */
  @NotBlank(message = "texto é obrigatório")
  private String texto;

  /**
   * Identificador da sessão de diálogo.
   */
  @NotBlank(message = "sessionId é obrigatório")
  private String sessionId;

  /**
   * Agente responsável (opcional).
   */
  private Long agenteId;

  /**
   * System prompt que sobrescreve o padrão (opcional).
   */
  private String systemPrompt;

  /**
   * Modo do fluxo de diálogo.
   */
  @Default
  private FlowMode flowMode = FlowMode.DIALOGO;

  /**
   * @return cópia deste DTO
   */
  @Override
  public DialogoRequestDTO cloneObject() {
    return toBuilder().build();
  }
}
