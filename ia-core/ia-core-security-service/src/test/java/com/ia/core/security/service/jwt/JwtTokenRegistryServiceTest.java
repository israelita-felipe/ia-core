package com.ia.core.security.service.jwt;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.jwt.port.JwtTokenRecordRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes unitários para JwtTokenRegistryService")
class JwtTokenRegistryServiceTest {

    private static final String JTI = "jti-123";
    private static final String SUB = "user-1";
    private static final Instant NOW = Instant.parse("2026-12-29T10:00:00Z");
    private static final Instant LATER = Instant.parse("2026-12-29T11:00:00Z");

    @Mock
    private JwtTokenRecordRepositoryPort repository;

    @InjectMocks
    private JwtTokenRegistryService service;

    @Test
    @DisplayName("Deve persistir registro com status ACTIVE ao registrar token")
    void deveRegistrarTokenComStatusActive() {
        JwtTokenRecord esperado = record();
        when(repository.save(org.mockito.ArgumentMatchers.any(JwtTokenRecord.class)))
            .thenReturn(esperado);

        JwtTokenRecord resultado = service.register(
            JTI, SUB, "client-1", "ACCESS", NOW, LATER, "SCOPE_A", null, null);

        assertThat(resultado).isEqualTo(esperado);
        assertThat(resultado.getStatus()).isEqualTo(JwtTokenStatus.ACTIVE);
        assertThat(resultado.getJti()).isEqualTo(JTI);
        assertThat(resultado.getSub()).isEqualTo(SUB);
        verify(repository).save(org.mockito.ArgumentMatchers.any(JwtTokenRecord.class));
    }

    @Test
    @DisplayName("Deve buscar registro por jti delegando ao repositório")
    void deveBuscarPorJti() {
        JwtTokenRecord record = record();
        when(repository.findByJti(JTI)).thenReturn(Optional.of(record));

        assertThat(service.findByJti(JTI)).contains(record);
        verify(repository).findByJti(JTI);
    }

    @Test
    @DisplayName("Deve retornar vazio quando jti não encontrado")
    void deveRetornarVazioQuandoJtiNaoEncontrado() {
        when(repository.findByJti("inexistente")).thenReturn(Optional.empty());

        assertThat(service.findByJti("inexistente")).isEmpty();
    }

    @Test
    @DisplayName("Deve buscar registros por sub delegando ao repositório")
    void deveBuscarPorSub() {
        when(repository.findBySub(SUB)).thenReturn(List.of(record()));

        assertThat(service.findBySub(SUB)).hasSize(1);
        verify(repository).findBySub(SUB);
    }

    @Test
    @DisplayName("Deve revogar token ativo por jti e retornar true")
    void deveRevogarPorJti() {
        JwtTokenRecord ativo = record();
        when(repository.findByJti(JTI)).thenReturn(Optional.of(ativo));

        boolean resultado = service.revokeByJti(JTI, "motivo", "admin");

        assertThat(resultado).isTrue();
        assertThat(ativo.getStatus()).isEqualTo(JwtTokenStatus.REVOKED);
        assertThat(ativo.getRevokedReason()).isEqualTo("motivo");
        assertThat(ativo.getRevokedBy()).isEqualTo("admin");
        verify(repository).save(ativo);
    }

    @Test
    @DisplayName("Deve retornar false ao revogar jti inexistente")
    void deveRetornarFalsoAoRevogarJtiInexistente() {
        when(repository.findByJti("inexistente")).thenReturn(Optional.empty());

        assertThat(service.revokeByJti("inexistente", "motivo", "admin")).isFalse();
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("Deve retornar false ao revogar jti que não está ativo")
    void deveRetornarFalsoAoRevogarJtiNaoAtivo() {
        JwtTokenRecord revogado = record();
        revogado.setStatus(JwtTokenStatus.REVOKED);
        when(repository.findByJti(JTI)).thenReturn(Optional.of(revogado));

        assertThat(service.revokeByJti(JTI, "motivo", "admin")).isFalse();
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("Deve revogar todos os tokens ativos de um sub e retornar quantidade")
    void deveRevogarPorSub() {
        JwtTokenRecord ativo1 = record();
        JwtTokenRecord ativo2 = record();
        ativo2.setJti("jti-456");
        when(repository.findBySubAndStatus(SUB, JwtTokenStatus.ACTIVE))
            .thenReturn(List.of(ativo1, ativo2));

        int resultado = service.revokeBySub(SUB, "logout", "admin");

        assertThat(resultado).isEqualTo(2);
        assertThat(ativo1.getStatus()).isEqualTo(JwtTokenStatus.REVOKED);
        assertThat(ativo2.getStatus()).isEqualTo(JwtTokenStatus.REVOKED);
        verify(repository).save(ativo1);
        verify(repository).save(ativo2);
    }

    @Test
    @DisplayName("Deve atualizar status de um jti existente")
    void deveAtualizarStatus() {
        JwtTokenRecord record = record();
        when(repository.findByJti(JTI)).thenReturn(Optional.of(record));

        boolean resultado = service.updateStatus(JTI, JwtTokenStatus.EXPIRED);

        assertThat(resultado).isTrue();
        assertThat(record.getStatus()).isEqualTo(JwtTokenStatus.EXPIRED);
        verify(repository).save(record);
    }

    @Test
    @DisplayName("Deve retornar false ao atualizar status de jti inexistente")
    void deveRetornarFalsoAoAtualizarStatusInexistente() {
        when(repository.findByJti("inexistente")).thenReturn(Optional.empty());

        assertThat(service.updateStatus("inexistente", JwtTokenStatus.EXPIRED)).isFalse();
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("Deve expirar tokens ativos antes do instante informado")
    void deveExpirarTokensAntesDoInstante() {
        JwtTokenRecord ativoVencido = record();
        ativoVencido.setJti("jti-vencido");
        ativoVencido.setExp(Instant.now().minusSeconds(3600));
        ativoVencido.setStatus(JwtTokenStatus.ACTIVE);
        when(repository.findByExpBefore(any())).thenReturn(List.of(ativoVencido));

        int resultado = service.expireTokensBefore(Instant.now());

        assertThat(resultado).isEqualTo(1);
        assertThat(ativoVencido.getStatus()).isEqualTo(JwtTokenStatus.EXPIRED);
        verify(repository).save(ativoVencido);
    }

    private static JwtTokenRecord record() {
        return JwtTokenRecord.builder()
            .jti(JTI)
            .sub(SUB)
            .clientId("client-1")
            .tipo("ACCESS")
            .iat(NOW)
            .exp(LATER)
            .scopes("SCOPE_A")
            .status(JwtTokenStatus.ACTIVE)
            .build();
    }
}
