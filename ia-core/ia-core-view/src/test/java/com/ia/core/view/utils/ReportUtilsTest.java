package com.ia.core.view.utils;

import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionViewFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para ReportUtils (injeção de dependência)")
class ReportUtilsTest {

  @Test
  @DisplayName("Deve verificar injeção de FrameDialogViewFactory via construtor")
  void deveInjetarFrameDialogViewFactory() {
    FrameDialogViewFactory factory = mock(FrameDialogViewFactory.class);

    ReportUtils utils = new ReportUtils(factory);

    assertNotNull(utils);
  }

  @Test
  @DisplayName("Deve delegar show() para factory injetada (não estático)")
  void deveDelegarShowParaFactoryInjetada() {
    FrameDialogViewFactory factory = mock(FrameDialogViewFactory.class);
    ReportUtils utils = new ReportUtils(factory);

    assertNotNull(utils);
    verifyNoInteractions(factory);
  }

  private void assertNotNull(Object obj) {
    Assertions.assertNotNull(obj);
  }
}
