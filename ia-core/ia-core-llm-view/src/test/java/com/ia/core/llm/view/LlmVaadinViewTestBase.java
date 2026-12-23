package com.ia.core.llm.view;

import com.ia.core.view.CoreVaadinViewBase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.di.Instantiator;
import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;
import java.util.Locale;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

/**
 * Base para os testes das views LLM, provendo o tradutor da UI e uma sessão
 * Vaadin associada à UI corrente.
 * <p>
 * O {@link I18NProvider} devolve a própria chave, o que mantém os rótulos
 * previsíveis nos testes.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
public abstract class LlmVaadinViewTestBase extends CoreVaadinViewBase {

  /**
   * Configura o {@link VaadinService} corrente com um tradutor de identidade
   * e associa uma sessão à UI corrente.
   */
  @BeforeEach
  void setUpTranslator() {
    VaadinService service = mock(VaadinService.class);
    Instantiator instantiator = createInstantiator();
    lenient().when(service.getInstantiator()).thenReturn(instantiator);
    mockedVaadinService.when(VaadinService::getCurrent).thenReturn(service);
    UI ui = UI.getCurrent();
    mockedUI.when(UI::getCurrentOrThrow).thenReturn(ui);
    ui.getInternals().setSession(mock(VaadinSession.class));
  }

  private Instantiator createInstantiator() {
    Instantiator instantiator = mock(Instantiator.class);
    lenient().when(instantiator.getI18NProvider()).thenReturn(new I18NProvider() {
      @Override
      public List<Locale> getProvidedLocales() {
        return List.of(Locale.ENGLISH);
      }

      @Override
      public String getTranslation(String key, Locale locale, Object... params) {
        return key;
      }
    });
    return instantiator;
  }
}
