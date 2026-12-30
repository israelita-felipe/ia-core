package com.ia.core.security.service.authentication.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Publicador de eventos {@link TokenIssuedEvent}.
 * <p>
 * Encapsula a publicação de eventos de emissão de token via Spring
 * {@link ApplicationEventPublisher}. Os consumidores (ex. listener de
 * registro de token) reagem de forma desacoplada, podendo ser configurados com
 * {@code @TransactionalEventListener} para executar somente após o commit da
 * transação de emissão.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see TokenIssuedEvent
 * @see ApplicationEventPublisher
 */
@Component
public class TokenIssuedEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public TokenIssuedEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * Publica um evento de token emitido, se o publisher estiver disponível.
     *
     * @param source     origem do evento (normalmente o serviço de emissão)
     * @param jti        JWT ID do token emitido
     * @param sub        subject do token emitido
     * @param tipo       tipo do token ({@code ACCESS} ou {@code REFRESH})
     * @param issuedAt   instante de emissão (claim "iat")
     * @param expiresAt  instante de expiração (claim "exp")
     */
    public void publish(Object source, String jti, String sub, TokenIssuedEvent.TokenType tipo,
                        Instant issuedAt, Instant expiresAt) {
        if (eventPublisher != null) {
            eventPublisher.publishEvent(new TokenIssuedEvent(source, jti, sub, tipo, issuedAt, expiresAt));
        }
    }
}
