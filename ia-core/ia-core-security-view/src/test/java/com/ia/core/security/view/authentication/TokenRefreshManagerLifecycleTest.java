package com.ia.core.security.view.authentication;

import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.ia.core.service.translator.Translator;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de ciclo de vida de {@link TokenRefreshManager}: timer recriável,
 * refresh proativo no threshold, concorrência sob lock e logout automático.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TokenRefreshManager - ciclo de vida e logout automático")
class TokenRefreshManagerLifecycleTest extends SecurityViewTestSupport {

    @Mock
    private ObjectProvider<AuthenticationDetails> provider;

    @Mock
    private AuthenticationDetails details;

    @Mock
    private Translator translator;

    @AfterEach
    void tearDownContext() {
        SecurityContextHolder.clearContext();
    }

    private String tokenExpiringIn(long offsetMillis) {
        Date now = new Date();
        return Jwts.builder().subject("u").issuedAt(now)
            .expiration(new Date(now.getTime() + offsetMillis))
            .signWith(JwtUtil.getSigningKey()).compact();
    }

    private Object timerField(TokenRefreshManager manager) {
        try {
            var field = TokenRefreshManager.class.getDeclaredField("refreshTimer");
            field.setAccessible(true);
            return field.get(manager);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    @DisplayName("startProactiveRefresh inicia o timer e é idempotente")
    void startProativoIniciaTimerEIdempotente() {
        when(provider.getIfAvailable()).thenReturn(details);
        when(details.hasRefreshToken()).thenReturn(true);
        TokenRefreshManager manager = new TokenRefreshManager(provider, translator);
        try {
            manager.startProactiveRefresh();
            Object primeiro = timerField(manager);
            assertThat(primeiro).isNotNull();

            manager.startProactiveRefresh();

            assertThat(timerField(manager)).isSameAs(primeiro);
        } finally {
            manager.stopProactiveRefresh();
        }
    }

    @Test
    @DisplayName("Timer é recriado após logout e novo login sem IllegalStateException")
    void timerRecreadoAposLogout() {
        when(provider.getIfAvailable()).thenReturn(details);
        when(details.hasRefreshToken()).thenReturn(true);
        TokenRefreshManager manager = new TokenRefreshManager(provider, translator);
        try {
            manager.startProactiveRefresh();
            Object primeiro = timerField(manager);

            manager.stopProactiveRefresh();
            assertThat(timerField(manager)).isNull();

            manager.startProactiveRefresh();

            Object segundo = timerField(manager);
            assertThat(segundo).isNotNull().isNotSameAs(primeiro);
        } finally {
            manager.stopProactiveRefresh();
        }
    }

    @Test
    @DisplayName("Verificação periódica renova token dentro do threshold")
    void verificacaoRenovaDentroDoThreshold() {
        String token = tokenExpiringIn(2 * 60 * 1000L);
        when(provider.getIfAvailable()).thenReturn(details);
        when(details.isAuthenticated()).thenReturn(true);
        when(details.getToken()).thenReturn(token);
        TokenRefreshManager manager = new TokenRefreshManager(provider, translator);

        manager.runScheduledRefresh();

        verify(details).refreshAccessToken();
        assertThat(manager.getAccessTokenExpirationMillis())
            .isEqualTo(JwtUtil.extractExpiration(token, JwtUtil.getSigningKey()));
    }

    @Test
    @DisplayName("Verificação periódica não renova token fora do threshold")
    void verificacaoNaoRenovaForaDoThreshold() {
        String token = tokenExpiringIn(60 * 60 * 1000L);
        when(provider.getIfAvailable()).thenReturn(details);
        when(details.isAuthenticated()).thenReturn(true);
        when(details.getToken()).thenReturn(token);
        TokenRefreshManager manager = new TokenRefreshManager(provider, translator);

        manager.runScheduledRefresh();

        verify(details, never()).refreshAccessToken();
        assertThat(manager.getAccessTokenExpirationMillis()).isEqualTo(-1);
    }

    @Test
    @DisplayName("Falha no refresh proativo aciona logout automático limpo")
    void falhaNoProativoAcionaLogout() {
        String token = tokenExpiringIn(2 * 60 * 1000L);
        when(provider.getIfAvailable()).thenReturn(details);
        when(details.isAuthenticated()).thenReturn(true);
        when(details.getToken()).thenReturn(token);
        doThrow(new IllegalStateException("refresh falhou"))
            .when(details).refreshAccessToken();
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated("u", null, java.util.List.of()));
        TokenRefreshManager manager = new TokenRefreshManager(provider, translator);

        manager.runScheduledRefresh();

        verify(details).clearAuthentication();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Falha no refresh reativo aciona logout automático limpo")
    void falhaNoReativoAcionaLogout() {
        when(provider.getIfAvailable()).thenReturn(details);
        when(details.hasRefreshToken()).thenReturn(true);
        doThrow(new IllegalStateException("refresh falhou"))
            .when(details).refreshAccessToken();
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated("u", null, java.util.List.of()));
        TokenRefreshManager manager = new TokenRefreshManager(provider, translator);

        assertThat(manager.tryReactiveRefresh()).isFalse();

        verify(details).clearAuthentication();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Logout sem UI não lança exceção e limpa o SecurityContext")
    void logoutSemUiNaoLancaExcecao() {
        when(provider.getIfAvailable()).thenReturn(details);
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated("u", null, java.util.List.of()));
        TokenRefreshManager manager = new TokenRefreshManager(provider, translator);

        manager.handleRefreshFailure(null, "Sessão expirada");

        verify(details).clearAuthentication();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(manager.getAccessTokenExpirationMillis()).isEqualTo(-1);
    }

    @Test
    @DisplayName("Logout sem AuthenticationDetails ainda limpa o SecurityContext")
    void logoutSemDetalhesLimpaContexto() {
        when(provider.getIfAvailable()).thenReturn(null);
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated("u", null, java.util.List.of()));
        TokenRefreshManager manager = new TokenRefreshManager(provider, null);

        manager.handleRefreshFailure(null, null);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Requisições concorrentes de refresh executam apenas uma renovação sob lock")
    void refreshConcorrenteExecutaUmaRenovacao() throws Exception {
        when(provider.getIfAvailable()).thenReturn(details);
        when(details.hasRefreshToken()).thenReturn(true);
        CountDownLatch entrou = new CountDownLatch(1);
        CountDownLatch liberar = new CountDownLatch(1);
        doAnswer(invocation -> {
            entrou.countDown();
            try {
                liberar.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return null;
        }).when(details).refreshAccessToken();
        TokenRefreshManager manager = new TokenRefreshManager(provider, translator);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> primeira = executor.submit(manager::tryReactiveRefresh);
            assertThat(entrou.await(5, TimeUnit.SECONDS)).isTrue();
            Future<Boolean> segunda = executor.submit(manager::tryReactiveRefresh);
            Thread.sleep(100);
            assertThat(segunda.isDone()).isFalse();

            liberar.countDown();

            assertThat(primeira.get(5, TimeUnit.SECONDS)).isTrue();
            assertThat(segunda.get(5, TimeUnit.SECONDS)).isTrue();
            verify(details, times(1)).refreshAccessToken();
        } finally {
            executor.shutdownNow();
        }
    }
}
