package com.ia.core.view.components.properties;

import com.ia.core.view.theme.ThemeState;
import com.ia.core.view.theme.ViewTheme;
import com.ia.core.view.usecase.UseCase;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link ViewVariant}: a matriz intenção × tema × aparência é
 * resolvida para a variante nativa ou classe CSS do tema, com paridade entre
 * Lumo e MD3 e fallback documentado.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("ViewVariant")
class ViewVariantTest {

  /**
   * Matriz completa intenção × tema × aparência.
   *
   * @return combinações da matriz
   */
  static Stream<Arguments> variantThemeAppearance() {
    List<Arguments> arguments = new ArrayList<>();
    for (ViewVariant variant : ViewVariant.values()) {
      for (ViewTheme theme : ViewTheme.values()) {
        for (ThemeState appearance : ThemeState.values()) {
          arguments.add(Arguments.of(variant, theme, appearance));
        }
      }
    }
    return arguments.stream();
  }

  @ParameterizedTest(name = "{0} × {1} × {2}")
  @MethodSource("variantThemeAppearance")
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("resolve a matriz intenção × tema × aparência")
  void shouldResolveEveryIntentInEveryThemeAndAppearance(ViewVariant variant,
                                                         ViewTheme theme,
                                                         ThemeState appearance) {
    ViewVariantStyle style = ViewVariantStyle.resolve(variant, theme, appearance);

    assertThat(style.variant()).isEqualTo(variant);
    assertThat(style.theme()).isEqualTo(theme);
    assertThat(style.appearance()).isEqualTo(appearance);
    assertThat(style.cssClasses())
      .containsExactly("ia-variant-" + variant.name().toLowerCase(Locale.ROOT));
    assertThat(style.cssFallback()).isEqualTo(variant.usesCssFallback(theme));
    if (theme == ViewTheme.MD3) {
      assertThat(style.themeNames()).contains("md3");
    } else {
      assertThat(style.themeNames()).doesNotContain("md3");
    }
    if (!style.cssFallback()) {
      assertThat(style.themeNames()).isNotEmpty();
    }
  }

  @ParameterizedTest
  @EnumSource(ViewVariant.class)
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("toda intenção tem equivalente Lumo e MD3 ou fallback CSS documentado")
  void shouldHaveThemeParityOrDocumentedFallback(ViewVariant variant) {
    assertThat(variant.notificationVariant(ViewTheme.LUMO)).isPresent();

    if (variant.notificationVariant(ViewTheme.MD3).isEmpty()) {
      assertThat(variant.themeNames(ViewTheme.MD3)).contains("md3");
      assertThat(variant.usesCssFallback(ViewTheme.MD3)).isTrue();
      assertThat(variant.cssClassName())
        .startsWith(ViewVariant.CSS_CLASS_PREFIX);
    }
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("erro usa a variante de erro nos dois temas")
  void shouldMapErrorToBothThemes() {
    assertThat(ViewVariant.ERROR.notificationVariant(ViewTheme.LUMO))
      .contains(NotificationVariant.LUMO_ERROR);
    assertThat(ViewVariant.ERROR.notificationVariant(ViewTheme.MD3))
      .contains(NotificationVariant.ERROR);
    assertThat(ViewVariant.ERROR.themeNames(ViewTheme.LUMO))
      .containsExactly("error");
    assertThat(ViewVariant.ERROR.themeNames(ViewTheme.MD3))
      .containsExactly("md3", "error");
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("aplica nomes de tema e classes à notificação")
  void shouldApplyThemeNamesAndClassesToNotification() {
    Notification notification = new Notification();
    ViewVariantStyle style = ViewVariantStyle.resolve(ViewVariant.ERROR,
      ViewTheme.MD3, ThemeState.DARK);

    style.applyTo(notification);

    assertThat(notification.getThemeNames()).contains("md3", "error");
    assertThat(notification.getElement().getClassList())
      .contains("ia-variant-error");
  }

  @Test
  @DisplayName("tolera componente nulo e normaliza tema/aparência nulos")
  void shouldTolerateNulls() {
    ViewVariantStyle style = ViewVariantStyle.resolve(ViewVariant.SUCCESS,
      null, null);

    assertThat(style.theme()).isEqualTo(ViewTheme.LUMO);
    assertThat(style.appearance()).isEqualTo(ThemeState.LIGHT);

    style.applyTo(null);
    assertThat(style.themeNames()).isNotEmpty();
  }
}
