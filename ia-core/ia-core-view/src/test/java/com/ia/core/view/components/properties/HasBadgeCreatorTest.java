package com.ia.core.view.components.properties;

import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de defaults de {@link HasBadgeCreator}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("HasBadgeCreator")
class HasBadgeCreatorTest {

  private final CreatorTestSupport creator = new CreatorTestSupport();

  @Test
  @DisplayName("cria badge com texto e largura natural")
  void deveCriarBadgeComTexto() {
    Badge badge = creator.createBadge("3");

    assertThat(badge.getText()).isEqualTo("3");
    assertThat(badge.getWidth()).isNotEqualTo("100%");
  }

  @Test
  @DisplayName("aplica variantes de tema")
  void deveAplicarVariantes() {
    Badge badge = creator.createBadge("OK", BadgeVariant.SUCCESS);

    assertThat(badge.getThemeNames()).contains("success");
  }

  @Test
  @DisplayName("aplica nome acessível e ajuda")
  void deveCriarBadgeAcessivel() {
    Badge badge = creator.createBadge("3", "3 pendências", "Abre a lista");

    assertThat(badge.getText()).isEqualTo("3");
    assertThat(badge.getElement().getAttribute("aria-label"))
      .isEqualTo("3 pendências");
    assertThat(badge.getElement().getProperty("title"))
      .isEqualTo("Abre a lista");
  }

  @Test
  @DisplayName("não aplica nome acessível nem ajuda quando ausentes")
  void naoDeveAplicarMetadadosAusentes() {
    Badge badge = creator.createBadge("1", null, "  ");

    assertThat(badge.getElement().getAttribute("aria-label")).isNull();
    assertThat(badge.getElement().getProperty("title")).isNull();
  }
}
