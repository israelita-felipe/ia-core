package com.ia.core.security.view.login;

import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.vaadin.flow.di.Instantiator;
import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.router.AccessDeniedException;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.server.HttpStatusCode;
import com.vaadin.flow.server.VaadinService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link CustomAccessDeniedError}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("CustomAccessDeniedError")
class CustomAccessDeniedErrorTest extends SecurityViewTestSupport {

  @Test
  @DisplayName("traduz a mensagem quando há provedor de i18n")
  void deveTraduzirMensagem() {
    Instantiator instantiator = mock(Instantiator.class);
    I18NProvider provider = mock(I18NProvider.class);
    when(instantiator.getI18NProvider()).thenReturn(provider);
    when(vaadinService.getInstantiator()).thenReturn(instantiator);
    when(provider.getTranslation(org.mockito.ArgumentMatchers.anyString(),
        org.mockito.ArgumentMatchers.any(Locale.class),
        org.mockito.ArgumentMatchers.any(Object[].class))).thenReturn("Acesso negado traduzido");
    CustomAccessDeniedError error = new CustomAccessDeniedError();

    int code = error.setErrorParameter(mock(BeforeEnterEvent.class),
        new ErrorParameter<>(AccessDeniedException.class, new AccessDeniedException()));

    assertThat(code).isEqualTo(HttpStatusCode.UNAUTHORIZED.getCode());
    assertThat(error.getElement().getText()).isEqualTo("Acesso negado traduzido");
  }

  @Test
  @DisplayName("usa mensagem padrão quando não há serviço Vaadin")
  void deveUsarMensagemPadrao() {
    mockedVaadinService.when(VaadinService::getCurrent).thenReturn(null);
    CustomAccessDeniedError error = new CustomAccessDeniedError();

    int code = error.setErrorParameter(mock(BeforeEnterEvent.class),
        new ErrorParameter<>(AccessDeniedException.class, new AccessDeniedException()));

    assertThat(code).isEqualTo(HttpStatusCode.UNAUTHORIZED.getCode());
    assertThat(error.getElement().getText()).isEqualTo("Acesso não autorizado");
  }

  @Test
  @DisplayName("usa mensagem padrão quando o instantiator não tem i18n")
  void deveUsarMensagemPadraoSemI18n() {
    Instantiator instantiator = mock(Instantiator.class);
    when(instantiator.getI18NProvider()).thenReturn(null);
    when(vaadinService.getInstantiator()).thenReturn(instantiator);
    CustomAccessDeniedError error = new CustomAccessDeniedError();

    error.setErrorParameter(mock(BeforeEnterEvent.class),
        new ErrorParameter<>(AccessDeniedException.class, new AccessDeniedException()));

    assertThat(error.getElement().getText()).isEqualTo("Acesso não autorizado");
  }
}
