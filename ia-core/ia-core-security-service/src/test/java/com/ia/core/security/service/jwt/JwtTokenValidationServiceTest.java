package com.ia.core.security.service.jwt;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Cache;
import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para JwtTokenValidationService")
class JwtTokenValidationServiceTest {

    private static final String JTI = "jti-abc";
    private static final Instant FUTURE = Instant.now().plusSeconds(3600);
    private static final Instant PAST = Instant.now().minusSeconds(3600);

    @Test
    @DisplayName("Hit de cache: registro ativo e não expirado é válido")
    void hitCacheAtivoNaoExpirado() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        cache.put(JTI, record(FUTURE, JwtTokenStatus.ACTIVE));

        boolean valido = service.isValid(JTI);

        assertThat(valido).isTrue();
        verifyNoInteractions(registry);
    }

    @Test
    @DisplayName("Miss de cache: fallback ao banco popula o cache")
    void missCacheFallbackBancoPopulaCache() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(record(FUTURE, JwtTokenStatus.ACTIVE)));

        boolean valido = service.isValid(JTI);

        assertThat(valido).isTrue();
        verify(registry).findByJti(JTI);
        assertThat(cache.getIfPresent(JTI)).isNotNull();
    }

    @Test
    @DisplayName("Token revogado não é válido")
    void tokenRevogadoInvalido() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(record(FUTURE, JwtTokenStatus.REVOKED)));

        assertThat(service.isValid(JTI)).isFalse();
    }

    @Test
    @DisplayName("Token expirado não é válido")
    void tokenExpiradoInvalido() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(record(PAST, JwtTokenStatus.ACTIVE)));

        assertThat(service.isValid(JTI)).isFalse();
    }

    @Test
    @DisplayName("Jti nulo ou em branco não é válido")
    void jtiNuloOuEmBrancoInvalido() {
        JwtTokenValidationService service = new JwtTokenValidationService(mock(JwtTokenRegistry.class), Caffeine.newBuilder().build());

        assertThat(service.isValid(null)).isFalse();
        assertThat(service.isValid("")).isFalse();
        assertThat(service.isValid("   ")).isFalse();
    }

    @Test
    @DisplayName("Invalidar remove do cache")
    void invalidarRemoveDoCache() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        cache.put(JTI, record(FUTURE, JwtTokenStatus.ACTIVE));

        service.invalidar(JTI);

        assertThat(cache.getIfPresent(JTI)).isNull();
    }

    @Test
    @DisplayName("Hit de cache e muito rapido (ordem de microssegundos)")
    void hitDeCacheEMuitoRapido() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        cache.put(JTI, record(FUTURE, JwtTokenStatus.ACTIVE));

        int repeticoes = 10_000;
        long inicio = System.nanoTime();
        for (int i = 0; i < repeticoes; i++) {
            service.isValid(JTI);
        }
        long duracaoMs = (System.nanoTime() - inicio) / 1_000_000;
        double mediaNs = (duracaoMs * 1_000_000.0) / repeticoes;

        // Hit de cache deve ser da ordem de microssegundos (muito abaixo de 1 ms)
        assertThat(mediaNs).isLessThan(5_000.0);
        // Nenhuma consulta ao banco durante hits de cache
        verifyNoInteractions(registry);
    }

    @Test
    @DisplayName("Propagacao de revogacao e inferior a 1s")
    void propagacaoDeRevogacaoEAbaixoDeUmSegundo() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        cache.put(JTI, record(FUTURE, JwtTokenStatus.ACTIVE));

        long inicio = System.nanoTime();
        service.invalidar(JTI);
        boolean aindaNoCache = cache.getIfPresent(JTI) == null;
        long duracaoMs = (System.nanoTime() - inicio) / 1_000_000;

        assertThat(aindaNoCache).isTrue();
        assertThat(duracaoMs).isLessThan(1000);
    }

    private static JwtTokenRecord record(Instant exp, JwtTokenStatus status) {
        return JwtTokenRecord.builder()
            .jti(JTI)
            .sub("user-1")
            .exp(exp)
            .status(status)
            .build();
    }
}
