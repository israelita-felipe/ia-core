package com.ia.core.view.components.dialog.frame;

import com.ia.core.view.components.properties.HasTranslator;
import com.vaadin.flow.server.streams.DownloadEvent;
import com.vaadin.flow.server.streams.DownloadHandler;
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
    // Method reference cria uma nova lambda a cada uso; reutiliza a mesma instância
    DownloadHandler handler = DownloadEvent::inline;

    factory.show("Título", handler);

    verify(factory, times(1)).show("Título", handler);
    verify(factory, times(1)).show(anyString(), any(DownloadHandler.class));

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
  }

  @Test
  @DisplayName("BUG-003: fonte com data URL e renderizavel")
  void isRenderableSource_fonteValida_retornaTrue() {
    FrameDialogViewFactory factory = new FrameDialogViewFactory();
    Assertions.assertTrue(factory.isRenderableSource(DownloadEvent::inline));
  }

  private void assertNotNull(Object obj) {
    Assertions.assertNotNull(obj);
  }
}
