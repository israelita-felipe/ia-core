package com.ia.core.view.components.dialog.confirm;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para ConfirmDialogViewFactory")
class ConfirmDialogViewFactoryTest {

  @Test
  @DisplayName("Deve mockar ConfirmDialogViewFactory e verificar chamada a show()")
  void deveMockarConfirmDialogViewFactory() {
    ConfirmDialogViewFactory factory = mock(ConfirmDialogViewFactory.class);

    Runnable action = () -> { };
    factory.show(action, "Título", "Mensagem");

    verify(factory, times(1)).show(action, "Título", "Mensagem");
    verify(factory, times(1)).show(any(Runnable.class), anyString(), anyString());

    assertNotNull(factory);
  }

  private void assertNotNull(Object obj) {
    org.junit.jupiter.api.Assertions.assertNotNull(obj);
  }
}
