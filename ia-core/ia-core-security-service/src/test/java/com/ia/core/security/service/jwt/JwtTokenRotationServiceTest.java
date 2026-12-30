package com.ia.core.security.service.jwt;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.authentication.event.TokenRotatedEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para JwtTokenRotationService")
class JwtTokenRotationServiceTest {

    private static final String JTI = "jti-orig";
    private static final String NEW_JTI = "jti-novo";
    private static final String SUB = "sub-1";
    private static final Instant NOW = Instant.now();
    private static final Instant IAT = NOW.minusSeconds(3600);
    private static final Instant FUTURE = NOW.plusSeconds(300);

    private JwtTokenRecord registro(String jti, Instant exp, JwtTokenStatus status) {
        return JwtTokenRecord.builder()
            .jti(jti).sub(SUB).clientId("client-1").tipo("ACCESS")
            .iat(IAT).exp(exp).status(status).build();
    }

    @Test
    @DisplayName("rotateSameJti estende a expiracao quando dentro do limite")
    void rotateSameJtiEstendeDentroDoLimite() {
        JwtTokenRecord ativo = registro(JTI, FUTURE, JwtTokenStatus.ACTIVE);
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(ativo));

        JwtTokenRotationService service =
            new JwtTokenRotationService(registry, mock(ApplicationEventPublisher.class), 10_000);

        Instant novoExp = NOW.plusSeconds(7200);
        service.rotateSameJti(JTI, novoExp);

        verify(registry).updateExpiration(JTI, novoExp);
    }

    @Test
    @DisplayName("rotateSameJti limita a expiracao a iat + maxExtensionMinutes")
    void rotateSameJtiLimitaPorMaxExtension() {
        JwtTokenRecord ativo = registro(JTI, FUTURE, JwtTokenStatus.ACTIVE);
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(ativo));

        JwtTokenRotationService service =
            new JwtTokenRotationService(registry, mock(ApplicationEventPublisher.class), 60);

        Instant novoExp = NOW.plusSeconds(7200);
        service.rotateSameJti(JTI, novoExp);

        Instant maxEsperado = IAT.plusSeconds(3600);
        verify(registry).updateExpiration(eq(JTI), argThat((Instant exp) ->
            exp.isBefore(maxEsperado.plusSeconds(1)) && exp.isAfter(maxEsperado.minusSeconds(1))));
    }

    @Test
    @DisplayName("rotateSameJti rejeita nova expiracao nao posterior")
    void rotateSameJtiRejeitaExpNaoPosterior() {
        JwtTokenRecord ativo = registro(JTI, FUTURE, JwtTokenStatus.ACTIVE);
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(ativo));
        JwtTokenRotationService service =
            new JwtTokenRotationService(registry, mock(ApplicationEventPublisher.class), 60);

        assertThatThrownBy(() -> service.rotateSameJti(JTI, IAT.minusSeconds(100)))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("rotateSameJti rejeita token nao ativo")
    void rotateSameJtiRejeitaNaoAtivo() {
        JwtTokenRecord revogado = registro(JTI, FUTURE, JwtTokenStatus.REVOKED);
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(revogado));
        JwtTokenRotationService service =
            new JwtTokenRotationService(registry, mock(ApplicationEventPublisher.class), 60);

        assertThatThrownBy(() -> service.rotateSameJti(JTI, FUTURE))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("rotateNewJti revoga o antigo, cria o novo e publica evento")
    void rotateNewJtiRevogaAntigoECriaNovo() {
        JwtTokenRecord antigo = registro(JTI, NOW.minusSeconds(100), JwtTokenStatus.ACTIVE);
        JwtTokenRecord novo = registro(NEW_JTI, NOW.plusSeconds(3600), JwtTokenStatus.ACTIVE);
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.of(antigo));
        when(registry.revokeByJti(eq(JTI), eq("rotacao"), eq("rotation"))).thenReturn(true);
        when(registry.register(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(novo);

        JwtTokenRotationService service = new JwtTokenRotationService(registry, publisher);

        JwtTokenRecord resultado = service.rotateNewJti(
            JTI, NEW_JTI, SUB, NOW.plusSeconds(3600), "rotacao", "ACCESS", "client-1");

        assertThat(resultado).isEqualTo(novo);
        verify(registry).revokeByJti(JTI, "rotacao", "rotation");
        verify(publisher).publishEvent(any(TokenRotatedEvent.class));
    }

    @Test
    @DisplayName("rotateNewJti com antigo inexistente ainda emite o novo e o evento")
    void rotateNewJtiAntigoInexistente() {
        JwtTokenRecord novo = registro(NEW_JTI, NOW.plusSeconds(3600), JwtTokenStatus.ACTIVE);
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.empty());
        when(registry.revokeByJti(eq(JTI), any(), any())).thenReturn(false);
        when(registry.register(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(novo);

        JwtTokenRotationService service = new JwtTokenRotationService(registry, publisher);

        JwtTokenRecord resultado = service.rotateNewJti(
            JTI, NEW_JTI, SUB, NOW.plusSeconds(3600), "rotacao", "ACCESS", null);

        assertThat(resultado).isEqualTo(novo);
        verify(publisher).publishEvent(any(TokenRotatedEvent.class));
    }
}
