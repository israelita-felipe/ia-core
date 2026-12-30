package com.ia.core.view.config.feign;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.view.feign.ExpiredTokenFeignInvocationHandlerFactory;
import com.ia.core.view.feign.RefreshTokenFeignInvocationHandlerFactory;
import com.ia.core.view.feign.RefreshTokenHandler;
import com.ia.core.view.feign.TokenExpiredHandler;
import feign.Feign;
import feign.Headers;
import feign.Request;
import feign.RequestLine;
import feign.Response;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.ObjectProvider;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de configuração do Feign.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("FeignConfig")
class FeignConfigTest {

    interface TestClient {
        @RequestLine("GET /items")
        String fetch();
    }

    private static class TestConfig extends FeignConfig {
        private final ObjectProvider<RefreshTokenHandler> refreshProvider;
        private final List<TokenExpiredHandler> expiredProvider;

        TestConfig(ObjectProvider<RefreshTokenHandler> refreshProvider,
                   List<TokenExpiredHandler> expiredProvider) {
            this.refreshProvider = refreshProvider;
            this.expiredProvider = expiredProvider;
        }

        @Override
        protected ObjectProvider<RefreshTokenHandler> refreshTokenHandlerProvider() {
            return refreshProvider;
        }

        @Override
        protected List<TokenExpiredHandler> tokenExpiredHandlerProvider() {
            return expiredProvider;
        }
    }

    @SuppressWarnings("unchecked")
    private ObjectProvider<RefreshTokenHandler> refreshProvider(RefreshTokenHandler handler) {
        ObjectProvider<RefreshTokenHandler> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(handler);
        return provider;
    }

    private List<TokenExpiredHandler> expiredProvider(TokenExpiredHandler handler) {
        return List.of(handler);
    }

    private Object readField(Object target, String name) {
        try {
            var field = feign.BaseBuilder.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    @DisplayName("Sem providers o builder não configura handlers de autenticação")
    void semProvidersSemHandlers() {
        TestConfig config = new TestConfig(null, null);

        Feign.Builder builder = config.feignBuilder();

        assertThat(readField(builder, "invocationHandlerFactory"))
            .isInstanceOf(feign.InvocationHandlerFactory.Default.class);
    }

    @Test
    @DisplayName("Com providers liga refresh por dentro e token expirado por fora")
    void comProvidersLigaHandlersNaOrdemCorreta() {
        RefreshTokenHandler refreshHandler = mock(RefreshTokenHandler.class);
        TokenExpiredHandler expiredHandler = mock(TokenExpiredHandler.class);
        TestConfig config = new TestConfig(
            refreshProvider(refreshHandler), expiredProvider(expiredHandler));

        Feign.Builder builder = config.feignBuilder();

        Object factory = readField(builder, "invocationHandlerFactory");
        assertThat(factory).isInstanceOf(ExpiredTokenFeignInvocationHandlerFactory.class);
        Object nested = readFieldField(factory, "delegate");
        assertThat(nested).isInstanceOf(RefreshTokenFeignInvocationHandlerFactory.class);
        assertThat(readFieldField(nested, "delegate"))
            .isInstanceOf(feign.InvocationHandlerFactory.Default.class);
    }

    private Object readFieldField(Object target, String name) {
        try {
            var field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    @DisplayName("Builder configurado executa refresh real e retenta a chamada original")
    void builderExecutaRefreshERetenta() {
        RefreshTokenHandler refreshHandler = mock(RefreshTokenHandler.class);
        when(refreshHandler.isAuthenticated()).thenReturn(true);
        when(refreshHandler.hasRefreshToken()).thenReturn(true);
        when(refreshHandler.getRefreshToken()).thenReturn("refresh-real");
        TokenExpiredHandler expiredHandler = mock(TokenExpiredHandler.class);
        TestConfig config = new TestConfig(
            refreshProvider(refreshHandler), expiredProvider(expiredHandler));

        AtomicInteger calls = new AtomicInteger();
        Feign.Builder builder = config.feignBuilder();
        builder.client((request, options) -> {
            if (calls.getAndIncrement() == 0) {
                throw new ExpiredJwtException(null, null, "expired");
            }
            return Response.builder()
                .status(200)
                .reason("OK")
                .headers(Map.<String, Collection<String>>of())
                .request(request)
                .body("ok", StandardCharsets.UTF_8)
                .build();
        });
        builder.decoder((response, type) -> "ok");
        TestClient client = builder.target(TestClient.class, "http://localhost");

        String result = client.fetch();

        assertThat(result).isEqualTo("ok");
        assertThat(calls.get()).isEqualTo(2);
        verify(refreshHandler).refreshAccessToken(argThat(
            request -> "refresh-real".equals(request.getRefreshToken())));
        Mockito.verifyNoInteractions(expiredHandler);
    }
}
