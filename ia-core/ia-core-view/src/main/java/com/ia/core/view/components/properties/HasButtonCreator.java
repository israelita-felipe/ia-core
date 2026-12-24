package com.ia.core.view.components.properties;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;

/**
 * Criador de {@link Button}.
 *
 * <p>Centraliza o nome acessível, a ajuda e a variante do botão em um único
 * ponto. O ícone é sempre decorativo ({@code aria-hidden="true"}), pois o nome
 * acessível vem do label visível ou, em botão somente ícone, do
 * {@code aria-label} obrigatório.
 *
 * <p>Como {@link Button} não possui slot de helper text, a ajuda é aplicada
 * como tooltip acessível ({@link com.vaadin.flow.component.shared.HasTooltip}).
 * A variante semântica agnóstica de tema ({@code ViewVariant}) substitui
 * {@link ButtonVariant} na T-022.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface HasButtonCreator
  extends HasHelp {

  /**
   * Cria um botão com label e ajuda.
   *
   * @param label texto visível e nome acessível do botão
   * @param help  texto de ajuda exibido como tooltip (pode ser null)
   * @return o {@link Button} criado
   */
  default Button createButton(String label, String help) {
    Button button = new Button(label);
    setButtonHelp(button, help);
    return button;
  }

  /**
   * Cria um botão com label, ajuda e variantes de tema.
   *
   * @param label    texto visível e nome acessível do botão
   * @param help     texto de ajuda exibido como tooltip (pode ser null)
   * @param variants variantes de tema aplicadas ao botão (pode ser vazio)
   * @return o {@link Button} criado
   */
  default Button createButton(String label, String help,
                              ButtonVariant... variants) {
    Button button = createButton(label, help);
    button.addThemeVariants(variants);
    return button;
  }

  /**
   * Cria um botão com label, ajuda, ícone decorativo e variantes de tema.
   *
   * @param label    texto visível e nome acessível do botão
   * @param help     texto de ajuda exibido como tooltip (pode ser null)
   * @param icon     ícone decorativo do botão (pode ser null)
   * @param variants variantes de tema aplicadas ao botão (pode ser vazio)
   * @return o {@link Button} criado
   */
  default Button createButton(String label, String help, Component icon,
                              ButtonVariant... variants) {
    Button button = createButton(label, help, variants);
    setDecorativeIcon(button, icon);
    return button;
  }

  /**
   * Cria um botão somente ícone com nome acessível obrigatório.
   *
   * <p>O {@code ariaLabel} é o nome acessível do botão, já que não há texto
   * visível. O ícone permanece decorativo para não ser anunciado em dobro.
   *
   * @param ariaLabel nome acessível do botão (não pode ser null ou vazio)
   * @param help      texto de ajuda exibido como tooltip (pode ser null)
   * @param icon      ícone do botão (não pode ser null)
   * @param variants  variantes de tema aplicadas ao botão (pode ser vazio)
   * @return o {@link Button} criado
   */
  default Button createIconButton(String ariaLabel, String help, Component icon,
                                  ButtonVariant... variants) {
    Button button = new Button();
    button.setAriaLabel(ariaLabel);
    setDecorativeIcon(button, icon);
    setButtonHelp(button, help);
    button.addThemeVariants(variants);
    return button;
  }

  /**
   * Aplica o texto de ajuda como tooltip acessível do botão.
   *
   * @param button botão que recebe a ajuda
   * @param help   texto de ajuda (pode ser null ou vazio, quando nada é feito)
   */
  default void setButtonHelp(Button button, String help) {
    if (help != null && !help.isBlank()) {
      button.setTooltipText(help);
    }
  }

  /**
   * Adiciona um ícone decorativo ao botão.
   *
   * @param button botão que recebe o ícone
   * @param icon   ícone decorativo (pode ser null, quando nada é feito)
   */
  private void setDecorativeIcon(Button button, Component icon) {
    if (icon != null) {
      icon.getElement().setAttribute("aria-hidden", "true");
      button.setIcon(icon);
    }
  }
}
