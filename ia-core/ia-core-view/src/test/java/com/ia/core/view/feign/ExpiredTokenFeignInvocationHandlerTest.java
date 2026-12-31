package com.ia.core.view.feign;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.bind.annotation.PostMapping;

import com.vaadin.flow.component.UI;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes do handler Feign de token expirado.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ExpiredTokenFeignInvocationHandler")
class ExpiredTokenFeignInvocationHandlerTest {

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
    private TokenExpiredHandler tokenExpiredHandler;

    private InvocationHandler buildHandler(List<TokenExpiredHandler> handlers) {
        return new ExpiredTokenFeignInvocationHandler(delegate, handlers);
    }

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
    }

    @Test
    @DisplayName("Token expirado aciona logout e propaga a exceção")
    void tokenExpiradoAcionaLogout() throws Throwable {
        InvocationHandler handler = buildHandler(List.of(tokenExpiredHandler));
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
            .isSameAs(expired);

        verify(tokenExpiredHandler).handleTokenExpired();
    }

    @Test
    @DisplayName("Preserva a UI propagada pelo contexto de resiliência quando UI.getCurrent() é null")
    void preservaUIIpropagadaQuandoUICurrentEReanull() throws Throwable {
        UI ui = mock(UI.class);
        UIContextHolder.setCurrentUI(ui);
        UI.setCurrent(null);
        try {
            InvocationHandler handler = buildHandler(List.of());
            ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
            when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

            assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
                .isSameAs(expired);

            verifyNoInteractions(tokenExpiredHandler);
            assertThat(UIContextHolder.getCurrentUI()).isSameAs(ui);
        } finally {
            UIContextHolder.clear();
            UI.setCurrent(null);
        }
    }

    @Test
    @DisplayName("Restaura a UI anterior após preservar a UI corrente")
    void restauraUIPrevious() throws Throwable {
        UI current = mock(UI.class);
        UI previous = mock(UI.class);
        UIContextHolder.setCurrentUI(previous);
        UI.setCurrent(current);
        try {
            InvocationHandler handler = buildHandler(List.of());
            RuntimeException erro = new RuntimeException("erro qualquer");
            when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(erro);

            assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
                .isSameAs(erro);

            assertThat(UIContextHolder.getCurrentUI()).isSameAs(previous);
        } finally {
            UIContextHolder.clear();
            UI.setCurrent(null);
        }
    }

    @Test
    @DisplayName("Mensagem de token inválido aciona logout e propaga a exceção")
    void tokenInvalidoAcionaLogout() throws Throwable {
        InvocationHandler handler = buildHandler(List.of(tokenExpiredHandler));
        RuntimeException invalid = new RuntimeException("invalid token");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(invalid);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
            .isSameAs(invalid);

        verify(tokenExpiredHandler).handleTokenExpired();
    }

    @Test
    @DisplayName("Outro erro não aciona logout")
    void outroErroNaoAcionaLogout() throws Throwable {
        InvocationHandler handler = buildHandler(List.of());
        RuntimeException erro = new RuntimeException("erro qualquer");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(erro);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
            .isSameAs(erro);

        verifyNoInteractions(tokenExpiredHandler);
    }

    @Test
    @DisplayName("Erro no handler de logout mantém a exceção original")
    void erroNoHandlerMantemExcecaoOriginal() throws Throwable {
        InvocationHandler handler = buildHandler(List.of(tokenExpiredHandler));
        doThrow(new IllegalStateException("falha no logout"))
            .when(tokenExpiredHandler).handleTokenExpired();
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
            .isSameAs(expired);

        verify(tokenExpiredHandler).handleTokenExpired();
    }

    @Test
    @DisplayName("Sem handler disponível propaga a exceção original")
    void semHandlerPropagaOriginal() throws Throwable {
        InvocationHandler handler = buildHandler(List.of());
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
            .isSameAs(expired);

        verifyNoInteractions(tokenExpiredHandler);
    }

    @Test
    @DisplayName("Vários handlers são acionados sem NoUniqueBeanDefinitionException")
    void variosHandlersSaoAcionadosSemExcecao() throws Throwable {
        TokenExpiredHandler outro = mock(TokenExpiredHandler.class);
        InvocationHandler handler = buildHandler(List.of(tokenExpiredHandler, outro));
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
            .isSameAs(expired);

        verify(tokenExpiredHandler).handleTokenExpired();
        verify(outro).handleTokenExpired();
    }

    @Test
    @DisplayName("Falha de um handler não impede os demais nem altera a exceção original")
    void falhaDeUmHandlerNaoImpedeOsDemais() throws Throwable {
        TokenExpiredHandler quebrado = mock(TokenExpiredHandler.class);
        doThrow(new IllegalStateException("falha")).when(quebrado).handleTokenExpired();
        InvocationHandler handler = buildHandler(List.of(tokenExpiredHandler, quebrado));
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
            .isSameAs(expired);

        verify(tokenExpiredHandler).handleTokenExpired();
        verify(quebrado).handleTokenExpired();
    }

    @Test
    @DisplayName("Não intercepta endpoints de autenticação")
    void naoInterceptaEndpointsDeAutenticacao() throws Throwable {
        InvocationHandler handler = buildHandler(List.of(tokenExpiredHandler));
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

        verifyNoInteractions(tokenExpiredHandler);
        verify(delegate, times(3)).invoke(any(), any(), any());
    }
}
