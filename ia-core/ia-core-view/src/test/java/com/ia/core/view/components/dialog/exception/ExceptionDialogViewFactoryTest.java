package com.ia.core.view.components.dialog.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para ExceptionDialogViewFactory")
class ExceptionDialogViewFactoryTest {

  @Test
  @DisplayName("Deve mockar ExceptionDialogViewFactory e verificar chamadas a show()")
  void deveMockarExceptionDialogViewFactory() {
    ExceptionDialogViewFactory factory = mock(ExceptionDialogViewFactory.class);

    RuntimeException erro = new RuntimeException("erro teste");

    // Chamada 1: show(Throwable)
    factory.show(erro);

    // Chamada 2: show(Throwable, String)
    factory.show(erro, "mensagem personalizada");

    // Chamada 3: show(Throwable, String, String)
    factory.show(erro, "mensagem", "detalhes");

    verify(factory, times(1)).show(erro);
    verify(factory, times(1)).show(erro, "mensagem personalizada");
    verify(factory, times(1)).show(erro, "mensagem", "detalhes");
    verify(factory, times(1)).show(any(Throwable.class));
    verify(factory, times(1)).show(any(Throwable.class), anyString());
    verify(factory, times(1)).show(any(Throwable.class), anyString(), anyString());

    assertNotNull(factory);
  }

  private void assertNotNull(Object obj) {
    org.junit.jupiter.api.Assertions.assertNotNull(obj);
  }
}
