package com.ia.core.flyway;

import com.ia.core.flyway.service.flywayexecution.AbstractFlywayExecutionService;
import com.ia.core.flyway.service.model.flywayexecution.FlywayExecutionUseCase;
import com.ia.core.service.annotations.TransactionalWrite;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica a migração das anotações transacionais do contrato Flyway para a
 * implementação (RN-TX-001 / TC-TX-001).
 */
class FlywayTransactionalAnnotationsTest {

    @Test
    void contratoFlywayNaoUsaTransactionalDireto() throws Exception {
        for (String name : new String[]{"migrate", "clean"}) {
            Method method = FlywayExecutionUseCase.class.getDeclaredMethod(name);

            assertThat(method.getAnnotation(Transactional.class))
                .as("@Transactional direto em FlywayExecutionUseCase.%s", name)
                .isNull();
        }
        assertThat(FlywayExecutionUseCase.class.getDeclaredMethods())
            .noneMatch(method -> method.getAnnotation(Transactional.class) != null);
    }

    @Test
    void implementacaoFlywayUsaTransactionalWriteEmMigrateEClean() throws Exception {
        for (String name : new String[]{"migrate", "clean"}) {
            Method method = AbstractFlywayExecutionService.class.getDeclaredMethod(name);

            assertThat(method.getAnnotation(TransactionalWrite.class))
                .as("@TransactionalWrite em AbstractFlywayExecutionService.%s", name)
                .isNotNull();
            assertThat(method.getAnnotation(Transactional.class))
                .as("@Transactional direto em AbstractFlywayExecutionService.%s", name)
                .isNull();
        }
    }

    @Test
    void transactionalWriteMantemAtributosEquivalentes() {
        Transactional transactional = TransactionalWrite.class.getAnnotation(Transactional.class);

        assertThat(transactional).isNotNull();
        assertThat(transactional.readOnly()).isFalse();
        assertThat(transactional.propagation()).isEqualTo(Propagation.REQUIRED);
        assertThat(transactional.timeout()).isEqualTo(30);
    }
}
