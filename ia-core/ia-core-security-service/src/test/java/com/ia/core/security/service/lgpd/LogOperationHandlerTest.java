package com.ia.core.security.service.lgpd;

import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;
import com.ia.core.service.dto.entity.BaseEntityDTO;
import com.ia.core.service.event.CrudOperationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para {@link LogOperationHandler}: delegação para o
 * {@link LogOperationService} quando o tipo de operação está definido no
 * contexto (R1-B).
 */
@ExtendWith(MockitoExtension.class)
class LogOperationHandlerTest {

    @Mock
    private LogOperationService logOperationService;

    @Mock
    private BaseEntityDTO<?> dto;

    private LogOperationHandler handler;

    @BeforeEach
    void setUp() {
        // chain null: exercita handle() isoladamente, sem auto-registro
        handler = new LogOperationHandler(logOperationService, null);
    }

    @SuppressWarnings("rawtypes")
    private AuditContext contexto() {
        AuditContext context = new AuditContext<>();
        context.setEntityType("Pessoa");
        context.setEntityId(7L);
        context.setOperationType(null);
        context.setUserName("nome-do-campo");
        context.setUserCode("codigo-do-campo");
        context.setDto(dto);
        return context;
    }

    @Test
    void handle_comOperacaoCriada_deveDelegarLogInsertParaLogOperationService() {
        AuditContext context = contexto();
        context.setOperationType(CrudOperationType.CREATED);

        handler.handle(context);

        verify(logOperationService).logInsert(any(Map.class), eq(dto));
    }

    @Test
    void handle_comOperacaoAtualizada_deveDelegarLogUpdateParaLogOperationService() {
        AuditContext context = contexto();
        context.setOperationType(CrudOperationType.UPDATED);

        handler.handle(context);

        verify(logOperationService).logUpdate(any(Map.class), eq(dto));
    }

    @Test
    void handle_comOperacaoDeletada_deveDelegarLogDeleteParaLogOperationService() {
        AuditContext context = contexto();
        context.setOperationType(CrudOperationType.DELETED);

        handler.handle(context);

        verify(logOperationService).logDelete(any(Map.class), eq(dto));
    }

    @Test
    void handle_semOperacaoDefinida_naoDelegaParaLogOperationService() {
        AuditContext context = contexto();
        context.setOperationType(null);

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        verify(logOperationService, never()).logInsert(any(Map.class), any(BaseEntityDTO.class));
        verify(logOperationService, never()).logUpdate(any(Map.class), any(BaseEntityDTO.class));
        verify(logOperationService, never()).logDelete(any(Map.class), any(BaseEntityDTO.class));
    }

    @Test
    void handle_mapaDeDetalhes_deveSerPassadoParaLogOperationService() {
        AuditContext context = contexto();
        context.setOperationType(CrudOperationType.CREATED);
        context.getUserDetails().put(LogOperationService.USER_NAME_PARAMETER, "Nome Mapa");
        context.getUserDetails().put(LogOperationService.USER_CODE_PARAMETER, "COD-MAPA");

        handler.handle(context);

        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(logOperationService).logInsert(captor.capture(), eq(dto));
        Map<String, Object> param = captor.getValue();
        assertThat(param.get(LogOperationService.USER_NAME_PARAMETER)).isEqualTo("Nome Mapa");
        assertThat(param.get(LogOperationService.USER_CODE_PARAMETER)).isEqualTo("COD-MAPA");
    }
}
