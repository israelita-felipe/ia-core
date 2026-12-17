package com.ia.core.view.theme;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes unitários para DesignSystemApplier")
class DesignSystemApplierTest {

  @Test
  @DisplayName("applyToPage adiciona classes de página e tema MD3")
  void applyToPage_adicionaClasses() {
    Component component = new Div();
    DesignSystemApplier.applyToPage(component);

    assertTrue(component.getElement().getClassList().contains("ds-page"));
    assertTrue(component.getElement().getClassList().contains("md3-theme"));
  }

  @Test
  @DisplayName("applyToForm adiciona classes de formulário e tema MD3")
  void applyToForm_adicionaClasses() {
    Component component = new Div();
    DesignSystemApplier.applyToForm(component);

    assertTrue(component.getElement().getClassList().contains("ds-form"));
    assertTrue(component.getElement().getClassList().contains("md3-theme"));
  }

  @Test
  @DisplayName("applyToList adiciona classes de lista e tema MD3")
  void applyToList_adicionaClasses() {
    Component component = new Div();
    DesignSystemApplier.applyToList(component);

    assertTrue(component.getElement().getClassList().contains("ds-list"));
    assertTrue(component.getElement().getClassList().contains("md3-theme"));
  }

  @Test
  @DisplayName("métodos não lançam exceção quando componente é nulo")
  void metodos_naoLancamExcecao_quandoNulo() {
    assertDoesNotThrow(() -> DesignSystemApplier.applyToPage(null));
    assertDoesNotThrow(() -> DesignSystemApplier.applyToForm(null));
    assertDoesNotThrow(() -> DesignSystemApplier.applyToList(null));
    assertDoesNotThrow(() -> DesignSystemApplier.applyAccessibility(null));
  }

  @Test
  @DisplayName("applyAccessibility define atributo aria-live")
  void applyAccessibility_definindoAriaLive() {
    Component component = new Div();
    DesignSystemApplier.applyAccessibility(component);

    assertEquals("polite", component.getElement().getAttribute("aria-live"));
  }
}
