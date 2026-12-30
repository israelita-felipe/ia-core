package com.ia.core.view.feign;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import feign.InvocationHandlerFactory;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.PostMapping;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes do handler Feign de refresh automático de token.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RefreshTokenFeignInvocationHandler")
class RefreshTokenFeignInvocationHandlerTest {

    interface TestClient {
        @PostMapping("/items")
        String normal(String value);

        @PostMapping("/refresh")
        String renew(String value);

        @PostMapping("/authenticate")
        String authenticate(String value);

        @PostMapping("/firstuser")
        String createFirstUser(String value);
    }

    @Mock
    private InvocationHandler delegate;

    @Mock
    private ObjectProvider<RefreshTokenHandler> provider;

    @Mock
    private RefreshTokenHandler refreshTokenHandler;

    private RefreshTokenFeignInvocationHandler handler;
    private Method normalMethod;
    private Method renewMethod;
    private Method authenticateMethod;
    private Method createFirstUserMethod;

    @BeforeEach
    void setUp() throws Exception {
        normalMethod = TestClient.class.getMethod("normal", String.class);
        renewMethod = TestClient.class.getMethod("renew", String.class);
        authenticateMethod = TestClient.class.getMethod("authenticate", String.class);
        createFirstUserMethod = TestClient.class.getMethod("createFirstUser", String.class);
        handler = new RefreshTokenFeignInvocationHandler(delegate, provider);
    }

    private void allowRefresh() {
        when(provider.getIfAvailable()).thenReturn(refreshTokenHandler);
        when(refreshTokenHandler.isAuthenticated()).thenReturn(true);
        when(refreshTokenHandler.hasRefreshToken()).thenReturn(true);
        when(refreshTokenHandler.getRefreshToken()).thenReturn("refresh-real");
    }

    @Test
    @DisplayName("Em token expirado realiza refresh com o refresh token real e retenta uma vez")
    void refreshComTokenRealERetentativaUnica() throws Throwable {
        allowRefresh();
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any()))
            .thenThrow(expired)
            .thenReturn("ok");

        Object result = handler.invoke(null, normalMethod, new Object[]{"arg"});

        assertThat(result).isEqualTo("ok");
        verify(refreshTokenHandler).refreshAccessToken(new AuthenticationRequest("refresh-real"));
        verify(delegate, times(2)).invoke(any(), eq(normalMethod), any());
    }

    @Test
    @DisplayName("Em token inválido realiza refresh e retenta")
    void tokenInvalidoRealizaRefresh() throws Throwable {
        allowRefresh();
        when(delegate.invoke(any(), eq(normalMethod), any()))
            .thenThrow(new RuntimeException("invalid token"))
            .thenReturn("ok");

        Object result = handler.invoke(null, normalMethod, new Object[]{"arg"});

        assertThat(result).isEqualTo("ok");
        verify(refreshTokenHandler).refreshAccessToken(new AuthenticationRequest("refresh-real"));
        verify(delegate, times(2)).invoke(any(), eq(normalMethod), any());
    }

    @Test
    @DisplayName("Se a retentativa também expira propaga sem retentar novamente")
    void retentativaUnica() throws Throwable {
        allowRefresh();
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"arg"}))
            .isInstanceOf(ExpiredJwtException.class);

        verify(refreshTokenHandler, times(1)).refreshAccessToken(any());
        verify(delegate, times(2)).invoke(any(), eq(normalMethod), any());
    }

    @Test
    @DisplayName("Se o refresh falha propaga a exceção original sem retentar")
    void falhaNoRefreshPropagaOriginal() throws Throwable {
        allowRefresh();
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);
        doThrow(new IllegalStateException("refresh falhou"))
            .when(refreshTokenHandler).refreshAccessToken(any());

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"arg"}))
            .isSameAs(expired);

        verify(delegate, times(1)).invoke(any(), eq(normalMethod), any());
    }

    @Test
    @DisplayName("Sem refresh token disponível propaga a exceção original")
    void semRefreshTokenPropagaOriginal() throws Throwable {
        when(provider.getIfAvailable()).thenReturn(refreshTokenHandler);
        when(refreshTokenHandler.isAuthenticated()).thenReturn(false);
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"arg"}))
            .isSameAs(expired);

        verify(refreshTokenHandler, never()).refreshAccessToken(any());
    }

    @Test
    @DisplayName("Refresh token vazio propaga a exceção original")
    void refreshTokenVazioPropagaOriginal() throws Throwable {
        when(provider.getIfAvailable()).thenReturn(refreshTokenHandler);
        when(refreshTokenHandler.isAuthenticated()).thenReturn(true);
        when(refreshTokenHandler.hasRefreshToken()).thenReturn(true);
        when(refreshTokenHandler.getRefreshToken()).thenReturn(" ");
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"arg"}))
            .isSameAs(expired);

        verify(refreshTokenHandler, never()).refreshAccessToken(any());
    }

    @Test
    @DisplayName("Não intercepta /refresh, /authenticate e /firstuser")
    void naoInterceptaEndpointsDeAutenticacao() throws Throwable {
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(renewMethod), any())).thenThrow(expired);
        when(delegate.invoke(any(), eq(authenticateMethod), any())).thenThrow(expired);
        when(delegate.invoke(any(), eq(createFirstUserMethod), any())).thenThrow(expired);

        assertThatThrownBy(() -> handler.invoke(null, renewMethod, new Object[]{"x"}))
            .isInstanceOf(ExpiredJwtException.class);
        assertThatThrownBy(() -> handler.invoke(null, authenticateMethod, new Object[]{"x"}))
            .isInstanceOf(ExpiredJwtException.class);
        assertThatThrownBy(() -> handler.invoke(null, createFirstUserMethod, new Object[]{"x"}))
            .isInstanceOf(ExpiredJwtException.class);

        verifyNoInteractions(refreshTokenHandler);
    }

    @Test
    @DisplayName("Guarda anti-reentrância impede novo refresh durante o refresh")
    void guardaAntiReentrancia() throws Throwable {
        allowRefresh();
        Object[] args = {"arg"};
        AtomicReference<Object> nestedResult = new AtomicReference<>();
        AtomicReference<RefreshTokenFeignInvocationHandler> self = new AtomicReference<>(handler);

        org.mockito.Mockito.when(delegate.invoke(any(), eq(normalMethod), any()))
            .thenThrow(new ExpiredJwtException(null, null, "expired"))
            .thenReturn("inner-ok")
            .thenReturn("outer-ok");
        org.mockito.Mockito.doAnswer(invocation -> {
            nestedResult.set(self.get().invoke(null, normalMethod, args));
            return null;
        }).when(refreshTokenHandler).refreshAccessToken(any());

        Object result = handler.invoke(null, normalMethod, args);

        assertThat(result).isEqualTo("outer-ok");
        assertThat(nestedResult.get()).isEqualTo("inner-ok");
        verify(refreshTokenHandler, times(1)).refreshAccessToken(any());
        verify(delegate, times(3)).invoke(any(), eq(normalMethod), any());
    }
}
