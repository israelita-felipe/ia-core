package com.ia.core.view.components.dialog.information;

import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.view.components.dialog.DialogHeaderBar;
import com.ia.core.view.components.properties.HasTranslator;
import com.ia.core.view.theme.DesignSystemApplier;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/**
 * Fábrica para diálogos de informação com anatomia padronizada:
 * cabeçalho via {@link DialogHeaderBar}, conteúdo no corpo e ação no rodapé,
 * tamanho por token CSS {@code .dialog-size-m}.
 *
 * @author Israel Araújo
 */
@org.springframework.stereotype.Component
public class InformationDialogViewFactory
    implements HasTranslator {

  /**
   * Construtor público
   */
  public InformationDialogViewFactory() {
  }

  /**
   * Exibe o diálogo de informação com ação.
   *
   * @param action  {@link Runnable} da ação
   * @param title   Título da ação
   * @param message Mensagem da ação
   */
  public void show(Runnable action, String title, String message) {
    showInfo(action, title, message);
  }

  /**
   * Exibe o diálogo de informação com componente de mensagem.
   *
   * @param action  {@link Runnable} da ação
   * @param title   Título da ação
   * @param message Componente da mensagem
   */
  public void show(Runnable action, String title, Component message) {
    showInfo(action, title, message);
  }

  /**
   * Exibe o diálogo com título e componente de mensagem.
   *
   * @param title   Título do diálogo
   * @param message Componente da mensagem
   */
  public void show(String title, Component message) {
    showInfo(title, message);
  }

  /**
   * Cria um diálogo de informação e abre o diálogo.
   *
   * @param action  {@link Runnable} da ação
   * @param title   Título do diálogo
   * @param message Mensagem do diálogo
   */
  private void showInfo(Runnable action, String title, String message) {
    Dialog dialog = new Dialog();
    dialog.addClassName("dialog-size-m");
    DesignSystemApplier.applyToPage(dialog);

    DialogHeaderBar header = DialogHeaderBar.addTo(dialog);
    header.setCaption(title);

    VerticalLayout layout = new VerticalLayout();
    layout.setPadding(false);
    layout.setSpacing(false);
    layout.setWidthFull();

    Div messageDiv = new Div(message);
    messageDiv.addClassName("info-dialog-message");
    layout.add(messageDiv);

    dialog.add(layout);

    Button ok = new Button($(CoreApplicationTranslator.ACTION.OK),
        click -> {
          action.run();
          dialog.close();
        });
    ok.addClassName("info-dialog-ok");

    dialog.getFooter().add(ok);

    dialog.open();
  }

  /**
   * Cria um diálogo de informação com componente de mensagem.
   *
   * @param action  {@link Runnable} da ação
   * @param title   Título do diálogo
   * @param message Componente da mensagem
   */
  private void showInfo(Runnable action, String title, Component message) {
    Dialog dialog = new Dialog();
    dialog.addClassName("dialog-size-m");
    DesignSystemApplier.applyToPage(dialog);

    DialogHeaderBar header = DialogHeaderBar.addTo(dialog);
    header.setCaption(title);

    VerticalLayout layout = new VerticalLayout();
    layout.setPadding(false);
    layout.setSpacing(false);
    layout.setWidthFull();

    layout.add(message);

    dialog.add(layout);

    Button ok = new Button($(CoreApplicationTranslator.ACTION.OK),
        click -> {
          action.run();
          dialog.close();
        });
    ok.addClassName("info-dialog-ok");

    dialog.getFooter().add(ok);

    dialog.open();
  }

  /**
   * Cria um diálogo de informação com título e componente.
   *
   * @param title   Título do diálogo
   * @param message Componente da mensagem
   */
  private void showInfo(String title, Component message) {
    Dialog dialog = new Dialog();
    dialog.addClassName("dialog-size-m");
    DesignSystemApplier.applyToPage(dialog);

    DialogHeaderBar header = DialogHeaderBar.addTo(dialog);
    header.setCaption(title);

    VerticalLayout layout = new VerticalLayout();
    layout.setPadding(false);
    layout.setSpacing(false);
    layout.setWidthFull();

    layout.add(message);

    dialog.add(layout);

    Button ok = new Button($(CoreApplicationTranslator.ACTION.OK),
        click -> dialog.close());
    ok.addClassName("info-dialog-ok");

    dialog.getFooter().add(ok);

    dialog.open();
  }
}
