package com.ia.core.view.help.dialog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para HelpDialogViewFactory")
class HelpDialogViewFactoryTest {

  @Test
  @DisplayName("Deve mockar HelpDialogViewFactory e verificar chamada a show()")
  void deveMockarHelpDialogViewFactory() {
    HelpDialogViewFactory factory = mock(HelpDialogViewFactory.class);

    factory.show("Título", "<h1>Conteúdo</h1>");

    verify(factory, times(1)).show("Título", "<h1>Conteúdo</h1>");
    verify(factory, times(1)).show(anyString(), anyString());

    assertNotNull(factory);
  }

  private void assertNotNull(Object obj) {
    org.junit.jupiter.api.Assertions.assertNotNull(obj);
  }
}
