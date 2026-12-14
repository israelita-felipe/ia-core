package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;
import com.ia.core.service.event.CrudOperationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para {@link LogOperationHandler}: gravação de
 * old/newValue vindos do contexto (R1-B), precedência do mapa de detalhes do
 * usuário (R2) e mapeamento de operação.
 */
@ExtendWith(MockitoExtension.class)
class LogOperationHandlerTest {

    @Mock
    private LogOperationRepositoryPort logOperationRepository;

    private LogOperationHandler handler;

    @BeforeEach
    void setUp() {
        // chain null: exercita handle() isoladamente, sem auto-registro
        handler = new LogOperationHandler(logOperationRepository, null);
        LogOperation persisted = new LogOperation();
        persisted.setId(99L);
        when(logOperationRepository.save(any(LogOperation.class))).thenReturn(persisted);
    }

    @SuppressWarnings("rawtypes")
    private AuditContext contexto(CrudOperationType operation) {
        AuditContext context = new AuditContext<>();
        context.setEntityType("Pessoa");
        context.setEntityId(7L);
        context.setOperationType(operation);
        context.setUserName("nome-do-campo");
        context.setUserCode("codigo-do-campo");
        return context;
    }

    private LogOperation capturarSalvo() {
        ArgumentCaptor<LogOperation> captor = ArgumentCaptor.forClass(LogOperation.class);
        verify(logOperationRepository).save(captor.capture());
        return captor.getValue();
    }

    @Test
    void handle_update_deveGravarOldENewValueDoContextoESetarLogOperationId() {
        AuditContext context = contexto(CrudOperationType.UPDATED);
        context.setOldValue("{\"nome\":\"antigo\"}");
        context.setNewValue("{\"nome\":\"novo\"}");

        boolean result = handler.handle(context);

        LogOperation saved = capturarSalvo();
        assertThat(result).isTrue();
        assertThat(saved.getOldValue()).isEqualTo("{\"nome\":\"antigo\"}");
        assertThat(saved.getNewValue()).isEqualTo("{\"nome\":\"novo\"}");
        assertThat(saved.getOperation()).isEqualTo(OperationEnum.UPDATE);
        assertThat(saved.getValueId()).isEqualTo(7L);
        assertThat(context.getLogOperationId()).isEqualTo(99L);
    }

    @Test
    void handle_delete_deveGravarSomenteOldValueEOperationDelete() {
        AuditContext context = contexto(CrudOperationType.DELETED);
        context.setOldValue("{\"nome\":\"excluido\"}");
        context.setNewValue(null);

        handler.handle(context);

        LogOperation saved = capturarSalvo();
        assertThat(saved.getOldValue()).isEqualTo("{\"nome\":\"excluido\"}");
        assertThat(saved.getNewValue()).isNull();
        assertThat(saved.getOperation()).isEqualTo(OperationEnum.DELETE);
    }

    @Test
    void handle_create_deveMapearOperationCreate() {
        handler.handle(contexto(CrudOperationType.CREATED));

        assertThat(capturarSalvo().getOperation()).isEqualTo(OperationEnum.CREATE);
    }

    @Test
    void handle_mapaDeDetalhes_devePrevalecerSobreCamposDoContexto() {
        AuditContext context = contexto(CrudOperationType.CREATED);
        context.getUserDetails().put(LogOperationService.USER_NAME_PARAMETER, "Nome Mapa");
        context.getUserDetails().put(LogOperationService.USER_CODE_PARAMETER, "COD-MAPA");

        handler.handle(context);

        LogOperation saved = capturarSalvo();
        assertThat(saved.getUserName()).isEqualTo("Nome Mapa");
        assertThat(saved.getUserCode()).isEqualTo("COD-MAPA");
    }

    @Test
    void handle_semUsuario_deveUsarAnonymous() {
        AuditContext context = new AuditContext<>();
        context.setOperationType(CrudOperationType.CREATED);

        handler.handle(context);

        LogOperation saved = capturarSalvo();
        assertThat(saved.getUserName()).isEqualTo("anonymous");
        assertThat(saved.getUserCode()).isEqualTo("anonymous");
    }
}
