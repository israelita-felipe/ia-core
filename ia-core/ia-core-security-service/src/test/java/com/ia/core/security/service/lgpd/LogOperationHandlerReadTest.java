package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.Serializable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do tratamento de {@code READ} no {@link LogOperationHandler} (deprecated).
 * A leitura grava trilha técnica ({@link LogOperation}) com operation=READ e
 * a cadeia continua até o handler LGPD.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LogOperationHandler (READ)")
class LogOperationHandlerReadTest {

    @Mock
    private LogOperationService logOperationService;

    @Test
    @DisplayName("READ sem valores grava LogOperation e retorna true")
    void readGravaLogOperation() {
        LogOperationHandler handler = new LogOperationHandler(logOperationService, null);
        AuditContext<Serializable> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.READ);
        context.setEntityType("Pessoa");
        context.setEntityId(1L);
        LogOperationDTO saved = LogOperationDTO.builder().id(42L).build();
        when(logOperationService.logRead(any(LogOperationDTO.class))).thenReturn(saved);

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        assertThat(context.getLogOperationId()).isEqualTo(42L);
        verify(logOperationService).logRead(any(LogOperationDTO.class));
    }

    @Test
    @DisplayName("READ com DTO no contexto grava LogOperation com newValue")
    void readComValorGravaLogOperation() {
        LogOperationHandler handler = new LogOperationHandler(logOperationService, null);
        AuditContext<String> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.READ);
        context.setEntityType("Pessoa");
        context.setEntityId(1L);
        context.setNewValue("valor");
        LogOperationDTO saved = LogOperationDTO.builder().id(43L).build();
        when(logOperationService.logRead(any(LogOperationDTO.class))).thenReturn(saved);

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        assertThat(context.getLogOperationId()).isEqualTo(43L);
        ArgumentCaptor<LogOperationDTO> captor = ArgumentCaptor.forClass(LogOperationDTO.class);
        verify(logOperationService).logRead(captor.capture());
        assertThat(captor.getValue().getNewValue()).isEqualTo("valor");
    }

    @Test
    @DisplayName("READ continua a cadeia e executa o handler LGPD")
    void readExecutaHandlerLgpd() {
        AuditHandlerChain chain = new AuditHandlerChain();
        LogOperationService service = org.mockito.Mockito.mock(LogOperationService.class);
        org.mockito.Mockito.when(service.logRead(org.mockito.Mockito.any(LogOperationDTO.class)))
            .thenReturn(LogOperationDTO.builder().id(1L).build());
        new LogOperationHandler(service, chain);
        java.util.List<String> executados = new java.util.ArrayList<>();
        chain.addHandler(new AuditHandler() {
            @Override
            public <D extends Serializable> boolean handle(AuditContext<D> context) {
                executados.add("lgpd");
                return true;
            }
        });
        AuditContext<Serializable> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.READ);
        context.setEntityType("Pessoa");
        context.setEntityId(1L);

        boolean result = chain.execute(context);

        assertThat(result).isTrue();
        assertThat(executados).containsExactly("lgpd");
        org.mockito.Mockito.verify(service).logRead(org.mockito.Mockito.any(LogOperationDTO.class));
    }

    @Test
    @DisplayName("Operação que não é READ segue gravando a trilha técnica")
    void outraOperacaoGravaTrilha() {
        LogOperationService service = org.mockito.Mockito.mock(LogOperationService.class);
        LogOperationHandler handler = new LogOperationHandler(service, null);
        AuditContext<String> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.INSERT);
        context.setNewValue("valor");
        org.mockito.Mockito.when(service.log(org.mockito.Mockito.any(LogOperationDTO.class)))
            .thenReturn(com.ia.core.security.service.model.log.operation.LogOperationDTO.builder().id(1L).build());

        assertThat(handler.handle(context)).isTrue();
        org.mockito.Mockito.verify(service).log(org.mockito.Mockito.any(LogOperationDTO.class));
    }
}
