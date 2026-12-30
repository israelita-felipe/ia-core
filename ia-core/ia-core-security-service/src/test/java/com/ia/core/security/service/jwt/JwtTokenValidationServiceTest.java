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
    @DisplayName("Hit de cache: registro ativo e não expirado é revalidado no repositório")
    void hitCacheAtivoNaoExpirado() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenRecord ativo = record(FUTURE, JwtTokenStatus.ACTIVE);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(ativo));
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        cache.put(JTI, ativo);

        boolean valido = service.isValid(JTI, JwtTokenValidationService.TIPO_ACCESS);

        assertThat(valido).isTrue();
        verify(registry).findByJti(JTI);
    }

    @Test
    @DisplayName("Cache positivo não deve aceitar token cujo registro persistido expirou")
    void cachePositivoComRegistroPersistidoExpiradoInvalido() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(record(PAST, JwtTokenStatus.ACTIVE)));
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        cache.put(JTI, record(FUTURE, JwtTokenStatus.ACTIVE));

        assertThat(service.isValid(JTI, JwtTokenValidationService.TIPO_ACCESS)).isFalse();
        assertThat(cache.getIfPresent(JTI)).isNull();
    }

    @Test
    @DisplayName("Token de tipo divergente não é válido")
    void tokenTipoDivergenteInvalido() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenRecord refresh = JwtTokenRecord.builder()
            .jti(JTI).sub("user-1").tipo(JwtTokenValidationService.TIPO_REFRESH)
            .exp(FUTURE).status(JwtTokenStatus.ACTIVE).build();
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(refresh));
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);

        assertThat(service.isValid(JTI, JwtTokenValidationService.TIPO_ACCESS)).isFalse();
        assertThat(service.isValid(JTI, JwtTokenValidationService.TIPO_REFRESH)).isTrue();
    }

    @Test
    @DisplayName("Miss de cache: fallback ao banco popula o cache")
    void missCacheFallbackBancoPopulaCache() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(record(FUTURE, JwtTokenStatus.ACTIVE)));

        boolean valido = service.isValid(JTI, JwtTokenValidationService.TIPO_ACCESS);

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

        assertThat(service.isValid(JTI, JwtTokenValidationService.TIPO_ACCESS)).isFalse();
    }

    @Test
    @DisplayName("Token expirado não é válido")
    void tokenExpiradoInvalido() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(record(PAST, JwtTokenStatus.ACTIVE)));

        assertThat(service.isValid(JTI, JwtTokenValidationService.TIPO_ACCESS)).isFalse();
    }

    @Test
    @DisplayName("Jti nulo ou em branco não é válido")
    void jtiNuloOuEmBrancoInvalido() {
        JwtTokenValidationService service = new JwtTokenValidationService(mock(JwtTokenRegistry.class), Caffeine.newBuilder().build());

        assertThat(service.isValid(null, JwtTokenValidationService.TIPO_ACCESS)).isFalse();
        assertThat(service.isValid("", JwtTokenValidationService.TIPO_ACCESS)).isFalse();
        assertThat(service.isValid("   ", JwtTokenValidationService.TIPO_ACCESS)).isFalse();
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
    @DisplayName("Revalidacao de cache consulta o registro e atualiza o cache")
    void revalidacaoDeCacheAtualizaOCache() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        Cache<String, JwtTokenRecord> cache = Caffeine.newBuilder().build();
        JwtTokenRecord ativo = record(FUTURE, JwtTokenStatus.ACTIVE);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(ativo));
        JwtTokenValidationService service = new JwtTokenValidationService(registry, cache);
        cache.put(JTI, ativo);

        assertThat(service.isValid(JTI, JwtTokenValidationService.TIPO_ACCESS)).isTrue();
        verify(registry, times(1)).findByJti(JTI);
        assertThat(cache.getIfPresent(JTI)).isNotNull();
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
            .tipo(JwtTokenValidationService.TIPO_ACCESS)
            .exp(exp)
            .status(status)
            .build();
    }
}
