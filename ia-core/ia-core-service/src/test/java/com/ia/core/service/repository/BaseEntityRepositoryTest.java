package com.ia.core.service.repository;

import com.ia.core.model.BaseEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

/**
 * Testes para os métodos default de {@link BaseEntityRepository}.
 *
 * @author Israel Araújo
 */
@DisplayName("BaseEntityRepository")
class BaseEntityRepositoryTest {

    private final BaseEntityRepository<TestEntity> repository =
        mock(BaseEntityRepository.class, CALLS_REAL_METHODS);

    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    @DisplayName("Deve registrar sincronização quando transação ativa")
    void deveRegistrarSincronizacaoQuandoTransacaoAtiva() {
        AtomicInteger execucoes = new AtomicInteger();
        TransactionSynchronizationManager.initSynchronization();

        repository.registerTransactionSynchronization(execucoes::incrementAndGet);

        assertThat(TransactionSynchronizationManager.getSynchronizations()).hasSize(1);
        assertThat(execucoes.get()).isZero();
    }

    @Test
    @DisplayName("Deve executar runnable após commit quando sincronização permanece ativa")
    void deveExecutarAposCommitComSincronizacaoAtiva() {
        AtomicInteger execucoes = new AtomicInteger();
        TransactionSynchronizationManager.initSynchronization();
        repository.registerTransactionSynchronization(execucoes::incrementAndGet);

        TransactionSynchronization synchronization =
            TransactionSynchronizationManager.getSynchronizations().get(0);
        synchronization.afterCommit();

        // Com sincronização ativa, registra uma nova sincronização em vez de executar imediatamente
        assertThat(execucoes.get()).isZero();
        List<TransactionSynchronization> sincronizacoes =
            TransactionSynchronizationManager.getSynchronizations();
        assertThat(sincronizacoes).hasSize(2);
        sincronizacoes.get(1).afterCommit();
        assertThat(execucoes.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("Deve executar runnable após commit quando sincronização inativa")
    void deveExecutarAposCommitComSincronizacaoInativa() {
        AtomicInteger execucoes = new AtomicInteger();
        TransactionSynchronizationManager.initSynchronization();
        repository.registerTransactionSynchronization(execucoes::incrementAndGet);
        TransactionSynchronization synchronization =
            TransactionSynchronizationManager.getSynchronizations().get(0);
        TransactionSynchronizationManager.clearSynchronization();

        synchronization.afterCommit();

        assertThat(execucoes.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("Deve falhar ao registrar sincronização sem transação ativa")
    void deveFalharSemTransacaoAtiva() {
        assertThatThrownBy(() -> repository.registerTransactionSynchronization(() -> { }))
            .isInstanceOf(IllegalStateException.class);
    }

    static class TestEntity extends BaseEntity {
        private static final long serialVersionUID = 1L;
    }
}
