package com.ia.core.communication.view.support;

import com.ia.core.view.CoreVaadinViewBase;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.translator.CoreViewTranslator;
import com.ia.core.view.utils.ReportUtils;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.di.Instantiator;
import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import org.junit.jupiter.api.BeforeEach;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

/**
 * Base para os testes das views de comunicação.
 * <p>
 * Complementa o ambiente Vaadin simulado de {@link CoreVaadinViewBase} com um
 * {@link I18NProvider} de identidade (a chave é a própria tradução), uma
 * {@link VaadinSession} associada à UI corrente e uma {@link ViewFactory}
 * totalmente simulada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public abstract class CommunicationViewTestSupport extends CoreVaadinViewBase {

  /** Provedor de tradução usado pelos componentes. */
  protected I18NProvider i18nProvider;

  /** Serviço Vaadin simulado. */
  protected VaadinService vaadinService;

  /** Sessão Vaadin associada à UI corrente. */
  protected VaadinSession vaadinSession;

  /** Fábrica de diálogos usada pelas views. */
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
  void setUpCommunicationEnvironment() {
    viewFactory = createViewFactory();
    // CoreViewTranslator implementa I18NProvider e Translator: devolve a chave
    // como tradução e permite o uso de getTranslator() pelas views.
    i18nProvider = new CoreViewTranslator();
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

    mockedVaadinService.when(VaadinService::getCurrent).thenReturn(vaadinService);

    vaadinSession = mock(VaadinSession.class);
    UI ui = UI.getCurrent();
    ui.getInternals().setSession(vaadinSession);
    lenient().when(UI.getCurrentOrThrow()).thenReturn(ui);
  }
}
