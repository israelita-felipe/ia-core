package com.ia.core.communication.service.estrategia;

import com.ia.core.communication.service.mensagem.MensagemProvider;
import com.ia.core.communication.service.mensagem.ResultadoEnvio;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;

/**
 * Estratégia abstrata para envio de mensagens. Implementa o padrão Template
 * Method.
 *
 * @author Israel Araújo
 */
public abstract class EstrategiaEnvio {

  protected final MensagemProvider provider;

  protected EstrategiaEnvio(MensagemProvider provider) {
    this.provider = provider;
  }

  /**
   * Executa a estratégia de envio.
   *
   * @param dto mensagem a enviar
   * @return mensagem com o resultado aplicado
   */
  public final MensagemDTO executar(MensagemDTO dto) {
    validar(dto);
    ResultadoEnvio resultado = enviar(dto);
    return processarResultado(dto, resultado);
  }

  protected abstract void validar(MensagemDTO dto);

  protected abstract ResultadoEnvio enviar(MensagemDTO dto);

  /**
   * Processa o resultado do envio na mensagem.
   *
   * @param dto       mensagem original
   * @param resultado resultado do envio
   * @return mensagem processada
   */
  protected abstract MensagemDTO processarResultado(MensagemDTO dto,
                                                    ResultadoEnvio resultado);

  /**
   * Valida que o objeto não é nulo.
   *
   * @param obj      objeto a validar
   * @param mensagem mensagem de erro
   */
  protected void validarNaoNulo(Object obj, String mensagem) {
    if (obj == null) {
      throw new com.ia.core.model.exception.ValidationException(mensagem);
    }
  }

  /**
   * Valida que a string não é vazia.
   *
   * @param str      string a validar
   * @param mensagem mensagem de erro
   */
  protected void validarNaoVazio(String str, String mensagem) {
    if (str == null || str.isBlank()) {
      throw new com.ia.core.model.exception.ValidationException(mensagem);
    }
  }
}
