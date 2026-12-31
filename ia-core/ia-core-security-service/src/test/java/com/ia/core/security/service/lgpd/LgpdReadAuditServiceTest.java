package com.ia.core.security.service.lgpd;

import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import com.ia.core.service.annotations.TransactionalWriteIndependent;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link LgpdReadAuditService}: delegação ao
 * {@link LgpdAuditService}, propagação de falha, fronteira transacional própria
 * e métricas.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LgpdReadAuditService")
class LgpdReadAuditServiceTest {

    @Mock
    private LgpdAuditService lgpdAuditService;

    @Test
    @DisplayName("logRead delega a persistência do DTO ao LgpdAuditService")
    void delegaAoAuditService() {
        LgpdReadAuditService service = new LgpdReadAuditService(lgpdAuditService);
        LgpdAuditAccessDTO record = LgpdAuditAccessDTO.builder().userId("u").build();
        LgpdAuditAccessDTO esperado = LgpdAuditAccessDTO.builder().userId("u").build();
        when(lgpdAuditService.log(record)).thenReturn(esperado);

        assertThat(service.logRead(record)).isSameAs(esperado);
    }

    @Test
    @DisplayName("Falha é propagada para o chamador aplicar o modo de falha")
    void propagaFalha() {
        LgpdReadAuditService service = new LgpdReadAuditService(lgpdAuditService);
        LgpdAuditAccessDTO record = LgpdAuditAccessDTO.builder().userId("u").build();
        when(lgpdAuditService.log(record)).thenThrow(new IllegalStateException("falha"));

        assertThatThrownBy(() -> service.logRead(record))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("falha");
    }

    @Test
    @DisplayName("logRead usa @TransactionalWriteIndependent com REQUIRES_NEW e fora de transação somente leitura")
    void transacaoPropriaForaDeReadOnly() throws NoSuchMethodException {
        var method = LgpdReadAuditService.class.getMethod("logRead", LgpdAuditAccessDTO.class);
        TransactionalWriteIndependent annotation = method.getAnnotation(TransactionalWriteIndependent.class);
        Transactional meta = TransactionalWriteIndependent.class.getAnnotation(Transactional.class);

        assertThat(annotation).isNotNull();
        assertThat(method.getAnnotation(Transactional.class)).isNull();
        assertThat(meta).isNotNull();
        assertThat(meta.propagation()).isEqualTo(Propagation.REQUIRES_NEW);
        assertThat(meta.readOnly()).isFalse();
    }

    @Test
    @DisplayName("Registra métricas de duração e de falha quando há MeterRegistry")
    void registraMetricas() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        LgpdReadAuditService service = new LgpdReadAuditService(lgpdAuditService, registry);
        LgpdAuditAccessDTO record = LgpdAuditAccessDTO.builder().userId("u").build();
        when(lgpdAuditService.log(record)).thenThrow(new IllegalStateException("falha"));

        assertThatThrownBy(() -> service.logRead(record))
            .isInstanceOf(IllegalStateException.class);

        assertThat(registry.find(LgpdReadAuditService.DURATION_METRIC).timer()).isNotNull();
        assertThat(registry.find(LgpdReadAuditService.FAILURE_METRIC).counter())
            .isNotNull();
        assertThat(registry.find(LgpdReadAuditService.FAILURE_METRIC).counter().count())
            .isEqualTo(1.0);
    }
}
