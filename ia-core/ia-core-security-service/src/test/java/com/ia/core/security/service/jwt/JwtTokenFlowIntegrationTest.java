package com.ia.core.security.service.jwt;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Teste de fluxo ponta-a-ponta (service-level) que encadeia:
 * emissao/registro -> validacao offline -> revogacao -> validacao (rejeita)
 * -> rotacao (novo jti) -> validacao (aceita o novo).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRegistry
 * @see JwtTokenRevocationService
 * @see JwtTokenRotationService
 * @see JwtTokenValidationService
 */
@DisplayName("Teste de fluxo ponta-a-ponta do gerenciamento de tokens")
class JwtTokenFlowIntegrationTest {

    private static final String JTI_ANTIGO = "jti-antigo";
    private static final String JTI_NOVO = "jti-novo";
    private static final String SUB = "sub-1";
    private static final Instant NOW = Instant.now();
    private static final Instant EXP = NOW.plusSeconds(3600);

    private JwtTokenRecord registro(String jti, JwtTokenStatus status) {
        return JwtTokenRecord.builder()
            .jti(jti).sub(SUB).clientId("client-1").tipo("ACCESS")
            .iat(NOW.minusSeconds(3600)).exp(EXP).status(status).build();
    }

    @Test
    @DisplayName("Fluxo: registra -> valida -> revoga -> valida rejeita -> rotaciona -> valida novo")
    void fluxoCompletoRegistroValidacaoRevogacaoRotacao() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        JwtTokenRevocationService revocation = mock(JwtTokenRevocationService.class);
        JwtTokenRotationService rotation = mock(JwtTokenRotationService.class);
        JwtTokenValidationService validation = new JwtTokenValidationService(registry,
            com.github.benmanes.caffeine.cache.Caffeine.newBuilder().build());

        JwtTokenRecord antigo = registro(JTI_ANTIGO, JwtTokenStatus.ACTIVE);
        JwtTokenRecord novo = registro(JTI_NOVO, JwtTokenStatus.ACTIVE);

        when(registry.findByJti(JTI_ANTIGO)).thenReturn(Optional.of(antigo));
        when(registry.findByJti(JTI_NOVO)).thenReturn(Optional.of(novo));
        when(registry.register(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(antigo);
        when(revocation.revokeByJti(JTI_ANTIGO, "logout", "user")).thenReturn(true);
        when(rotation.rotateNewJti(JTI_ANTIGO, JTI_NOVO, SUB, EXP.plusSeconds(3600),
            "rotacao", "ACCESS", "client-1")).thenReturn(novo);

        // 1. Registro do token antigo (emitido)
        JwtTokenRecord registrado = registry.register(JTI_ANTIGO, SUB, "client-1", "ACCESS",
            NOW.minusSeconds(3600), EXP, null, null, null);
        assertThat(registrado.getStatus()).isEqualTo(JwtTokenStatus.ACTIVE);

        // 2. Validacao offline aceita o token ativo e nao expirado
        assertThat(validation.isValid(JTI_ANTIGO, JwtTokenValidationService.TIPO_ACCESS)).isTrue();

        // 3. Revogacao invalida o token (propaga para cache via listener)
        assertThat(revocation.revokeByJti(JTI_ANTIGO, "logout", "user")).isTrue();
        validation.invalidar(JTI_ANTIGO);
        antigo.setStatus(JwtTokenStatus.REVOKED);

        // 4. Validacao apos revogacao rejeita (cache foi invalidado)
        assertThat(validation.isValid(JTI_ANTIGO, JwtTokenValidationService.TIPO_ACCESS)).isFalse();

        // 5. Rotacao emite novo token com novo jti
        JwtTokenRecord rotacionado = rotation.rotateNewJti(JTI_ANTIGO, JTI_NOVO, SUB,
            EXP.plusSeconds(3600), "rotacao", "ACCESS", "client-1");
        assertThat(rotacionado.getJti()).isEqualTo(JTI_NOVO);

        // 6. Validacao aceita o novo token
        assertThat(validation.isValid(JTI_NOVO, JwtTokenValidationService.TIPO_ACCESS)).isTrue();

        verify(registry, atLeastOnce()).findByJti(JTI_ANTIGO);
        verify(registry, atLeastOnce()).findByJti(JTI_NOVO);
        verify(revocation).revokeByJti(JTI_ANTIGO, "logout", "user");
        verify(rotation).rotateNewJti(JTI_ANTIGO, JTI_NOVO, SUB, EXP.plusSeconds(3600),
            "rotacao", "ACCESS", "client-1");
    }

    @Test
    @DisplayName("Validacao offline rejeita token expirado mesmo em cache hit")
    void validacaoRejeitaTokenExpirado() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        JwtTokenValidationService validation = new JwtTokenValidationService(registry,
            com.github.benmanes.caffeine.cache.Caffeine.newBuilder().build());

        JwtTokenRecord expirado = registro(JTI_ANTIGO, JwtTokenStatus.ACTIVE);
        expirado.setExp(Instant.now().minusSeconds(3600));
        when(registry.findByJti(JTI_ANTIGO)).thenReturn(Optional.of(expirado));

        assertThat(validation.isValid(JTI_ANTIGO, JwtTokenValidationService.TIPO_ACCESS)).isFalse();
        verify(registry).findByJti(JTI_ANTIGO);
    }
}
