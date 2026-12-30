package com.ia.core.security.service.authentication;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.authentication.event.TokenIssuedEvent;
import com.ia.core.security.service.authentication.event.TokenIssuedEventListener;
import com.ia.core.security.service.authentication.event.TokenIssuedEventPublisher;
import com.ia.core.security.service.config.SecurityConfigurationProvider;
import com.ia.core.security.service.config.SecurityProperties;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import com.ia.core.security.service.jwt.JwtTokenValidationService;
import com.ia.core.security.service.model.authentication.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes de rejeição cruzada entre tokens {@code ACCESS} e {@code REFRESH}
 * usando {@link JwtCoreManager} e {@link JwtTokenValidationService} reais.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("JwtCoreManager - rejeição cruzada de tipos de token")
class JwtTokenTypeRejectionTest {

    private static final byte[] KEY_BYTES = new byte[32];
    private static final String SECRET;

    static {
        for (int i = 0; i < KEY_BYTES.length; i++) {
            KEY_BYTES[i] = (byte) (i + 1);
        }
        SECRET = Base64.getEncoder().encodeToString(KEY_BYTES);
    }

    private InMemoryRegistry registry;
    private JwtTokenValidationService validationService;
    private JwtCoreManager manager;

    @BeforeEach
    void setUp() {
        registry = new InMemoryRegistry();
        validationService = new JwtTokenValidationService(
            registry, Caffeine.newBuilder().build());
        TokenIssuedEventPublisher publisher =
            new TokenIssuedEventPublisher(event -> {
                if (event instanceof TokenIssuedEvent tokenEvent) {
                    new TokenIssuedEventListener(registry).handle(tokenEvent);
                }
            });
        SecurityProperties properties = new SecurityProperties();
        properties.getJwt().setSecret(SECRET);
        properties.getJwt().setExpiration(3_600_000L);
        properties.getJwt().setRefreshExpiration(86_400_000L);
        SecurityConfigurationProvider provider = mock(SecurityConfigurationProvider.class);
        when(provider.getSecurityProperties()).thenReturn(properties);
        manager = new JwtCoreManager(provider, publisher, validationService);
    }

    private String access() {
        return manager.generateToken("usuario", "Nome", 3_600_000L, List.of("ADMIN"));
    }

    private String refresh() {
        return manager.generateRefreshToken("usuario", "Nome", 86_400_000L);
    }

    @Test
    @DisplayName("Access token é aceito como ACCESS e rejeitado como REFRESH")
    void accessTokenRejeitadoComoRefresh() {
        String token = access();

        assertThat(manager.validateToken(token)).isTrue();
        assertThat(manager.validateRefreshToken(token)).isFalse();
    }

    @Test
    @DisplayName("Refresh token é aceito como REFRESH e rejeitado como ACCESS")
    void refreshTokenRejeitadoComoAccess() {
        String token = refresh();

        assertThat(manager.validateRefreshToken(token)).isTrue();
        assertThat(manager.validateToken(token)).isFalse();
    }

    @Test
    @DisplayName("Revogação invalida token mesmo com cache positivo")
    void revogacaoInvalidaCachePositivo() {
        String token = access();
        assertThat(manager.validateToken(token)).isTrue();

        String jti = JwtUtil.extractClaim(token, JwtUtil.buildSecretKey(SECRET),
            JwtUtil.CLAIM_JTI_KEY, String.class);
        registry.updateStatus(jti, JwtTokenStatus.REVOKED);

        assertThat(manager.validateToken(token)).isFalse();
    }

    @Test
    @DisplayName("Exp persistido no passado invalida token com assinatura válida")
    void expPersistidoNoPassadoInvalidaToken() {
        String token = access();
        String jti = JwtUtil.extractClaim(token, JwtUtil.buildSecretKey(SECRET),
            JwtUtil.CLAIM_JTI_KEY, String.class);
        JwtTokenRecord record = registry.findByJti(jti).orElseThrow();
        record.setExp(Instant.now().minusSeconds(60));
        registry.updateExpiration(jti, record.getExp());

        assertThat(manager.validateToken(token)).isFalse();
    }

    /**
     * Registro em memória para os testes de tipo.
     */
    static class InMemoryRegistry implements JwtTokenRegistry {

        private final Map<String, JwtTokenRecord> byJti = new HashMap<>();
        private final AtomicLong ids = new AtomicLong(1);

        @Override
        public JwtTokenRecord register(String jti, String sub, String clientId, String tipo,
                                       Instant issuedAt, Instant expiresAt, String scopes,
                                       String tokenHash, String metadata) {
            JwtTokenRecord record = JwtTokenRecord.builder()
                .jti(jti)
                .sub(sub)
                .clientId(clientId)
                .tipo(tipo)
                .iat(issuedAt)
                .exp(expiresAt)
                .scopes(scopes)
                .tokenHash(tokenHash)
                .metadata(metadata)
                .status(JwtTokenStatus.ACTIVE)
                .build();
            record.setId(ids.getAndIncrement());
            byJti.put(jti, record);
            return record;
        }

        @Override
        public Optional<JwtTokenRecord> findByJti(String jti) {
            return Optional.ofNullable(byJti.get(jti));
        }

        @Override
        public List<JwtTokenRecord> findBySub(String sub) {
            return byJti.values().stream().filter(r -> sub.equals(r.getSub())).toList();
        }

        @Override
        public boolean revokeByJti(String jti, String reason, String by) {
            JwtTokenRecord record = byJti.get(jti);
            if (record == null || record.getStatus() != JwtTokenStatus.ACTIVE) {
                return false;
            }
            record.setStatus(JwtTokenStatus.REVOKED);
            record.setRevokedAt(Instant.now());
            record.setRevokedReason(reason);
            record.setRevokedBy(by);
            return true;
        }

        @Override
        public int revokeBySub(String sub, String reason, String by) {
            return (int) byJti.values().stream()
                .filter(r -> sub.equals(r.getSub()) && r.getStatus() == JwtTokenStatus.ACTIVE)
                .filter(r -> revokeByJti(r.getJti(), reason, by))
                .count();
        }

        @Override
        public int revokeByClientId(String clientId, String reason, String by) {
            return (int) byJti.values().stream()
                .filter(r -> clientId.equals(r.getClientId()) && r.getStatus() == JwtTokenStatus.ACTIVE)
                .filter(r -> revokeByJti(r.getJti(), reason, by))
                .count();
        }

        @Override
        public int revokeByScope(String scope, String reason, String by) {
            return (int) byJti.values().stream()
                .filter(r -> r.getScopes() != null && r.getScopes().contains(scope)
                    && r.getStatus() == JwtTokenStatus.ACTIVE)
                .filter(r -> revokeByJti(r.getJti(), reason, by))
                .count();
        }

        @Override
        public boolean updateStatus(String jti, JwtTokenStatus status) {
            JwtTokenRecord record = byJti.get(jti);
            if (record == null) {
                return false;
            }
            record.setStatus(status);
            return true;
        }

        @Override
        public int expireTokensBefore(Instant before) {
            return (int) byJti.values().stream()
                .filter(r -> r.getStatus() == JwtTokenStatus.ACTIVE
                    && r.getExp() != null && r.getExp().isBefore(before))
                .map(r -> {
                    r.setStatus(JwtTokenStatus.EXPIRED);
                    return r;
                })
                .count();
        }

        @Override
        public boolean updateExpiration(String jti, Instant newExp) {
            JwtTokenRecord record = byJti.get(jti);
            if (record == null) {
                return false;
            }
            record.setExp(newExp);
            return true;
        }
    }
}
