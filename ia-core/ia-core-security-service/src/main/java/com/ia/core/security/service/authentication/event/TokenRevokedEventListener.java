package com.ia.core.security.service.authentication.event;

import com.ia.core.security.service.jwt.JwtTokenValidationService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Listener que reage a eventos de revogação de token ({@link TokenRevokedEvent}).
 * <p>
 * Invalida proativamente o cache de validação offline para que a revogação seja
 * propagada imediatamente, e registra a auditoria LGPD da revogação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see TokenRevokedEvent
 * @see JwtTokenValidationService#invalidar(String)
 */
@Component
public class TokenRevokedEventListener {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TokenRevokedEventListener.class);

    private final JwtTokenValidationService validationService;

    public TokenRevokedEventListener(JwtTokenValidationService validationService) {
        this.validationService = validationService;
    }

    /**
     * Invalida o cache do token revogado e grava a auditoria LGPD.
     *
     * @param evento evento de revogação
     */
    @EventListener
    public void handle(TokenRevokedEvent evento) {
        if (evento.getJti() != null) {
            validationService.invalidar(evento.getJti());
        }
        log.info(
            "TOKEN_REVOKED jti={} sub={} tipo={} reason={} revokedBy={} revokedAt={}",
            evento.getJti(), evento.getSub(), evento.getTipo(), evento.getReason(),
            evento.getRevokedBy(), evento.getRevokedAt() != null ? evento.getRevokedAt() : Instant.now());
    }
}
