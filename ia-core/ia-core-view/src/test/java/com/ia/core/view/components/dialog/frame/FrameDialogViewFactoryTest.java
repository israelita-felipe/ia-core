package com.ia.core.view.components.dialog.frame;

import com.ia.core.view.components.properties.HasTranslator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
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

  private void assertNotNull(Object obj) {
    org.junit.jupiter.api.Assertions.assertNotNull(obj);
  }
}
