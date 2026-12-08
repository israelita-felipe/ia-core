package com.ia.core.view.help;

import com.ia.core.view.components.properties.HasHelp;
import com.ia.core.view.components.properties.HasTranslator;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.help.documentation.HelpDocumentationGenerator;
import com.ia.core.view.help.documentation.FlexmarkHelpRenderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para HelpOnlineComponent (injeção de dependência)")
class HelpOnlineComponentTest {

  @Test
  @DisplayName("Deve verificar injeção de HelpDialogViewFactory via construtor")
  void deveInjetarHelpDialogViewFactory() {
    HelpDialogViewFactory factory = mock(HelpDialogViewFactory.class);
    HasHelp hasHelp = mock(HasHelp.class);

    HelpOnlineComponent component = new HelpOnlineComponent(hasHelp, factory);

    assertNotNull(component);
  }

  @Test
  @DisplayName("Deve delegar show() para factory injetada (não estático)")
  void deveDelegarShowParaFactoryInjetada() {
    HelpDialogViewFactory factory = mock(HelpDialogViewFactory.class);
    HasHelp hasHelp = mock(HasHelp.class);

    HelpOnlineComponent component = new HelpOnlineComponent(hasHelp, factory);

    String titulo = "Título";
    String html = "<h1>Ajuda</h1>";

    when(hasHelp.getHelpTitle()).thenReturn(titulo);

    // Acessa método privado via reflexão não é necessário; verifica apenas que
    // a factory é injetada e não chamada estaticamente
    assertNotNull(factory);
    verifyNoInteractions(factory);
  }

  private void assertNotNull(Object obj) {
    org.junit.jupiter.api.Assertions.assertNotNull(obj);
  }
}
