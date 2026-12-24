package com.ia.core.view.components.properties;

import com.vaadin.flow.component.notification.Notification;

/**
 * Criador de {@link Notification}.
 *
 * <p>API simples de feedback transitório: cria a notificação com duração e
 * posição padrão, ou com valores explícitos, e permite abri-la. A notificação
 * do Vaadin é uma live region; a mensagem é o conteúdo anunciado e não se deve
 * depender apenas de cor.
 *
 * <p>As variantes semânticas agnósticas de tema (erro, sucesso, aviso,
 * primária, contraste) pertencem à abstração {@code ViewVariant}/
 * {@code HasViewVariants} da T-022 e não são definidas aqui.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface HasNotificationCreator {

  /**
   * Duração padrão da notificação em milissegundos.
   */
  int DEFAULT_NOTIFICATION_DURATION = 3000;

  /**
   * Posição padrão da notificação.
   */
  Notification.Position DEFAULT_NOTIFICATION_POSITION =
    Notification.Position.BOTTOM_END;

  /**
   * Cria uma notificação com duração e posição padrão.
   *
   * @param message mensagem exibida e anunciada pela live region
   * @return a {@link Notification} criada, ainda fechada
   */
  default Notification createNotification(String message) {
    return createNotification(message, DEFAULT_NOTIFICATION_DURATION,
                              DEFAULT_NOTIFICATION_POSITION);
  }

  /**
   * Cria uma notificação com duração e posição explícitas.
   *
   * @param message  mensagem exibida e anunciada pela live region
   * @param duration duração em milissegundos (0 ou negativo não fecha sozinha)
   * @param position posição da notificação na tela
   * @return a {@link Notification} criada, ainda fechada
   */
  default Notification createNotification(String message, int duration,
                                          Notification.Position position) {
    return new Notification(message, duration, position);
  }

  /**
   * Cria e abre uma notificação com duração e posição padrão.
   *
   * <p>Requer uma UI ativa, como qualquer operação de exibição do Vaadin.
   *
   * @param message mensagem exibida e anunciada pela live region
   * @return a {@link Notification} criada e aberta
   */
  default Notification showNotification(String message) {
    Notification notification = createNotification(message);
    notification.open();
    return notification;
  }

  /**
   * Cria e abre uma notificação com duração e posição explícitas.
   *
   * <p>Requer uma UI ativa, como qualquer operação de exibição do Vaadin.
   *
   * @param message  mensagem exibida e anunciada pela live region
   * @param duration duração em milissegundos (0 ou negativo não fecha sozinha)
   * @param position posição da notificação na tela
   * @return a {@link Notification} criada e aberta
   */
  default Notification showNotification(String message, int duration,
                                        Notification.Position position) {
    Notification notification = createNotification(message, duration, position);
    notification.open();
    return notification;
  }
}
