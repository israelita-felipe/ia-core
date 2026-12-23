package com.ia.core.llm.service.model.dialogo;

import com.ia.core.service.usecase.CrudUseCase;

/**
 * Caso de uso do fluxo de diálogo LLM na camada de view.
 * <p>
 * Driving port que expõe o diálogo e as operações CRUD do registro de
 * respostas ao adapter Feign da view.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see DialogoRequestDTO
 * @see DialogoResponseDTO
 */
public interface DialogoUseCase extends CrudUseCase<DialogoResponseDTO> {

  /**
   * Executa um turno de diálogo.
   *
   * @param request requisição do diálogo
   * @return resposta do diálogo
   */
  DialogoResponseDTO dialogar(DialogoRequestDTO request);
}
