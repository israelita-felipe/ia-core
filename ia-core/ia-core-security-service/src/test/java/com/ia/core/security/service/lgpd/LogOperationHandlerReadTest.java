package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.log.operation.LogOperationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Testes do tratamento de {@code READ} no {@link LogOperationHandler} (T-011):
 * a leitura não grava trilha técnica e a cadeia continua até o handler LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LogOperationHandler (READ)")
class LogOperationHandlerReadTest {

    @Mock
    private LogOperationService logOperationService;

    @Test
    @DisplayName("READ sem valores não grava LogOperation e retorna true")
    void readNaoGravaLogOperation() {
        LogOperationHandler handler = new LogOperationHandler(logOperationService, null);
        AuditContext<Serializable> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.READ);

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        verifyNoInteractions(logOperationService);
    }

    @Test
    @DisplayName("READ com DTO no contexto também não grava LogOperation")
    void readComValorNaoGravaLogOperation() {
        LogOperationHandler handler = new LogOperationHandler(logOperationService, null);
        AuditContext<String> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.READ);
        context.setNewValue("valor");

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        verifyNoInteractions(logOperationService);
    }

    @Test
    @DisplayName("READ continua a cadeia e executa o handler LGPD")
    void readExecutaHandlerLgpd() {
        AuditHandlerChain chain = new AuditHandlerChain();
        new LogOperationHandler(logOperationService, chain);
        List<String> executados = new ArrayList<>();
        chain.addHandler(new AuditHandler() {
            @Override
            public <D extends Serializable> boolean handle(AuditContext<D> context) {
                executados.add("lgpd");
                return true;
            }
        });
        AuditContext<Serializable> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.READ);

        boolean result = chain.execute(context);

        assertThat(result).isTrue();
        assertThat(executados).containsExactly("lgpd");
        verifyNoInteractions(logOperationService);
    }

    @Test
    @DisplayName("Operação que não é READ segue gravando a trilha técnica")
    void outraOperacaoGravaTrilha() {
        LogOperationService service = org.mockito.Mockito.mock(LogOperationService.class);
        LogOperationHandler handler = new LogOperationHandler(service, null);
        AuditContext<String> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.INSERT);
        context.setNewValue("valor");
        org.mockito.Mockito.when(service.log(context))
            .thenReturn(com.ia.core.security.service.model.log.operation.LogOperationDTO.builder().id(1L).build());

        assertThat(handler.handle(context)).isTrue();
        org.mockito.Mockito.verify(service).log(context);
    }
}
