package com.ia.core.view.utils;

import com.vaadin.flow.component.Unit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes do {@link ViewSizeTokens}: os tamanhos vêm do CSS da camada
 * semântica, sem valores repetidos em Java.
 *
 * @author Israel Araújo
 */
@DisplayName("ViewSizeTokens")
class ViewSizeTokensTest {

  @Test
  @DisplayName("largura do editor vem do token --ia-size-editor-width")
  void editorWidthVemDoCss() {
    Size width = ViewSizeTokens.editorWidth();

    assertEquals(800f, width.getSize(), 0.001f);
    assertEquals(Unit.PIXELS, width.getUnit());
  }

  @Test
  @DisplayName("altura do editor vem do token --ia-size-editor-height")
  void editorHeightVemDoCss() {
    Size height = ViewSizeTokens.editorHeight();

    assertEquals(600f, height.getSize(), 0.001f);
    assertEquals(Unit.PIXELS, height.getUnit());
  }

  @Test
  @DisplayName("largura do editor em CSS tem limite de viewport")
  void editorWidthCssTemLimiteDeViewport() {
    assertEquals("min(800px, 95vw)", ViewSizeTokens.editorWidthCss());
  }

  @Test
  @DisplayName("altura do editor em CSS tem limite de viewport")
  void editorHeightCssTemLimiteDeViewport() {
    assertEquals("min(600px, 85vh)", ViewSizeTokens.editorHeightCss());
  }

  @Test
  @DisplayName("token fluido (min) não é convertível em Size")
  void tokenFluidoFalhaComMensagemExplicita() {
    IllegalStateException erro = assertThrows(IllegalStateException.class,
      () -> ViewSizeTokens.size("--ia-size-dialog-height-l"));

    assertTrue(erro.getMessage().contains("--ia-size-dialog-height-l"));
  }

  @Test
  @DisplayName("token inexistente falha com o nome do token")
  void tokenInexistenteFalha() {
    IllegalStateException erro = assertThrows(IllegalStateException.class,
      () -> ViewSizeTokens.size("--ia-size-inexistente"));

    assertTrue(erro.getMessage().contains("--ia-size-inexistente"));
  }

  @Test
  @DisplayName("token de cor não é convertível em tamanho")
  void tokenDeCorFalha() {
    IllegalStateException erro = assertThrows(IllegalStateException.class,
      () -> ViewSizeTokens.size("--ia-color-primary"));

    assertTrue(erro.getMessage().contains("--ia-color-primary"));
  }
}
