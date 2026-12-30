package com.ia.core.security.view.config;

import com.ia.core.view.feign.ExpiredTokenFeignInvocationHandlerFactory;
import com.ia.core.view.feign.RefreshTokenHandler;
import com.ia.core.view.feign.TokenExpiredHandler;
import feign.Contract;
import feign.Feign;
import feign.codec.Decoder;
import feign.codec.Encoder;
import feign.codec.ErrorDecoder;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Testes da configuração Feign padrão do módulo de segurança.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("SecurityFeignConfig")
class SecurityFeignConfigTest {

    @SuppressWarnings("unchecked")
    private ObjectProvider<RefreshTokenHandler> refreshProvider() {
        return mock(ObjectProvider.class);
    }

    private List<TokenExpiredHandler> expiredProvider() {
        return List.of(mock(TokenExpiredHandler.class));
    }

    @Test
    @DisplayName("Registra encoder, decoder, errorDecoder e contract como beans")
    void registraBeansPadrao() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            SecurityFeignConfig config =
                new SecurityFeignConfig(refreshProvider(), expiredProvider());
            context.registerBean(SecurityFeignConfig.class, () -> config);
            context.refresh();

            assertThat(context.getBean(Encoder.class)).isNotNull();
            assertThat(context.getBean(Decoder.class)).isNotNull();
            assertThat(context.getBean(ErrorDecoder.class)).isNotNull();
            assertThat(context.getBean(Contract.class)).isNotNull();
        }
    }

    @Test
    @DisplayName("feignBuilder é prototype e liga os handlers de refresh/token expirado")
    void feignBuilderPrototypeComHandlers() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            SecurityFeignConfig config =
                new SecurityFeignConfig(refreshProvider(), expiredProvider());
            context.registerBean(SecurityFeignConfig.class, () -> config);
            context.refresh();

            Feign.Builder first = context.getBean(Feign.Builder.class);
            Feign.Builder second = context.getBean(Feign.Builder.class);

            assertThat(first).isNotSameAs(second);
            assertThat(context.getBeanFactory()
                .getBeanDefinition("feignBuilder").getScope()).isEqualTo("prototype");
            assertThat(readField(first, "invocationHandlerFactory"))
                .isInstanceOf(ExpiredTokenFeignInvocationHandlerFactory.class);
        }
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
}
