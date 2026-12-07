package com.ia.core.security.view.login;

import com.ia.core.security.service.model.login.LoginTranslator;
import com.vaadin.flow.router.AccessDeniedException;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.RouteAccessDeniedError;
import com.vaadin.flow.server.HttpStatusCode;
import com.vaadin.flow.server.VaadinService;

/**
 * Rota para acesso negado.
 *
 * @author Israel Araújo
 */
public class CustomAccessDeniedError
  extends RouteAccessDeniedError {
  /** Serial UID */
  private static final long serialVersionUID = 2183590324210168518L;

  @Override
  public int setErrorParameter(BeforeEnterEvent event,
                                ErrorParameter<AccessDeniedException> parameter) {
    String mensagem = obterTraducao();
    getElement().setText(mensagem);
    return HttpStatusCode.UNAUTHORIZED.getCode();
  }

  private String obterTraducao() {
    try {
      var service = VaadinService.getCurrent();
      if (service != null) {
        var instantiator = service.getInstantiator();
        if (instantiator != null) {
          var i18nProvider = instantiator.getI18NProvider();
          if (i18nProvider != null) {
            return i18nProvider.getTranslation(
                LoginTranslator.ERROR.ACCESS_DENIED, java.util.Locale.getDefault());
          }
        }
      }
    } catch (Exception e) {
      // Ignorar e usar fallback
    }
    return "Acesso não autorizado";
  }
}
