package com.ia.core.view.components.dialog.confirm;

import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.view.components.dialog.DialogHeaderBar;
import com.ia.core.view.components.properties.HasTranslator;
import com.ia.core.view.theme.DesignSystemApplier;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.springframework.stereotype.Component;

/**
 * Fábrica para diálogos de confirmação com anatomia padronizada:
 * cabeçalho via {@link DialogHeaderBar}, conteúdo no corpo e ações no rodapé,
 * tamanho por token CSS {@code .dialog-size-m}.
 *
 * @author Israel Araújo
 */
@Component
public class ConfirmDialogViewFactory
    implements HasTranslator {

  /**
   * Construtor público
   */
  public ConfirmDialogViewFactory() {
  }

  /**
   * Exibe o diálogo de confirmação com anatomia padronizada.
   *
   * @param action  {@link Runnable} da ação de confirmação
   * @param title   Título do diálogo
   * @param message Mensagem da ação
   */
  public void show(Runnable action, String title, String message) {
    showConfirm(action, title, message);
  }

  /**
   * Cria um diálogo de confirmação e abre o diálogo.
   *
   * @param action  {@link Runnable} da ação de confirmação
   * @param title   Título do diálogo
   * @param message Mensagem da ação
   */
  private void showConfirm(Runnable action, String title, String message) {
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
    messageDiv.addClassName("confirm-dialog-message");
    layout.add(messageDiv);

    dialog.add(layout);

    Button yes = new Button($(CoreApplicationTranslator.ACTION.YES),
        click -> {
          action.run();
          dialog.close();
        });
    yes.addClassName("confirm-dialog-yes");

    Button no = new Button($(CoreApplicationTranslator.ACTION.NO),
        click -> dialog.close());
    no.addClassName("confirm-dialog-no");

    dialog.getFooter().add(yes, no);

    dialog.open();
  }
}
