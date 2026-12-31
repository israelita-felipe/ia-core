package com.ia.core.service.annotations;

import com.ia.core.service.attachment.AttachmentService;
import com.ia.core.service.attachment.dto.AttachmentDTO;
import com.ia.core.service.exception.ServiceException;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de mapeamento das anotações transacionais personalizadas
 * (RN-TX-001 / TC-TX-001).
 */
class TransactionalAnnotationsMappingTest {

    @Test
    void anotacoesPersonalizadasMantemAtributosEquivalentes() {
        assertMeta(TransactionalReadOnly.class, true, Propagation.REQUIRED, -1);
        assertMeta(TransactionalWrite.class, false, Propagation.REQUIRED, 30);
        assertMeta(TransactionalWriteIndependent.class, false, Propagation.REQUIRES_NEW, 30);
    }

    @Test
    void attachmentServiceUsaTransactionalWriteSemTransactionalDireto() throws Exception {
        Method delete = AttachmentService.class.getDeclaredMethod("delete", Long.class);
        Method save = AttachmentService.class.getDeclaredMethod("save", AttachmentDTO.class);

        assertThat(delete.getAnnotation(TransactionalWrite.class)).isNotNull();
        assertThat(delete.getAnnotation(Transactional.class)).isNull();
        assertThat(save.getAnnotation(TransactionalWrite.class)).isNotNull();
        assertThat(save.getAnnotation(Transactional.class)).isNull();
    }

    @Test
    void attachmentServiceSaveMantemExcecoesObservaveisNaoVerificadas() throws Exception {
        Method save = AttachmentService.class.getDeclaredMethod("save", AttachmentDTO.class);

        assertThat(RuntimeException.class).isAssignableFrom(ServiceException.class);
        assertThat(save.getExceptionTypes()).allMatch(RuntimeException.class::isAssignableFrom);
    }

    private static void assertMeta(Class<?> annotationType, boolean readOnly,
                                   Propagation propagation, int timeout) {
        Transactional transactional = annotationType.getAnnotation(Transactional.class);

        assertThat(transactional).as("meta-anotação @Transactional em %s", annotationType.getSimpleName()).isNotNull();
        assertThat(transactional.readOnly()).isEqualTo(readOnly);
        assertThat(transactional.propagation()).isEqualTo(propagation);
        assertThat(transactional.isolation()).isEqualTo(Isolation.DEFAULT);
        assertThat(transactional.timeout()).isEqualTo(timeout);
    }
}
