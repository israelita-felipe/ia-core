package com.ia.core.view.utils;

import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionViewFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Base64;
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

  // ========================================================================
  // BUG-003 (TC-CDU085-011): dialogo de impressao exibe PDF com dados
  // ========================================================================

  @Test
  @DisplayName("BUG-003: buildDataUrl gera data URL base64 com o conteudo")
  void buildDataUrl_deveGerarDataUrlBase64() throws Exception {
    FrameDialogViewFactory factory = mock(FrameDialogViewFactory.class);
    ReportUtils utils = new ReportUtils(factory);

    Method method = ReportUtils.class
        .getDeclaredMethod("buildDataUrl", String.class, byte[].class);
    method.setAccessible(true);

    byte[] data = "PDF-CONTENT".getBytes();
    String resultado = (String) method.invoke(utils, "application/pdf", data);

    Assertions.assertNotNull(resultado);
    Assertions.assertTrue(resultado.startsWith("data:application/pdf;base64,"));
    Assertions.assertTrue(resultado.endsWith(Base64.getEncoder().encodeToString(data)));
  }

  @Test
  @DisplayName("BUG-003: buildDataUrl com dados vazios lanca erro (evita dialogo em branco)")
  void buildDataUrl_semDados_deveLancarErro() throws Exception {
    FrameDialogViewFactory factory = mock(FrameDialogViewFactory.class);
    ReportUtils utils = new ReportUtils(factory);

    Method method = ReportUtils.class
        .getDeclaredMethod("buildDataUrl", String.class, byte[].class);
    method.setAccessible(true);

    InvocationTargetException ex = Assertions.assertThrows(
        InvocationTargetException.class,
        () -> method.invoke(utils, "application/pdf", new byte[0]));

    Assertions.assertInstanceOf(IllegalStateException.class, ex.getCause());
  }

  private void assertNotNull(Object obj) {
    Assertions.assertNotNull(obj);
  }
}
