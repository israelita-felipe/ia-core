package com.ia.core.quartz.view;

import com.ia.core.view.CoreVaadinViewBase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.di.Instantiator;
import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Base para os testes das views do Quartz, provendo o tradutor da UI e uma
 * sessão Vaadin associada à UI corrente.
 * <p>
 * O {@link I18NProvider} devolve a própria chave, o que mantém os rótulos
 * previsíveis nos testes.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
public abstract class QuartzVaadinViewTestBase extends CoreVaadinViewBase {

  /**
   * Configura o {@link VaadinService} corrente com um tradutor de identidade
   * e associa uma sessão à UI corrente.
   */
  @BeforeEach
  void setUpTranslator() {
    VaadinService service = mock(VaadinService.class);
    Instantiator instantiator = createInstantiator();
    when(service.getInstantiator()).thenReturn(instantiator);
    mockedVaadinService.when(VaadinService::getCurrent).thenReturn(service);
    UI.getCurrent().getInternals().setSession(mock(VaadinSession.class));
  }

  private Instantiator createInstantiator() {
    Instantiator instantiator = mock(Instantiator.class);
    when(instantiator.getI18NProvider()).thenReturn(new I18NProvider() {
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

  /**
   * Coleta todos os descendentes de um tipo na árvore de componentes.
   *
   * @param root raiz da busca
   * @param type tipo procurado
   * @param <C>  tipo do componente
   * @return descendentes encontrados, na ordem da árvore
   */
  protected static <C extends Component> List<C> descendantsOf(Component root,
                                                               Class<C> type) {
    List<C> result = new ArrayList<>();
    if (type.isInstance(root)) {
      result.add(type.cast(root));
    }
    root.getChildren().forEach(child -> result.addAll(descendantsOf(child, type)));
    return result;
  }
}
