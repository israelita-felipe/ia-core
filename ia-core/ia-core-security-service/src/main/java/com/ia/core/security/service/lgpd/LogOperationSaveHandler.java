package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.service.dto.DTO;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * Handler de gravação de operações de escrita (INSERT/UPDATE) na cadeia de
 * responsabilidade de auditoria.
 * <p>
 * Estende {@link AbstractLogOperationHandler} e constrói o
 * {@link LogOperationDTO} a partir do {@link AuditContext}, delegando a
 * persistência para {@link LogOperationService#log(LogOperationDTO)}.
 * <p>
 * Processa apenas operações de gravação ({@link OperationType#INSERT} e
 * {@link OperationType#UPDATE}). Operações de leitura ({@link OperationType#READ})
 * e exclusão ({@link OperationType#DELETE}) são delegadas aos handlers
 * específicos ({@link LogOperationReadHandler} e {@link LogOperationDeleteHandler}).
 *
 * @author Israel Araujo
 * @since 1.0.0
 * @see AbstractLogOperationHandler
 * @see AuditHandler
 * @see AuditContext
 * @see LogOperationDTO
 * @see LogOperationService
 * @see AuditHandlerChain
 * @see LogOperationDeleteHandler
 * @see LogOperationReadHandler
 * @see LogOperationListHandler
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LogOperationSaveHandler
    extends AbstractLogOperationHandler<DTO<?>> {

    public LogOperationSaveHandler(LogOperationService logOperationService,
                                   AuditHandlerChain auditHandlerChain) {
        super(logOperationService, auditHandlerChain);
    }

    @Override
    protected boolean supports(AuditContext<?> context) {
        OperationType operationType = context.getOperationType();
        return operationType != null
            && (OperationType.INSERT.equals(operationType.value())
                || "CREATE".equals(operationType.value())
                || "CREATED".equals(operationType.value())
                || OperationType.UPDATE.equals(operationType.value())
                || "UPDATED".equals(operationType.value()));
    }

    @Override
    protected LogOperationDTO buildLogOperation(AuditContext<?> context) {
        // Usa newValue como referência principal (entidade inserida/atualizada)
        // ou oldValue (entidade excluída) para determinar se há entidade a logar
        Object reference = context.getNewValue() != null ? context.getNewValue() : context.getOldValue();
        if (reference == null) {
            return null;
        }

        OperationEnum operation = mapOperationType(context.getOperationType());

        return LogOperationDTO.builder()
            .dateTimeOperation(context.getTimestamp() != null
                ? context.getTimestamp()
                : java.time.LocalDateTime.now())
            .operation(operation)
            .type(context.getEntityType())
            .valueId(context.getEntityId())
            .oldValue(toJson(context.getOldValue()))
            .newValue(toJsonIfNotString(context.getNewValue()))
            .sourceIp(context.getSourceIp())
            .userCode(context.getUserCode())
            .userName(context.getUserName())
            .build();
    }
}
