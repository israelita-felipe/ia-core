package com.ia.core.view.components.properties;

/**
 * Propriedade de confirmação via diálogo
 *
 * @author Israel Araújo
 */
public interface HasConfirmDialog {
  /**
   * Exibe o diálogo de confirmação
   *
   * @param action  {@link Runnable} com a ação a ser executada
   * @param title   Título da mensagem
   * @param message Texto da mensagem
   */
  void confirm(Runnable action, String title, String message);
}
