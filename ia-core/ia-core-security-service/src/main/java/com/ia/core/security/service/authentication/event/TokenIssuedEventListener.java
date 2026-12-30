package com.ia.core.security.service.authentication.event;

import com.ia.core.security.service.jwt.JwtTokenRegistry;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;

/**
 * Listener que persiste o registro de {@link JwtTokenRecord} sempre que um
 * {@link TokenIssuedEvent} é publicado.
 * <p>
 * A publicação ocorre via {@link TransactionalEventListener}, de modo que o
 * registro só é gravado após o commit da transação de emissão do token. Isso
 * garante consistência: sem commit, sem registro; sem registro, não há o que
 * revogar ou validar offline.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see TokenIssuedEvent
 * @see JwtTokenRegistry
 */
@Component
public class TokenIssuedEventListener {

    private final JwtTokenRegistry registry;

    public TokenIssuedEventListener(JwtTokenRegistry registry) {
        this.registry = registry;
    }

    /**
     * Persiste o registro do token emitido após o commit da transação.
     *
     * @param evento evento de token emitido
     */
    @TransactionalEventListener
    public void handle(TokenIssuedEvent evento) {
        registry.register(
            evento.getJti(),
            evento.getSub(),
            null, // clientId não é carregado pelo evento no MVP (OQ-JWT-011)
            evento.getTipo() != null ? evento.getTipo().name() : null,
            evento.getIssuedAt() != null ? evento.getIssuedAt() : Instant.now(),
            evento.getExpiresAt(),
            null, // scopes não carregados pelo evento no MVP
            null, // tokenHash não carregado pelo evento no MVP (OQ-JWT-009)
            null  // metadata não carregada pelo evento no MVP
        );
    }
}
