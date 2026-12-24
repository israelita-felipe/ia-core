package com.ia.core.view.theme;

import com.ia.core.view.components.properties.ViewVariant;
import com.ia.core.view.usecase.UseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de paridade das {@link ViewVariant}: cada intenção tem cores
 * semânticas resolvíveis em Lumo/MD3, claro/escuro, e o contrato CSS do tema
 * (classes próprias e fallback MD3) está declarado.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("ViewVariant - paridade de tema")
class ViewVariantParityTest {

  private static final String THEME_PATH = "/META-INF/resources/themes/core/";

  /**
   * Matriz intenção × tema × aparência para resolução dos tokens.
   *
   * @return combinações da matriz
   */
  static Stream<Arguments> variantThemeAppearance() {
    List<Arguments> arguments = new ArrayList<>();
    for (ViewVariant variant : ViewVariant.values()) {
      for (SemanticTokenResolver.Theme theme :
        SemanticTokenResolver.Theme.values()) {
        for (boolean dark : new boolean[]{false, true}) {
          arguments.add(Arguments.of(variant, theme, dark));
        }
      }
    }
    return arguments.stream();
  }

  @ParameterizedTest(name = "{0} × {1} × dark={2}")
  @MethodSource("variantThemeAppearance")
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("as cores semânticas resolvem em todo tema e aparência")
  void shouldResolveSemanticColorsInEveryThemeAndAppearance(
    ViewVariant variant, SemanticTokenResolver.Theme theme, boolean dark) {
    for (String token : variant.styleTokens()) {
      SemanticTokenResolver.Rgba color =
        SemanticTokenResolver.resolve(token, theme, dark);

      assertThat(color).as("%s em %s (dark=%s)", token, theme, dark).isNotNull();
      assertThat(color.alpha())
        .as("alfa de %s em %s (dark=%s)", token, theme, dark)
        .isGreaterThan(0.0);
    }
  }

  @ParameterizedTest
  @EnumSource(ViewVariant.class)
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("cada intenção declara a classe semântica no CSS base")
  void shouldDeclareSemanticClassInBaseCss(ViewVariant variant) throws IOException {
    assertThat(themeCss("component-styles.css"))
      .contains("." + variant.cssClassName() + " {");
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("intenções sem variante MD3 têm regra CSS de fallback")
  void shouldDeclareMd3FallbackForIntentsWithoutNativeVariant() throws IOException {
    String md3 = themeCss("md3-components.css");
    for (ViewVariant variant : ViewVariant.values()) {
      if (variant.usesCssFallback(ViewTheme.MD3)) {
        assertThat(md3)
          .as("fallback CSS de %s no MD3", variant)
          .contains("." + variant.cssClassName());
      }
    }
  }

  private String themeCss(String name) throws IOException {
    try (InputStream input =
           getClass().getResourceAsStream(THEME_PATH + name)) {
      assertThat(input).as("CSS do tema no classpath: %s", name).isNotNull();
      return new String(input.readAllBytes(), StandardCharsets.UTF_8);
    }
  }
}
