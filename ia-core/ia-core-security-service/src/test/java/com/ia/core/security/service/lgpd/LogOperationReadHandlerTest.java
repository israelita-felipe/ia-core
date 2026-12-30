package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.service.dto.DTO;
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

class TesteDTO implements DTO<Long> {
    private String valor;
    TesteDTO(String valor) { this.valor = valor; }
    public String getValor() { return valor; }
    public String toString() { return "TesteDTO(valor=" + valor + ")"; }
    @Override
    public DTO<Long> cloneObject() { return this; }
}

/**
 * Testes do tratamento de {@code READ} em {@link LogOperationReadHandler} e {@link LogOperationListHandler}.
 * A leitura grava trilha técnica ({@link LogOperation}) com operation=READ e
 * a cadeia continua até o handler LGPD.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LogOperationReadHandler (READ)")
class LogOperationReadHandlerTest {

    @Mock
    private LogOperationService logOperationService;

    private static AuditHandlerChain newChain(LogOperationService service) {
        return newChain(service, new AuditHandlerChain());
    }

    private static AuditHandlerChain newChain(LogOperationService service, AuditHandlerChain result) {
        new LogOperationSaveHandler(service, result);
        new LogOperationDeleteHandler(service, result);
        new LogOperationReadHandler(service, result);
        new LogOperationListHandler(service, result);
        return result;
    }

    @Test
    @DisplayName("READ com payload grava LogOperation e retorna true")
    void readGravaLogOperation() {
        AuditHandlerChain chain = newChain(logOperationService);
        AuditContext<TesteDTO> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.READ);
        context.setEntityType("Pessoa");
        context.setEntityId(1L);
        context.setNewValue(new TesteDTO("valor"));
        LogOperationDTO saved = LogOperationDTO.builder().id(42L).build();
        when(logOperationService.logRead(any(LogOperationDTO.class))).thenReturn(saved);

        boolean result = chain.execute(context);

        assertThat(result).isTrue();
        assertThat(context.getLogOperationId()).isEqualTo(42L);
        verify(logOperationService).logRead(any(LogOperationDTO.class));
    }

    @Test
    @DisplayName("READ com DTO no contexto grava LogOperation com newValue")
    void readComValorGravaLogOperation() {
        AuditHandlerChain chain = newChain(logOperationService);
        AuditContext<TesteDTO> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.READ);
        context.setEntityType("Pessoa");
        context.setEntityId(1L);
        context.setNewValue(new TesteDTO("valor"));
        LogOperationDTO saved = LogOperationDTO.builder().id(43L).build();
        when(logOperationService.logRead(any(LogOperationDTO.class))).thenReturn(saved);

        boolean result = chain.execute(context);

        assertThat(result).isTrue();
        assertThat(context.getLogOperationId()).isEqualTo(43L);
        ArgumentCaptor<LogOperationDTO> captor = ArgumentCaptor.forClass(LogOperationDTO.class);
        verify(logOperationService).logRead(captor.capture());
        assertThat(captor.getValue().getNewValue()).isNotNull();
    }

    @Test
    @DisplayName("READ continua a cadeia e executa o handler LGPD")
    void readExecutaHandlerLgpd() {
        AuditHandlerChain chain = new AuditHandlerChain();
        LogOperationService service = org.mockito.Mockito.mock(LogOperationService.class);
        org.mockito.Mockito.when(service.logRead(org.mockito.Mockito.any(LogOperationDTO.class)))
            .thenReturn(LogOperationDTO.builder().id(1L).build());
        newChain(service, chain);
        java.util.List<String> executados = new java.util.ArrayList<>();
        chain.addHandler(new AuditHandler() {
            @Override
            public <D extends Serializable> boolean handle(AuditContext<D> context) {
                executados.add("lgpd");
                return true;
            }
        });
        AuditContext<TesteDTO> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.READ);
        context.setEntityType("Pessoa");
        context.setEntityId(1L);
        context.setNewValue(new TesteDTO("valor"));

        boolean result = chain.execute(context);

        assertThat(result).isTrue();
        assertThat(executados).containsExactly("lgpd");
        org.mockito.Mockito.verify(service).logRead(org.mockito.Mockito.any(LogOperationDTO.class));
    }

    @Test
    @DisplayName("Operação que não é READ segue gravando a trilha técnica")
    void outraOperacaoGravaTrilha() {
        LogOperationService service = org.mockito.Mockito.mock(LogOperationService.class);
        AuditHandlerChain chain = newChain(service);
        AuditContext<TesteDTO> context = new AuditContext<>();
        context.setOperationType(() -> OperationType.INSERT);
        context.setNewValue(new TesteDTO("valor"));
        org.mockito.Mockito.when(service.log(org.mockito.Mockito.any(LogOperationDTO.class)))
            .thenReturn(com.ia.core.security.service.model.log.operation.LogOperationDTO.builder().id(1L).build());

        assertThat(chain.execute(context)).isTrue();
        org.mockito.Mockito.verify(service).log(org.mockito.Mockito.any(LogOperationDTO.class));
    }
}
