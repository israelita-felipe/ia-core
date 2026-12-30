package com.ia.core.security.service.authentication.event;

import java.time.Instant;

/**
 * Evento de domínio emitido quando um token JWT (access ou refresh) é gerado e
 * registrado com sucesso.
 * <p>
 * Publicado após o commit da transação de emissão ({@code
 * TransactionalEventListener / TransactionSynchronization}) para que consumidores
 * (ex.: {@code JwtTokenRegistryService}) persistam o registro do token somente
 * quando a emissão estiver confirmada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see TokenIssuedEventPublisher
 * @see JwtTokenRegistry
 */
public class TokenIssuedEvent extends org.springframework.context.ApplicationEvent {

    private static final long serialVersionUID = 1L;

    /**
     * JWT ID (claim "jti") do token emitido.
     */
    private final String jti;

    /**
     * Subject (claim "sub") do token emitido.
     */
    private final String sub;

    /**
     * Tipo do token ({@code ACCESS} ou {@code REFRESH}).
     */
    private final TokenType tipo;

    /**
     * Instante de emissão (claim "iat").
     */
    private final Instant issuedAt;

    /**
     * Instante de expiração (claim "exp").
     */
    private final Instant expiresAt;

    /**
     * Constrói o evento com os metadados do token emitido.
     *
     * @param source     origem do evento (normalmente o serviço de emissão)
     * @param jti        JWT ID do token
     * @param sub        subject do token
     * @param tipo       tipo do token
     * @param issuedAt   instante de emissão
     * @param expiresAt  instante de expiração
     */
    public TokenIssuedEvent(Object source, String jti, String sub, TokenType tipo,
                            Instant issuedAt, Instant expiresAt) {
        super(source);
        this.jti = jti;
        this.sub = sub;
        this.tipo = tipo;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
    }

    public String getJti() {
        return jti;
    }

    public String getSub() {
        return sub;
    }

    public TokenType getTipo() {
        return tipo;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    @Override
    public String toString() {
        return String.format("TokenIssuedEvent[jti=%s, sub=%s, tipo=%s, issuedAt=%s, expiresAt=%s]",
            jti, sub, tipo, issuedAt, expiresAt);
    }

    /**
     * Tipo de token JWT.
     */
    public enum TokenType {
        ACCESS,
        REFRESH
    }
}
