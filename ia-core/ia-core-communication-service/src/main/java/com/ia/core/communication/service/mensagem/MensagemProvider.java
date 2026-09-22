package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;

/**
 * Interface para provedores de mensagem.
 * <p>
 * Define o contrato para implementações de envio de mensagens através
 * de diferentes canais de comunicação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface MensagemProvider {

  /**
   * Envia uma mensagem.
   *
   * @param mensagem mensagem a ser enviada
   * @return resultado do envio
   */
  ResultadoEnvio enviar(MensagemDTO mensagem);

  /**
   * Envia uma mensagem com credenciais dinâmicas.
   * <p>
   * A implementação default injeta o JSON de credenciais no DTO e delega
   * para {@link #enviar(MensagemDTO)}. Providers podem sobrescrever este
   * método para comportamento específico.
   * </p>
   *
   * @param mensagem mensagem a ser enviada
   * @param credenciais JSON de credenciais específicas do canal
   * @return resultado do envio
   */
  default ResultadoEnvio enviar(MensagemDTO mensagem, String credenciais) {
    if (mensagem != null && credenciais != null && !credenciais.isBlank()) {
      mensagem.setCredenciais(credenciais);
    }
    return enviar(mensagem);
  }

  /**
   * Valida webhook.
   *
   * @param payload payload do webhook
   * @param signature assinatura do webhook
   * @return true se válido
   */
  boolean validarWebhook(String payload, String signature);
}
