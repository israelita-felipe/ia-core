package com.ia.core.security.service.jwt;

import com.ia.core.security.service.authentication.event.TokenRevokedEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para JwtTokenRevocationService")
class JwtTokenRevocationServiceTest {

    @Test
    @DisplayName("Deve revogar token ativo por jti e publicar evento")
    void deveRevogarPorJtiEPublicarEvento() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        JwtTokenRevocationService service = new JwtTokenRevocationService(registry, publisher);

        when(registry.revokeByJti("jti-1", "motivo", "admin")).thenReturn(true);

        boolean resultado = service.revokeByJti("jti-1", "motivo", "admin");

        assertThat(resultado).isTrue();
        verify(registry).revokeByJti("jti-1", "motivo", "admin");
        ArgumentCaptor<TokenRevokedEvent> captor = ArgumentCaptor.forClass(TokenRevokedEvent.class);
        verify(publisher).publishEvent(captor.capture());
        assertThat(captor.getValue().getJti()).isEqualTo("jti-1");
        assertThat(captor.getValue().getReason()).isEqualTo("motivo");
        assertThat(captor.getValue().getRevokedBy()).isEqualTo("admin");
    }

    @Test
    @DisplayName("Deve retornar false e não publicar evento quando jti não revogado")
    void deveRetornarFalsoESemEventoQuandoNaoRevogado() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        JwtTokenRevocationService service = new JwtTokenRevocationService(registry, publisher);

        when(registry.revokeByJti("inexistente", "motivo", "admin")).thenReturn(false);

        assertThat(service.revokeByJti("inexistente", "motivo", "admin")).isFalse();
        verify(publisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Deve revogar por sub, retornar quantidade e publicar evento de lote")
    void deveRevogarPorEPublicarEventoLote() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        JwtTokenRevocationService service = new JwtTokenRevocationService(registry, publisher);

        when(registry.revokeBySub("user-1", "logout", "admin")).thenReturn(3);

        int resultado = service.revokeBySub("user-1", "logout", "admin");

        assertThat(resultado).isEqualTo(3);
        verify(registry).revokeBySub("user-1", "logout", "admin");
        ArgumentCaptor<TokenRevokedEvent> captor = ArgumentCaptor.forClass(TokenRevokedEvent.class);
        verify(publisher).publishEvent(captor.capture());
        assertThat(captor.getValue().getSub()).isEqualTo("user-1");
        assertThat(captor.getValue().getJti()).isNull();
    }

    @Test
    @DisplayName("Não deve publicar evento de lote quando nada foi revogado")
    void naoPublicarEventoLoteQuandoNadaRevogado() {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        JwtTokenRevocationService service = new JwtTokenRevocationService(registry, publisher);

        when(registry.revokeBySub("user-1", "logout", "admin")).thenReturn(0);

        assertThat(service.revokeBySub("user-1", "logout", "admin")).isEqualTo(0);
        verify(publisher, never()).publishEvent(any());
    }
}
