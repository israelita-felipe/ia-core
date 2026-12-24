package com.ia.core.view.components.dialog.frame;

import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.view.components.dialog.DialogHeaderBar;
import com.ia.core.view.components.properties.HasTranslator;
import com.ia.core.view.theme.DesignSystemApplier;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.dialog.DialogVariant;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.server.streams.DownloadHandler;
import org.springframework.stereotype.Component;

/**
 * Fábrica para diálogos de confirmação
 *
 * @author Israel Araújo
 */
@Component
public class FrameDialogViewFactory
  implements HasTranslator {
  /**
   * Exibe o diálogo de confirmação
   *
   * @param title Título da ação
   * @param src   Conteúdo
   */
  public void show(String title, DownloadHandler src) {
    showFrame(title, src);
  }

  /**
   * Construtor público
   */
  public FrameDialogViewFactory() {
  }

  private static final org.slf4j.Logger log =
      org.slf4j.LoggerFactory.getLogger(FrameDialogViewFactory.class);

  /**
   * Cria um diálog de confirmação e abre o diálogo
   *
   * @param title Título do diálogo
   * @param src   Conteúdo do frame
   */
  private void showFrame(String title, DownloadHandler src) {
    if (!isRenderableSource(src)) {
      log.warn("FrameDialogViewFactory.show ignorado: fonte nula ou vazia (evita diálogo em branco)");
      return;
    }
    IFrame iframe = new IFrame(src);
    iframe.addClassName("frame-dialog-iframe");
    iframe.setSizeFull();
    Dialog dialog = new Dialog(iframe);
    // Variante estrutural agnóstica de tema (Vaadin 25): o nome de tema
    // "no-padding" vale para Lumo e MD3, sem constante específica de tema.
    dialog.addThemeVariants(DialogVariant.NO_PADDING);
    dialog.addClassName("dialog-size-m");
    DesignSystemApplier.applyToPage(dialog);
    DialogHeaderBar header = DialogHeaderBar.addTo(dialog);
    header.setMaximized(true);
    dialog.setHeaderTitle(title);

    Button close = new Button($(CoreApplicationTranslator.ACTION.CANCEL),
        click -> dialog.close());
    close.addClassName("frame-dialog-close");
    dialog.getFooter().add(close);

    dialog.open();
  }

  /**
   * Indica se a fonte informada pode ser renderizada no frame.
   *
   * <p>Fonte nula ou em branco resultaria em um diálogo vazio, então deve ser
   * rejeitada (BUG-003 / TC-CDU085-011).
   *
   * @param src conteúdo do frame
   * @return {@code true} se a fonte é não nula e não em branco
   */
  boolean isRenderableSource(DownloadHandler src) {
    return src != null;
  }
}
