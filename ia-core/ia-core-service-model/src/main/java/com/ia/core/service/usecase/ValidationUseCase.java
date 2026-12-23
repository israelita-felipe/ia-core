package com.ia.core.service.usecase;

import java.io.Serializable;
import java.util.Collection;

/**
 * Contrato opcional de validação de um DTO sem persistência.
 * <p>
 * Implementado por casos de uso que expõem a validação de um objeto antes de
 * salvá-lo. A camada de view o consulta quando disponível para preencher o
 * formulário com os erros apurados.
 *
 * @param <D> tipo do DTO validado
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface ValidationUseCase<D extends Serializable> {

  /**
   * Valida um objeto.
   *
   * @param dto objeto a ser validado
   * @return coleção de erros apurados (vazia quando o objeto é válido)
   */
  Collection<String> validate(D dto);
}
