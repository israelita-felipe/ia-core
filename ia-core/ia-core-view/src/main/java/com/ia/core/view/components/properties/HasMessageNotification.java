package com.ia.core.view.components.properties;

import com.vaadin.flow.component.notification.Notification;

/**
 * Propriedade de notificar por meio de mensagem.
 *
 * <p>As mensagens usam {@link ViewVariant} em vez de variantes específicas do
 * Lumo: a intenção semântica é resolvida para a variante/classe do tema ativo
 * (Lumo ou MD3) por {@link HasViewVariants}, e a notificação é criada por
 * {@link HasNotificationCreator}. Nenhuma classe base compartilhada referencia
 * o tema diretamente.
 *
 * @author Israel Araújo
 */
public interface HasMessageNotification
  extends HasNotificationCreator, HasViewVariants {

  /**
   * Exibe mensagem de erro.
   *
   * @param message Mensagem a ser exibida
   * @return a notificação criada e aberta
   */
  default Notification showErrorMessage(String message) {
    return showMessage(ViewVariant.ERROR, message);
  }

  /**
   * Exibe uma mensagem com a intenção semântica informada.
   *
   * @param variant Intenção semântica da mensagem
   * @param message Texto da mensagem
   * @return a notificação criada e aberta
   */
  default Notification showMessage(ViewVariant variant, String message) {
    Notification notification = createNotification(message);
    applyViewVariant(notification, variant);
    notification.open();
    return notification;
  }

  /**
   * Exibe mensagem padrão (intenção de contraste).
   *
   * @param message Mensagem a ser exibida
   * @return a notificação criada e aberta
   */
  default Notification showMessage(String message) {
    return showMessage(ViewVariant.CONTRAST, message);
  }

  /**
   * Exibe mensagem primária.
   *
   * @param message Mensagem a ser exibida
   * @return a notificação criada e aberta
   */
  default Notification showPrimaryMessage(String message) {
    return showMessage(ViewVariant.PRIMARY, message);
  }

  /**
   * Exibe mensagem de sucesso.
   *
   * @param message Mensagem a ser exibida
   * @return a notificação criada e aberta
   */
  default Notification showSucessMessage(String message) {
    return showMessage(ViewVariant.SUCCESS, message);
  }

  /**
   * Exibe mensagem de aviso.
   *
   * @param message Mensagem a ser exibida
   * @return a notificação criada e aberta
   */
  default Notification showWarnMessage(String message) {
    return showMessage(ViewVariant.WARNING, message);
  }

  /**
   * Exibe mensagem de informação.
   *
   * @param message Mensagem a ser exibida
   * @return a notificação criada e aberta
   */
  default Notification showInfoMessage(String message) {
    return showMessage(ViewVariant.INFO, message);
  }
}
