package com.ia.core.security.view.util;

import com.ia.core.security.view.authentication.AuthenticationDetails;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.page.Page;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do fallback de logout de {@link SecurityUtils}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("SecurityUtils - fallback")
class SecurityUtilsFallbackTest extends SecurityViewTestSupport {

  @Test
  @DisplayName("usa o SecurityContextLogoutHandler quando não há AuthenticationDetails corrente")
  void deveUsarFallbackDoSpringSecurity() {
    AuthenticationDetails.setCurrent(null);
    VaadinServletRequest servletRequest = mock(VaadinServletRequest.class);
    HttpServletRequest httpRequest = mock(HttpServletRequest.class);
    HttpSession session = mock(HttpSession.class);
    when(servletRequest.getHttpServletRequest()).thenReturn(httpRequest);
    when(httpRequest.getSession(false)).thenReturn(session);
    com.vaadin.flow.internal.CurrentInstance.set(
        com.vaadin.flow.server.VaadinRequest.class, servletRequest);
    UI ui = UI.getCurrent();
    Page page = mock(Page.class);
    ui.getPage();
    SecurityContextHolder.getContext().setAuthentication(
        new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
            "u", null, java.util.List.of()));

    SecurityUtils.logout(ui);

    verify(session).invalidate();
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    com.vaadin.flow.internal.CurrentInstance.set(
        com.vaadin.flow.server.VaadinRequest.class, null);
  }

  @Test
  @DisplayName("não falha quando não há autenticação corrente")
  void deveTolerarAusenciaDeAutenticacao() {
    AuthenticationDetails.setCurrent(null);
    com.vaadin.flow.internal.CurrentInstance.set(
        com.vaadin.flow.server.VaadinRequest.class, null);

    assertThatNoException().isThrownBy(() -> SecurityUtils.logout(UI.getCurrent()));
  }
}
