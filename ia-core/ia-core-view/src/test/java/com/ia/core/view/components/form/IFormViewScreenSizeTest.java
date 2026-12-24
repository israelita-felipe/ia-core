package com.ia.core.view.components.form;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testes dos breakpoints canônicos expostos por {@link IFormView.ScreenSize}.
 * <p>
 * Os valores devem permanecer alinhados aos breakpoints do Lumo/Vaadin
 * (640/768/1024/1440 px), com o passo base abaixo de 640 px.
 */
@DisplayName("Breakpoints canônicos de IFormView.ScreenSize")
class IFormViewScreenSizeTest {

  @Test
  @DisplayName("Deve expor os breakpoints canônicos do Lumo")
  void deveExporBreakpointsCanonicosDoLumo() {
    assertEquals("0px", IFormView.ScreenSize.XSM.getWidthValue());
    assertEquals("640px", IFormView.ScreenSize.SM.getWidthValue());
    assertEquals("768px", IFormView.ScreenSize.MD.getWidthValue());
    assertEquals("1024px", IFormView.ScreenSize.LG.getWidthValue());
    assertEquals("1440px", IFormView.ScreenSize.XLG.getWidthValue());
  }
}
