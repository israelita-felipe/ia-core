package com.ia.core.llm.view.dialog;

import com.ia.core.llm.service.model.ontologia.ExplicacaoInconsistenciaDTO;
import com.ia.core.view.components.properties.HasButtonCreator;
import com.ia.core.view.components.properties.HasTextAreaCreator;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import java.util.List;

/**
 * Dialog para exibição e explicação de inconsistências em ontologias.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class InconsistenciaDialog extends Dialog
  implements HasButtonCreator, HasTextAreaCreator {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InconsistenciaDialog.class);


  private final TextArea explicacaoArea;
  private final TextArea axiomasArea;
  private final TextArea sugestoesArea;
  private final Button corrigirButton;
  private final Button fecharButton;
  private final H3 titulo;
  private final Span gravidadeLabel;

  private ExplicacaoInconsistenciaDTO explicacaoAtual;

  public InconsistenciaDialog() {
    setSizeFull();
    setWidth("var(--ia-size-dialog-width-m)");
    setHeight("var(--ia-size-dialog-height-m)");

    // Header
    titulo = new H3("Inconsistência Detectada");

    gravidadeLabel = new Span();
    gravidadeLabel.addClassName("inconsistencia-gravidade");

    HorizontalLayout headerLayout = new HorizontalLayout(titulo, gravidadeLabel);
    headerLayout.setWidthFull();
    headerLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

    // Explicação em linguagem natural
    explicacaoArea = createTextArea("Explicação", null);
    explicacaoArea.setReadOnly(true);
    explicacaoArea.setWidthFull();
    explicacaoArea.addClassName("inconsistencia-text-area");

    // Axiomas causadores
    axiomasArea = createTextArea("Axiomas Causadores", null);
    axiomasArea.setReadOnly(true);
    axiomasArea.setWidthFull();
    axiomasArea.addClassName("inconsistencia-text-area--axiomas");

    // Sugestões de correção
    sugestoesArea = createTextArea("Sugestões de Correção", null);
    sugestoesArea.setReadOnly(true);
    sugestoesArea.setWidthFull();
    sugestoesArea.addClassName("inconsistencia-text-area");

    // Botões
    corrigirButton = createButton("Corrigir Automaticamente", null,
                                  VaadinIcon.WRENCH.create());
    corrigirButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
    corrigirButton.addClickListener(e -> corrigirInconsistencia());

    fecharButton = createButton("Fechar", null, VaadinIcon.CLOSE.create());
    fecharButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
    fecharButton.addClickListener(e -> close());

    HorizontalLayout buttonLayout = new HorizontalLayout(corrigirButton, fecharButton);
    buttonLayout.setWidthFull();
    buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
    buttonLayout.addClassName("inconsistencia-actions");

    // Layout principal
    VerticalLayout layout = new VerticalLayout(headerLayout, explicacaoArea,
                                               axiomasArea, sugestoesArea, buttonLayout);
    layout.setSizeFull();
    layout.setPadding(true);
    layout.setSpacing(true);

    add(layout);
  }

  /**
   * Define a explicação da inconsistência a ser exibida.
   */
  public void setExplicacao(ExplicacaoInconsistenciaDTO explicacao) {
    this.explicacaoAtual = explicacao;

    if (explicacao != null) {
      gravidadeLabel.setText("Gravidade: " + explicacao.getGravidade());
      applyGravidadeClass(explicacao.getGravidade());

      explicacaoArea.setValue(explicacao.getExplicacaoNatural());

      List<String> axiomas = explicacao.getAxiomasCausadores();
      axiomasArea.setValue(String.join("\n", axiomas));

      List<String> sugestoes = explicacao.getSugestoesCorrecao();
      sugestoesArea.setValue(String.join("\n", sugestoes));
    }
  }

  /**
   * Aplica a classe de cor da gravidade, removendo a anterior.
   */
  private void applyGravidadeClass(String gravidade) {
    gravidadeLabel.removeClassNames(
        "inconsistencia-gravidade--error",
        "inconsistencia-gravidade--warning",
        "inconsistencia-gravidade--info");
    String classe = getClasseGravidade(gravidade);
    if (classe != null) {
      gravidadeLabel.addClassName(classe);
    }
  }

  /**
   * Retorna a classe de cor baseada na gravidade.
   */
  private String getClasseGravidade(String gravidade) {
    if (gravidade == null) return null;

    return switch (gravidade.toUpperCase()) {
      case "ERROR" -> "inconsistencia-gravidade--error";
      case "WARNING" -> "inconsistencia-gravidade--warning";
      case "INFO" -> "inconsistencia-gravidade--info";
      default -> null;
    };
  }

  /**
   * Tenta corrigir a inconsistência automaticamente.
   */
  private void corrigirInconsistencia() {
    if (explicacaoAtual == null) {
      return;
    }

    log.info("Iniciando correção automática de inconsistência");

    // Na implementação completa, chamaria o serviço REST para correção
    // Por enquanto, apenas exibe uma mensagem
    sugestoesArea.setValue(sugestoesArea.getValue() + "\n\n[Correção automática iniciada...]");
  }

  /**
   * Define o título do dialog.
   */
  public void setTitulo(String titulo) {
    this.titulo.setText(titulo);
  }

  /**
   * Limpa os campos.
   */
  public void limpar() {
    explicacaoAtual = null;
    gravidadeLabel.setText("");
    explicacaoArea.clear();
    axiomasArea.clear();
    sugestoesArea.clear();
  }
}
