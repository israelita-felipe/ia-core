package com.ia.core.security.service.authentication.event;

import com.ia.core.security.service.jwt.JwtTokenRegistry;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Listener que persiste o registro de {@link com.ia.core.security.model.jwt.JwtTokenRecord}
 * sempre que um {@link TokenIssuedEvent} é publicado.
 * <p>
 * O listener é síncrono e executa na mesma transação de escrita da emissão do
 * token: o registro é gravado antes do retorno do login/refresh e é revertido
 * junto com a transação em caso de falha de persistência.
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
     * Persiste o registro do token emitido na mesma transação da emissão.
     *
     * @param evento evento de token emitido
     */
    @EventListener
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
