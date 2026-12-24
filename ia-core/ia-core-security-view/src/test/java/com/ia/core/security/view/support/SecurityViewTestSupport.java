package com.ia.core.security.view.support;

import com.ia.core.view.CoreVaadinViewBase;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.ReportUtils;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.di.Instantiator;
import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.locks.ReentrantLock;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

/**
 * Base para os testes de view do módulo de segurança.
 * <p>
 * Complementa o ambiente Vaadin simulado de {@link CoreVaadinViewBase}
 * com um {@link I18NProvider} que devolve a própria chave de tradução,
 * permitindo construir os componentes sem depender do contexto Spring.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public abstract class SecurityViewTestSupport extends CoreVaadinViewBase {

  /**
   * Provedor de tradução usado pelos componentes.
   */
  protected I18NProvider i18nProvider;

  /**
   * Serviço Vaadin simulado.
   */
  protected VaadinService vaadinService;

  /**
   * Sessão Vaadin associada à UI corrente.
   */
  protected VaadinSession vaadinSession;

  /**
   * Fábrica de diálogos usada pelas views.
   */
  protected ViewFactory viewFactory;

  /**
   * Cria uma fábrica de diálogos com todas as fábricas simuladas.
   *
   * @return {@link ViewFactory} pronta para uso
   */
  protected static ViewFactory createViewFactory() {
    return new ViewFactory(mock(InformationDialogViewFactory.class),
        mock(FrameDialogViewFactory.class),
        mock(ExceptionDialogViewFactory.class),
        mock(ConfirmDialogViewFactory.class),
        mock(HelpDialogViewFactory.class),
        mock(ReportUtils.class));
  }

  /**
   * Configura o provedor de tradução, o serviço Vaadin corrente e a sessão da UI.
   */
  @BeforeEach
  void setUpI18nProvider() {
    viewFactory = createViewFactory();
    i18nProvider = mock(I18NProvider.class);
    lenient().when(i18nProvider.getProvidedLocales()).thenReturn(List.of(Locale.ENGLISH));
    lenient().when(i18nProvider.getTranslation(anyString(), any(Locale.class), any(Object[].class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    vaadinService = mock(VaadinService.class);
    Instantiator instantiator = mock(Instantiator.class);
    lenient().when(vaadinService.getInstantiator()).thenReturn(instantiator);
    lenient().when(instantiator.getI18NProvider()).thenReturn(i18nProvider);
    lenient().when(vaadinService.getDeploymentConfiguration())
        .thenReturn(mock(com.vaadin.flow.function.DeploymentConfiguration.class));
    com.vaadin.flow.server.VaadinContext vaadinContext =
        mock(com.vaadin.flow.server.VaadinContext.class);
    lenient().when(vaadinService.getContext()).thenReturn(vaadinContext);
    lenient().when(vaadinContext.getAttribute(any(Class.class), any(java.util.function.Supplier.class)))
        .thenReturn(mock(com.vaadin.flow.server.startup.ApplicationConfiguration.class));
    lenient().when(VaadinService.getCurrent()).thenReturn(vaadinService);

    vaadinSession = new VaadinSession(vaadinService);
    try {
      var lockField = VaadinSession.class.getDeclaredField("lock");
      lockField.setAccessible(true);
      lockField.set(vaadinSession, new ReentrantLock());
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
    vaadinSession.lock();
    VaadinSession.setCurrent(vaadinSession);
    UI ui = UI.getCurrent();
    ui.getInternals().setSession(vaadinSession);
    lenient().when(UI.getCurrentOrThrow()).thenReturn(ui);
  }

  /**
   * Libera a sessão Vaadin ao final do teste.
   */
  @AfterEach
  void tearDownSession() {
    VaadinSession.setCurrent(null);
    if (vaadinSession != null && vaadinSession.hasLock()) {
      vaadinSession.unlock();
    }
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
