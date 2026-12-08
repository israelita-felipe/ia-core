package com.ia.core.security.view.util;

import com.ia.core.security.view.authentication.AuthenticationDetails;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinServletRequest;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

/**
 * Classe utilitária para operações com security.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a SecurityUtils
 * dentro do sistema.
 *
 * @since 1.0
 */
public class SecurityUtils {

  /**
   * Realiza o logout limpo e atualiza a página atual.
   * <p>
   * Limpa todo o estado de autenticação (SecurityContext, HttpSession,
   * AuthenticationDetails, TokenRefreshManager) e recarrega a página.
   *
   * @param ui {@link UI} de origem
   */
  public static void logout(UI ui) {
    try {
      logout();
    } finally {
      if (ui != null && ui.getPage() != null) {
        ui.getPage().reload();
      }
    }
  }

  /**
   * Realiza o logout limpo.
   * <p>
   * Limpa o SecurityContextHolder, invalida a HttpSession, limpa o
   * AuthenticationDetails.authentication e para o TokenRefreshManager.
   */
  protected static void logout() {
    AuthenticationDetails details = AuthenticationDetails.getCurrent();
    if (details != null) {
      details.clearAuthentication();
    } else {
      // Fallback: usar SecurityContextLogoutHandler se não houver AuthenticationDetails
      VaadinServletRequest currentRequest = VaadinServletRequest.getCurrent();
      if (currentRequest != null) {
        SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();
        logoutHandler
            .logout(currentRequest.getHttpServletRequest(),
                    null, null);
      }
    }
  }

}
