package com.ia.core.view.validation;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes para ViewAccessibilityValidator (T-060)")
class ViewAccessibilityValidatorTest {

  @Test
  @DisplayName("Deve detectar botão sem rótulo acessível (VIW_002)")
  void deveDetectarBotaoSemRotulo() {
    Button button = new Button();
    ViewAccessibilityValidator validator = new ViewAccessibilityValidator();
    validator.validate(button);

    assertTrue(validator.hasCriticalViolations());
    assertEquals(1, validator.criticalViolationCount());
    assertTrue(validator.getResults().get(0).message.contains("Botão sem rótulo"));
  }

  @Test
  @DisplayName("Não deve reportar violação para botão com texto")
  void naoDeveReportarBotaoComTexto() {
    Button button = new Button("Salvar");
    ViewAccessibilityValidator validator = new ViewAccessibilityValidator();
    validator.validate(button);

    assertFalse(validator.hasCriticalViolations());
    assertEquals(0, validator.criticalViolationCount());
  }

  @Test
  @DisplayName("Não deve reportar violação para botão com aria-label")
  void naoDeveReportarBotaoComAriaLabel() {
    Button button = new Button();
    button.getElement().setAttribute("aria-label", "Salvar");
    ViewAccessibilityValidator validator = new ViewAccessibilityValidator();
    validator.validate(button);

    assertFalse(validator.hasCriticalViolations());
  }

  @Test
  @DisplayName("Deve detectar campo de texto sem label")
  void deveDetectarCampoSemLabel() {
    TextField field = new TextField();
    ViewAccessibilityValidator validator = new ViewAccessibilityValidator();
    validator.validate(field);

    assertTrue(validator.hasCriticalViolations());
    assertTrue(validator.getResults().get(0).message.contains("Campo de texto"));
  }

  @Test
  @DisplayName("Não deve reportar violação para campo com label")
  void naoDeveReportarCampoComLabel() {
    TextField field = new TextField();
    field.setLabel("Nome");
    ViewAccessibilityValidator validator = new ViewAccessibilityValidator();
    validator.validate(field);

    assertFalse(validator.hasCriticalViolations());
  }

  @Test
  @DisplayName("Componentes nulos não devem causar exceção")
  void componenteNuloNaoDeveCausarExcecao() {
    ViewAccessibilityValidator validator = new ViewAccessibilityValidator();
    assertDoesNotThrow(() -> validator.validate(null));
    assertFalse(validator.hasCriticalViolations());
  }

  @Test
  @DisplayName("Deve acumular múltiplos resultados")
  void deveAcumularMultiplosResultados() {
    Button b1 = new Button();
    Button b2 = new Button();
    ViewAccessibilityValidator validator = new ViewAccessibilityValidator();
    validator.validate(b1).validate(b2);

    assertEquals(2, validator.criticalViolationCount());
  }
}
