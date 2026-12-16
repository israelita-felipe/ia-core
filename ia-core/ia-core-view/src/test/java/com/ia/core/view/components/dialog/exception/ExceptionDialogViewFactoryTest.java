package com.ia.core.view.components.dialog.exception;

import com.ia.core.service.exception.ServiceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;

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

    Assertions.assertNotNull(factory);
  }

  // ========================================================================
  // BUG-001 (TC-CDU085-009): mensagem de erro sem tags HTML
  // ========================================================================

  @Test
  @DisplayName("BUG-001: formatServiceExceptionMessage deve retornar texto simples, sem tags HTML")
  void formatServiceExceptionMessage_naoDeveConterTagsHtml() throws Exception {
    ServiceException ex = new ServiceException("Erro 1");
    ex.add(new Exception("Erro 2"));
    ex.add(new Exception("Erro 3"));

    Method method = ExceptionDialogViewFactory.class
        .getDeclaredMethod("formatServiceExceptionMessage", ServiceException.class);
    method.setAccessible(true);

    ExceptionDialogViewFactory factory = new ExceptionDialogViewFactory();
    String resultado = (String) method.invoke(factory, ex);

    Assertions.assertNotNull(resultado);
    // Nao deve conter tags HTML
    Assertions.assertFalse(resultado.contains("<ol>"));
    Assertions.assertFalse(resultado.contains("<li>"));
    Assertions.assertFalse(resultado.contains("</ol>"));
    Assertions.assertFalse(resultado.contains("</li>"));
    // Cada erro em linha separada, texto legível
    Assertions.assertTrue(resultado.contains("Erro 1"));
    Assertions.assertTrue(resultado.contains("Erro 2"));
    Assertions.assertTrue(resultado.contains("Erro 3"));
  }

  @Test
  @DisplayName("BUG-001: formatServiceExceptionMessage com um unico erro nao gera HTML")
  void formatServiceExceptionMessage_unicoErro_semHtml() throws Exception {
    ServiceException ex = new ServiceException("Apenas um erro");

    Method method = ExceptionDialogViewFactory.class
        .getDeclaredMethod("formatServiceExceptionMessage", ServiceException.class);
    method.setAccessible(true);

    ExceptionDialogViewFactory factory = new ExceptionDialogViewFactory();
    String resultado = (String) method.invoke(factory, ex);

    Assertions.assertNotNull(resultado);
    Assertions.assertFalse(resultado.contains("<"));
    Assertions.assertFalse(resultado.contains(">"));
    Assertions.assertTrue(resultado.contains("Apenas um erro"));
  }

  // ========================================================================
  // BUG-002 (TC-CDU085-010): codigo de erro e trace-id no dialog de excecao
  // ========================================================================

  @Test
  @DisplayName("BUG-002: formatErrorHeader deve exibir codigo de erro e correlationId")
  void formatErrorHeader_deveExibirCodigoErroECorrelationId() throws Exception {
    Method method = ExceptionDialogViewFactory.class
        .getDeclaredMethod("formatErrorHeader", String.class, String.class);
    method.setAccessible(true);

    ExceptionDialogViewFactory factory = new ExceptionDialogViewFactory();
    String resultado = (String) method.invoke(factory, "ERR_001", "corr-abc-123");

    Assertions.assertNotNull(resultado);
    Assertions.assertTrue(resultado.contains("ERR_001"));
    Assertions.assertTrue(resultado.contains("corr-abc-123"));
  }

  @Test
  @DisplayName("BUG-002: formatErrorHeader sem codigo e correlationId nao exibe nada")
  void formatErrorHeader_semValores_naoExibe() throws Exception {
    Method method = ExceptionDialogViewFactory.class
        .getDeclaredMethod("formatErrorHeader", String.class, String.class);
    method.setAccessible(true);

    ExceptionDialogViewFactory factory = new ExceptionDialogViewFactory();
    String resultado = (String) method.invoke(factory, "", "");

    Assertions.assertNotNull(resultado);
    Assertions.assertTrue(resultado.isBlank());
  }

  private void assertNotNull(Object obj) {
    Assertions.assertNotNull(obj);
  }
}
