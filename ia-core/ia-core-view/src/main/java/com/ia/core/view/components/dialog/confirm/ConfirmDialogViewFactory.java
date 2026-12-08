package com.ia.core.view.components.dialog.confirm;

import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.view.components.properties.HasTranslator;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import org.springframework.stereotype.Component;

/**
 * Fábrica para diálogos de confirmação
 *
 * @author Israel Araújo
 */
@Component
public class ConfirmDialogViewFactory
  implements HasTranslator {
  /**
   * Exibe o diálogo de confirmação
   *
   * @param action  {@link Runnable} da ação
   * @param title   Título da ação
   * @param message Mensagem da ação
   */
  public void show(Runnable action, String title, String message) {
    showConfirm(action, title, message);
  }

  /**
   * Construtor público
   */
  public ConfirmDialogViewFactory() {
  }

  /**
   * Cria um diálog de confirmação e abre o diálogo
   *
   * @param action  {@link Runnable} da ação
   * @param title   Título do diálogo
   * @param message Mensagem da ação
   */
  private void showConfirm(Runnable action, String title, String message) {
    ConfirmDialog confirm = new ConfirmDialog(title, message, $(CoreApplicationTranslator.ACTION.YES),
                                              click -> action.run(),
                                              $(CoreApplicationTranslator.ACTION.NO), click -> {
                                              });
    confirm.open();
  }
}
