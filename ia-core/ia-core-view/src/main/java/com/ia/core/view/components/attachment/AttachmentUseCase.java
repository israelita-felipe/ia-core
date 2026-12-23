package com.ia.core.view.components.attachment;

import com.ia.core.service.attachment.dto.AttachmentDTO;
import com.ia.core.service.usecase.CrudUseCase;

/**
 * Caso de uso de anexos da view.
 * <p>
 * Expõe as operações CRUD do anexo e o download do seu conteúdo.
 *
 * @param <T> Tipo do anexo
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface AttachmentUseCase<T extends AttachmentDTO<?>>
  extends CrudUseCase<T> {

  /**
   * Realiza o download de um arquivo.
   *
   * @param id identificador do arquivo
   * @return conteúdo do arquivo
   */
  byte[] download(Long id);
}
