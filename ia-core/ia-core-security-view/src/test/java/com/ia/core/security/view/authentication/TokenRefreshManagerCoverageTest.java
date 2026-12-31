package com.ia.core.security.view.authentication;

import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.ia.core.service.translator.Translator;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.page.Page;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import java.util.Date;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes complementares de {@link TokenRefreshManager}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TokenRefreshManager - monitoramento")
class TokenRefreshManagerCoverageTest extends SecurityViewTestSupport {

  @Mock
  private ObjectProvider<AuthenticationDetails> provider;

  @Mock
  private AuthenticationDetails details;

  @Mock
  private Translator translator;

  private TokenRefreshManager manager() {
    return new TokenRefreshManager(provider, translator);
  }

  private String expiringToken(long offsetMillis) {
    Date now = new Date();
    return Jwts.builder().subject("u").issuedAt(now)
        .expiration(new Date(now.getTime() + offsetMillis))
        .signWith(JwtUtil.getSigningKey()).compact();
  }

  @Test
  @DisplayName("não inicia o monitoramento sem refresh token")
  void naoDeveIniciarSemRefreshToken() {
    when(provider.getIfAvailable()).thenReturn(details);
    when(details.hasRefreshToken()).thenReturn(false);
    TokenRefreshManager manager = manager();

    manager.startProactiveRefresh();

    verify(details, never()).refreshAccessToken();
  }

  @Test
  @DisplayName("não inicia o monitoramento sem detalhes de autenticação")
  void naoDeveIniciarSemDetalhes() {
    when(provider.getIfAvailable()).thenReturn(null);
    TokenRefreshManager manager = manager();

    manager.startProactiveRefresh();

    assertThat(manager.getAccessTokenExpirationMillis()).isEqualTo(-1);
  }

  @Test
  @DisplayName("refresh reativo retorna false sem refresh token")
  void refreshReativoSemToken() {
    when(provider.getIfAvailable()).thenReturn(details);
    when(details.hasRefreshToken()).thenReturn(false);

    assertThat(manager().tryReactiveRefresh()).isFalse();
  }

  @Test
  @DisplayName("refresh reativo retorna true quando renova")
  void refreshReativoComSucesso() {
    when(provider.getIfAvailable()).thenReturn(details);
    when(details.hasRefreshToken()).thenReturn(true);
    when(details.getToken()).thenReturn(expiringToken(60000));

    assertThat(manager().tryReactiveRefresh()).isTrue();
    verify(details).refreshAccessToken();
  }

  @Test
  @DisplayName("refresh reativo retorna false quando a renovação falha")
  void refreshReativoComFalha() {
    when(provider.getIfAvailable()).thenReturn(details);
    when(details.hasRefreshToken()).thenReturn(true);
    doThrow(new IllegalStateException("falha")).when(details).refreshAccessToken();

    assertThat(manager().tryReactiveRefresh()).isFalse();
  }

  @Test
  @DisplayName("trata a falha de refresh notificando a UI")
  void deveTratarFalhaComUi() {
    UI ui = org.mockito.Mockito.mock(UI.class);
    Page page = org.mockito.Mockito.mock(Page.class);
    when(ui.getPage()).thenReturn(page);
    when(provider.getIfAvailable()).thenReturn(details);
    TokenRefreshManager manager = manager();

    manager.handleRefreshFailure(ui, "Sessão expirada");

    verify(page).setLocation("/login");
    assertThat(manager.getAccessTokenExpirationMillis()).isEqualTo(-1);
  }

  @Test
  @DisplayName("falhas repetidas continuam limpando o estado e redirecionando")
  void falhasRepetidasLimpaEstado() {
    UI ui = org.mockito.Mockito.mock(UI.class);
    Page page = org.mockito.Mockito.mock(Page.class);
    when(ui.getPage()).thenReturn(page);
    when(provider.getIfAvailable()).thenReturn(details);

    TokenRefreshManager manager = manager();

    manager.handleRefreshFailure(ui, "Sessão expirada");
    manager.handleRefreshFailure(ui, "Sessão expirada");

    verify(page, times(2)).setLocation("/login");
    verify(details, times(2)).clearAuthentication();
    assertThat(manager.getAccessTokenExpirationMillis()).isEqualTo(-1);
  }

  @Test
  @DisplayName("redireciona para o login mesmo quando a UI não tem sessão")
  void redirecionaSemSessao() {
    UI ui = org.mockito.Mockito.mock(UI.class);
    Page page = org.mockito.Mockito.mock(Page.class);
    when(ui.getPage()).thenReturn(page);
    when(provider.getIfAvailable()).thenReturn(details);

    TokenRefreshManager manager = manager();

    assertThatCode(() -> manager.handleRefreshFailure(ui, "Sessão expirada"))
        .doesNotThrowAnyException();
    verify(page).setLocation("/login");
  }

  @Test
  @DisplayName("trata a falha de refresh traduzindo a mensagem")
  void deveTraduzirMensagemDeFalha() {
    UI ui = org.mockito.Mockito.mock(UI.class);
    Page page = org.mockito.Mockito.mock(Page.class);
    when(ui.getPage()).thenReturn(page);
    when(translator.getTranslation(anyString(), any(Locale.class)))
        .thenReturn("traduzida");
    TokenRefreshManager manager = manager();

    manager.handleRefreshFailure(ui, null);

    verify(page).setLocation("/login");
  }

  @Test
  @DisplayName("trata a falha de refresh sem UI e sem tradutor")
  void deveTratarFalhaSemUi() {
    TokenRefreshManager manager = new TokenRefreshManager(provider, null);

    manager.handleRefreshFailure(null, null);

    assertThat(manager.getAccessTokenExpirationMillis()).isEqualTo(-1);
  }

  @Test
  @DisplayName("limpa os tokens e o monitoramento")
  void deveLimparTokens() {
    TokenRefreshManager manager = manager();

    manager.clearTokens();

    assertThat(manager.getAccessTokenExpirationMillis()).isEqualTo(-1);
  }
}
