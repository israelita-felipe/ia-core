package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.log.operation.AuditRecord;
import com.ia.core.security.service.log.operation.AuditSink;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para {@link LgpdAuditSinkDecorator}.
 * <p>
 * Cenários cobertos:
 * <ol>
 *   <li>Não-LGPD → só delegate</li>
 *   <li>LGPD → delegate + save com logOperationId retornado</li>
 *   <li>Falha no repo LGPD → exceção propagada (sem sucesso silencioso)</li>
 * </ol>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class LgpdAuditSinkDecoratorTest {

    @Mock
    private AuditSink delegate;

    @Mock
    private LgpdAuditAccessRepository lgpdAuditAccessRepository;

    private LgpdAuditSinkDecorator decorator;

    @BeforeEach
    void setUp() {
        decorator = new LgpdAuditSinkDecorator(delegate, lgpdAuditAccessRepository);
    }

    @Test
    void record_naoLgpd_deveChamarApenasDelegate() {
        // Given
        AuditRecord record = AuditRecord.generic(
            "user", "code", OperationEnum.CREATE, "TestEntity", 1L,
            null, "{}", LocalDateTime.now());
        when(delegate.record(record)).thenReturn(42L);

        // When
        Long result = decorator.record(record);

        // Then
        assertThat(result).isEqualTo(42L);
        verify(delegate).record(record);
        verifyNoInteractions(lgpdAuditAccessRepository);
    }

    @Test
    void record_lgpd_deveChamarDelegateESalvarLgpdComLogOperationId() {
        // Given
        AuditRecord record = AuditRecord.lgpd(
            "user", "code", "user-123", OperationType.EXPORT,
            OperationEnum.READ, "TestEntity", 1L,
            null, "{}", "CONSENT", "dados pessoais",
            "exportacao", "192.168.1.1", LocalDateTime.now());
        when(delegate.record(record)).thenReturn(42L);
        when(lgpdAuditAccessRepository.save(any(LgpdAuditAccess.class))).thenAnswer(inv -> {
            LgpdAuditAccess saved = inv.getArgument(0);
            saved.setId(99L); // Simula ID gerado pelo JPA
            return saved;
        });

        // When
        Long result = decorator.record(record);

        // Then
        assertThat(result).isEqualTo(42L);
        verify(delegate).record(record);
        verify(lgpdAuditAccessRepository).save(argThat(lgpd ->
            lgpd.getUserId().equals("user-123") &&
            lgpd.getOperacao() == OperationType.EXPORT &&
            lgpd.getLogOperationId().equals(42L)
        ));
    }

    @Test
    void record_lgpd_falhaNoRepo_devePropagarExcecao() {
        // Given
        AuditRecord record = AuditRecord.lgpd(
            "user", "code", "user-123", OperationType.EXPORT,
            OperationEnum.READ, "TestEntity", 1L,
            null, "{}", "CONSENT", "dados pessoais",
            "exportacao", "192.168.1.1", LocalDateTime.now());
        when(delegate.record(record)).thenReturn(42L);
        when(lgpdAuditAccessRepository.save(any(LgpdAuditAccess.class)))
            .thenThrow(new RuntimeException("DB error"));

        // When / Then
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> decorator.record(record))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("DB error");
        verify(delegate).record(record);
        verify(lgpdAuditAccessRepository).save(any(LgpdAuditAccess.class));
    }
}