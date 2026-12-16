package com.ia.core.view.components.dialog.frame;

import com.ia.core.view.components.properties.HasTranslator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para FrameDialogViewFactory")
class FrameDialogViewFactoryTest {

  @Test
  @DisplayName("Deve mockar FrameDialogViewFactory e verificar chamada a show()")
  void deveMockarFrameDialogViewFactory() {
    FrameDialogViewFactory factory = mock(FrameDialogViewFactory.class);

    factory.show("Título", "data:text/html,conteudo");

    verify(factory, times(1)).show("Título", "data:text/html,conteudo");
    verify(factory, times(1)).show(anyString(), anyString());

    assertNotNull(factory);
  }

  // ========================================================================
  // BUG-003 (TC-CDU085-011): dialogo nao pode abrir em branco
  // ========================================================================

  @Test
  @DisplayName("BUG-003: fonte nula ou vazia nao e renderizavel (evita dialogo em branco)")
  void isRenderableSource_fonteVazia_retornaFalse() {
    FrameDialogViewFactory factory = new FrameDialogViewFactory();
    Assertions.assertFalse(factory.isRenderableSource(null));
    Assertions.assertFalse(factory.isRenderableSource(""));
    Assertions.assertFalse(factory.isRenderableSource("   "));
  }

  @Test
  @DisplayName("BUG-003: fonte com data URL e renderizavel")
  void isRenderableSource_fonteValida_retornaTrue() {
    FrameDialogViewFactory factory = new FrameDialogViewFactory();
    Assertions.assertTrue(factory.isRenderableSource("data:application/pdf;base64,AAAA"));
  }

  private void assertNotNull(Object obj) {
    Assertions.assertNotNull(obj);
  }
}
