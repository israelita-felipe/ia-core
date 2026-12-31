package com.ia.core.security.view.authentication;

import com.ia.core.service.translator.Translator;
import com.ia.core.view.feign.ExpiredTokenFeignInvocationHandler;
import com.ia.core.view.feign.TokenExpiredHandler;
import com.ia.core.view.feign.UIContextHolder;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.Command;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Teste de integração de deslogon: quando o handler Feign recebe uma
 * {@link io.jsonwebtoken.ExpiredJwtException} e não foi possível fazer refresh,
 * ele aciona o {@link SecurityTokenExpiredHandler}, que em seguida executa o
 * {@link TokenRefreshManager#handleRefreshFailure(UI, String)} — limpando a
 * autenticação da view (SecurityContext, HttpSession e timer) e propagando a
 * exceção original para que a camada superior trate o erro 401/403.
 * <p>
 * Valida o Cenário 9 do {@code TC-JWT-001}: ao receber exceção de token expirado,
 * a view desloga após receber exceção de token expirado.
 *
 * @see ExpiredTokenFeignInvocationHandler
 * @see SecurityTokenExpiredHandler
 * @see TokenRefreshManager
 * @see AuthenticationDetails#clearAuthentication()
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ExpiredTokenFeignInvocationHandler - deslogon após exceção de token expirado")
class ExpiredTokenFeignInvocationHandlerDeslogonTest {

    interface TestClient {
        @PostMapping("/items")
        String normal(String value);
    }

    @Mock
    private InvocationHandler delegate;

    @Mock
    private AuthenticationDetails details;

    private ObjectProvider<AuthenticationDetails> provider;

    private static ObjectProvider<TokenRefreshManager> managerProvider(TokenRefreshManager manager) {
        ObjectProvider<TokenRefreshManager> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(manager);
        return provider;
    }
    private TokenRefreshManager tokenRefreshManager;
    private Method normalMethod;

    @BeforeEach
    void setUp() throws Exception {
        normalMethod = TestClient.class.getMethod("normal", String.class);
        provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(details);
        tokenRefreshManager = new TokenRefreshManager(provider, mock(Translator.class));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        UI.setCurrent(null);
    }

    @Test
    @DisplayName("Após exceção de token expirado, o handler aciona o logout da view e propaga a exceção")
    void aposExcecaoTokenExpiradoAcionaLogoutDaViewESeguraExcecao() throws Throwable {
        UI ui = mock(UI.class);
        UI.setCurrent(ui);
        TokenExpiredHandler securityHandler = new SecurityTokenExpiredHandler(managerProvider(tokenRefreshManager));

        InvocationHandler handler =
            new ExpiredTokenFeignInvocationHandler(delegate, List.of(securityHandler));
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

        // A exceção original é propagada (a view trata o erro 401/403).
        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
            .isSameAs(expired);

        // O SecurityTokenExpiredHandler acionou o TokenRefreshManager.handleRefreshFailure,
        // que executa o logout automático limpo da view:
        // - AuthenticationDetails.clearAuthentication() (limpa SecurityContext, HttpSession, tokens, timer)
        verify(details).clearAuthentication();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Com UI propagada via UIContextHolder e UI.getCurrent() null, ainda desloga")
    void comUiPropagadaDeslogaSemUiCurrent() throws Throwable {
        UI ui = mock(UI.class);
        UI.setCurrent(null);
        UIContextHolder.setCurrentUI(ui);
        doAnswer(invocation -> {
            ((Command) invocation.getArgument(0)).execute();
            return null;
        }).when(ui).access(any(Command.class));

        try {
            TokenExpiredHandler securityHandler = new SecurityTokenExpiredHandler(managerProvider(tokenRefreshManager));
            InvocationHandler handler =
                new ExpiredTokenFeignInvocationHandler(delegate, List.of(securityHandler));
            ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
            when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

            assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
                .isSameAs(expired);

            verify(details).clearAuthentication();
            assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        } finally {
            UIContextHolder.clear();
            UI.setCurrent(null);
        }
    }

    @Test
    @DisplayName("Sem UI, o logout também desloga a view sem lançar exceção")
    void semUiTambemDeslogaSemLancarExcecao() throws Throwable {
        TokenExpiredHandler securityHandler = new SecurityTokenExpiredHandler(managerProvider(tokenRefreshManager));

        InvocationHandler handler =
            new ExpiredTokenFeignInvocationHandler(delegate, List.of(securityHandler));
        ExpiredJwtException expired = new ExpiredJwtException(null, null, "expired");
        when(delegate.invoke(any(), eq(normalMethod), any())).thenThrow(expired);

        assertThatThrownBy(() -> handler.invoke(null, normalMethod, new Object[]{"x"}))
            .isSameAs(expired);

        verify(details).clearAuthentication();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
