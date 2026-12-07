package com.ia.core.view.components.dialog.exception;

import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionViewFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para ExceptionViewFactory (injeção de dependência)")
class ExceptionViewFactoryTest {

  @Test
  @DisplayName("Deve verificar injeção de ExceptionDialogViewFactory via construtor")
  void deveInjetarExceptionDialogViewFactory() {
    ExceptionDialogViewFactory factory = mock(ExceptionDialogViewFactory.class);

    ExceptionViewFactory viewFactory = new ExceptionViewFactory(factory);

    assertNotNull(viewFactory);
  }

  @Test
  @DisplayName("Deve delegar show() para factory injetada (não estático)")
  void deveDelegarShowParaFactoryInjetada() {
    ExceptionDialogViewFactory factory = mock(ExceptionDialogViewFactory.class);
    ExceptionViewFactory viewFactory = new ExceptionViewFactory(factory);

    Throwable erro = new RuntimeException("erro teste");

    viewFactory.show(erro);

    verify(factory, times(1)).show(erro);
  }

  private void assertNotNull(Object obj) {
    org.junit.jupiter.api.Assertions.assertNotNull(obj);
  }
}
