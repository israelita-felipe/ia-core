package com.ia.core.view.components.dialog.information;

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
public class InformationDialogViewFactory
  implements HasTranslator {
  /**
   * Construtor público
   */
  public InformationDialogViewFactory() {
  }

  /**
   * Exibe o diálogo de confirmação
   *
   * @param action  {@link Runnable} da ação
   * @param title   Título da ação
   * @param message Mensagem da ação
   */
  public void show(Runnable action, String title, String message) {
    showInfo(action, title, message);
  }

  /**
   * Exibe o diálogo de confirmação com componente
   *
   * @param action  {@link Runnable} da ação
   * @param title   Título da ação
   * @param message Componente da mensagem
   */
  public void show(Runnable action, String title, com.vaadin.flow.component.Component message) {
    showInfo(action, title, message);
  }

  /**
   * Exibe o diálogo com título e componente
   *
   * @param title   Título do diálogo
   * @param message Componente da mensagem
   */
  public void show(String title, com.vaadin.flow.component.Component message) {
    showInfo(title, message);
  }

  /**
   * Cria um diálogo de confirmação e abre o diálogo
   *
   * @param action  {@link Runnable} da ação
   * @param title   Título do diálogo
   * @param message Mensagem do diálogo
   */
  private void showInfo(Runnable action, String title, String message) {
    ConfirmDialog confirm = new ConfirmDialog(title, message, $(CoreApplicationTranslator.ACTION.OK),
                                              click -> action.run());
    confirm.open();
  }

  /**
   * Cria um diálogo de confirmação com componente de mensagem
   *
   * @param action  {@link Runnable} da ação
   * @param title   Título do diálogo
   * @param message Componente da mensagem
   */
  private void showInfo(Runnable action, String title, com.vaadin.flow.component.Component message) {
    ConfirmDialog confirm = new ConfirmDialog();
    confirm.setHeader(title);
    confirm.setText(message);
    confirm.setConfirmButton($(CoreApplicationTranslator.ACTION.OK), evt -> {
      action.run();
      confirm.close();
    });
    confirm.open();
  }

  /**
   * Cria um diálogo de confirmação com título e componente
   *
   * @param title   Título do diálogo
   * @param message Componente da mensagem
   */
  private void showInfo(String title, com.vaadin.flow.component.Component message) {
    ConfirmDialog confirm = new ConfirmDialog();
    confirm.setHeader(title);
    confirm.setText(message);
    confirm.setConfirmButton($(CoreApplicationTranslator.ACTION.OK), evt -> confirm.close());
    confirm.open();
  }
}
