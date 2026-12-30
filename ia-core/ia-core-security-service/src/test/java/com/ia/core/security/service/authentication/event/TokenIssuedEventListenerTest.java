package com.ia.core.security.service.authentication.event;

import com.ia.core.security.service.jwt.JwtTokenRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para TokenIssuedEventListener")
class TokenIssuedEventListenerTest {

    @Test
    @DisplayName("Deve chamar registry.register com os campos do TokenIssuedEvent")
    void deveChamarRegistryRegisterComCamposDoEvento() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        TokenIssuedEventListener listener = new TokenIssuedEventListener(registry);

        Instant issuedAt = Instant.parse("2026-12-29T10:00:00Z");
        Instant expiresAt = Instant.parse("2026-12-29T11:00:00Z");

        TokenIssuedEvent evento = new TokenIssuedEvent(
            this, "jti-abc", "user-1", TokenIssuedEvent.TokenType.ACCESS, issuedAt, expiresAt);

        listener.handle(evento);

        ArgumentCaptor<String> jtiCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> subCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> tipoCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Instant> issuedAtCaptor = ArgumentCaptor.forClass(Instant.class);
        ArgumentCaptor<Instant> expiresAtCaptor = ArgumentCaptor.forClass(Instant.class);

        verify(registry, times(1)).register(
            jtiCaptor.capture(), subCaptor.capture(), isNull(), tipoCaptor.capture(),
            issuedAtCaptor.capture(), expiresAtCaptor.capture(), isNull(), isNull(), isNull());

        assertThat(jtiCaptor.getValue()).isEqualTo("jti-abc");
        assertThat(subCaptor.getValue()).isEqualTo("user-1");
        assertThat(tipoCaptor.getValue()).isEqualTo("ACCESS");
        assertThat(issuedAtCaptor.getValue()).isEqualTo(issuedAt);
        assertThat(expiresAtCaptor.getValue()).isEqualTo(expiresAt);
    }

    @Test
    @DisplayName("Deve converter tipo nulo para null no registro")
    void deveConverterTipoNulo() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        TokenIssuedEventListener listener = new TokenIssuedEventListener(registry);

        TokenIssuedEvent evento = new TokenIssuedEvent(
            this, "jti-abc", "user-1", null, Instant.now(), Instant.now());

        listener.handle(evento);

        verify(registry, times(1)).register(
            eq("jti-abc"), eq("user-1"), isNull(), isNull(), any(), any(), isNull(), isNull(), isNull());
    }
}
