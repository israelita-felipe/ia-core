package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import com.ia.core.communication.service.mensagem.port.MensagemRepositoryPort;

/**
 * Listener para eventos de mensagens.
 * <p>
 * Implementa o padrão Observer para processar eventos de webhook e atualizar
 * o status das mensagens baseado em notificações externas.
 * <p>
 * Eventos suportados:
 * <ul>
 *   <li>Mensagem enviada</li>
 *   <li>Mensagem entregue</li>
 *   <li>Mensagem lida</li>
 *   <li>Falha no envio</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class WebhookEventListener {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WebhookEventListener.class);


  private final MensagemRepositoryPort mensagemRepository;

  public WebhookEventListener(MensagemRepositoryPort mensagemRepository) {
    this.mensagemRepository = mensagemRepository;
  }

  /**
   * Executa on mensagem enviada.
   *
   * @param messageId parâmetro messageId
   * @param timestamp parâmetro timestamp
   */
  public void onMensagemEnviada(String messageId, LocalDateTime timestamp) {
    log.info("Mensagem enviada: {} em {}", messageId, timestamp);
    atualizarStatus(messageId, StatusMensagem.ENVIADA, timestamp);
  }

  /**
   * Trata o evento de mensagem entregue.
   *
   * @param messageId identificador da mensagem
   * @param timestamp instante do evento
   */
  public void onMensagemEntregue(String messageId, LocalDateTime timestamp) {
    log.info("Mensagem entregue: {} em {}", messageId, timestamp);
    atualizarStatus(messageId, StatusMensagem.ENTREGUE, timestamp);
  }

  /**
   * Trata o evento de mensagem lida.
   *
   * @param messageId identificador da mensagem
   * @param timestamp instante do evento
   */
  public void onMensagemLida(String messageId, LocalDateTime timestamp) {
    log.info("Mensagem lida: {} em {}", messageId, timestamp);
    atualizarStatus(messageId, StatusMensagem.LIDA, timestamp);
  }

  /**
   * Trata o evento de falha de mensagem.
   *
   * @param messageId identificador da mensagem
   * @param erro      descrição do erro
   * @param timestamp instante do evento
   */
  public void onMensagemFalha(String messageId, String erro, LocalDateTime timestamp) {
    log.error("Mensagem falhou: {} - {} em {}", messageId, erro, timestamp);
    mensagemRepository.findByIdExterno(messageId).ifPresent(mensagem -> {
      mensagem.setStatusMensagem(StatusMensagem.FALHA);
      mensagem.setMotivoFalha(erro);
      mensagemRepository.save(mensagem);
    });
  }

  private void atualizarStatus(String messageId, StatusMensagem status, LocalDateTime timestamp) {
    mensagemRepository.findByIdExterno(messageId).ifPresent(mensagem -> {
      mensagem.setStatusMensagem(status);
      switch (status) {
        case ENVIADA:
          mensagem.setDataEnvio(timestamp);
          break;
        case ENTREGUE:
          mensagem.setDataEntrega(timestamp);
          break;
        case LIDA:
          mensagem.setDataLeitura(timestamp);
          break;
        default:
          break;
      }
      mensagemRepository.save(mensagem);
      log.info("Status atualizado para {}: {}", status, messageId);
    });
  }
}
