package com.ia.core.view.components.properties;

import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;

/**
 * Criador de {@link Badge}.
 *
 * <p>O texto do badge é sempre visível e o significado não pode depender
 * apenas da cor: quando o texto é uma contagem ou abreviação, informe o nome
 * acessível com {@code aria-label}. Como {@link Badge} não possui slot de
 * helper text, a ajuda é aplicada como atributo {@code title} (tooltip nativo),
 * mesmo mecanismo usado hoje nas views que exibem badges com descrição.
 *
 * <p>As variantes de tema ({@link BadgeVariant}) são repassadas ao componente;
 * a variante semântica agnóstica de tema pertence à abstração
 * {@code ViewVariant}/{@code HasViewVariants} da T-022.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface HasBadgeCreator
  extends HasHelp {

  /**
   * Cria um badge com texto.
   *
   * @param text texto visível do badge
   * @return o {@link Badge} criado
   */
  default Badge createBadge(String text) {
    return new Badge(text);
  }

  /**
   * Cria um badge com texto e variantes de tema.
   *
   * @param text     texto visível do badge
   * @param variants variantes de tema aplicadas ao badge (pode ser vazio)
   * @return o {@link Badge} criado
   */
  default Badge createBadge(String text, BadgeVariant... variants) {
    Badge badge = createBadge(text);
    badge.addThemeVariants(variants);
    return badge;
  }

  /**
   * Cria um badge com nome acessível e ajuda.
   *
   * @param text            texto visível do badge
   * @param accessibleLabel nome acessível que explica o significado do texto
   *                        (pode ser null ou vazio, quando o texto já basta)
   * @param help            texto de ajuda exibido como tooltip nativo (pode ser
   *                        null)
   * @return o {@link Badge} criado
   */
  default Badge createBadge(String text, String accessibleLabel, String help) {
    Badge badge = createBadge(text);
    setBadgeAccessibleLabel(badge, accessibleLabel);
    setBadgeHelp(badge, help);
    return badge;
  }

  /**
   * Aplica o nome acessível ao badge.
   *
   * @param badge           badge que recebe o nome acessível
   * @param accessibleLabel nome acessível (pode ser null ou vazio, quando nada
   *                        é feito)
   */
  default void setBadgeAccessibleLabel(Badge badge, String accessibleLabel) {
    if (accessibleLabel != null && !accessibleLabel.isBlank()) {
      badge.getElement().setAttribute("aria-label", accessibleLabel);
    }
  }

  /**
   * Aplica o texto de ajuda como tooltip nativo do badge.
   *
   * @param badge badge que recebe a ajuda
   * @param help  texto de ajuda (pode ser null ou vazio, quando nada é feito)
   */
  default void setBadgeHelp(Badge badge, String help) {
    if (help != null && !help.isBlank()) {
      badge.getElement().setProperty("title", help);
    }
  }
}
