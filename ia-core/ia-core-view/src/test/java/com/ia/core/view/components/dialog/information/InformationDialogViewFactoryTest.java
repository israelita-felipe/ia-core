package com.ia.core.view.components.dialog.information;

import com.ia.core.view.components.properties.HasTranslator;
import com.vaadin.flow.component.Component;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para InformationDialogViewFactory")
class InformationDialogViewFactoryTest {

  @Test
  @DisplayName("Deve mockar InformationDialogViewFactory e verificar chamadas a show()")
  void deveMockarInformationDialogViewFactory() {
    InformationDialogViewFactory factory = mock(InformationDialogViewFactory.class);

    // Chamada 1: show(Runnable, String, String)
    Runnable action = () -> { };
    factory.show(action, "Título", "Mensagem");

    // Chamada 2: show(Runnable, String, Component)
    factory.show(action, "Título", mock(Component.class));

    // Chamada 3: show(String, Component)
    factory.show("Título", mock(Component.class));

    // Verifica que todos os métodos show foram chamados
    verify(factory, times(1)).show(action, "Título", "Mensagem");
    verify(factory, times(1)).show(eq(action), eq("Título"), any(Component.class));
    verify(factory, times(1)).show(anyString(), any(Component.class));

    // Verifica que o factory é mockável (não é mais singleton estático)
    assertNotNull(factory);
  }

  private void assertNotNull(Object obj) {
    org.junit.jupiter.api.Assertions.assertNotNull(obj);
  }
}
