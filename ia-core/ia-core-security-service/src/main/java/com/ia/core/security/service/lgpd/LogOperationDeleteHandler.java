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
 * Handler de gravação de operações de exclusão (DELETE) na cadeia de
 * responsabilidade de auditoria.
 * <p>
 * Estende {@link AbstractLogOperationHandler} e constrói o
 * {@link LogOperationDTO} a partir do {@link AuditContext}, delegando a
 * persistência para {@link LogOperationService#log(LogOperationDTO)}.
 * <p>
 * Processa apenas operações de exclusão ({@link OperationType#DELETE}).
 * Operações de gravação ({@link OperationType#INSERT}/{@link OperationType#UPDATE})
 * são delegadas ao {@link LogOperationSaveHandler} e operações de leitura
 * ({@link OperationType#READ}) aos handlers específicos
 * ({@link LogOperationReadHandler} e {@link LogOperationListHandler}).
 *
 * @author Israel Araujo
 * @since 1.0.0
 * @see AbstractLogOperationHandler
 * @see AuditHandler
 * @see AuditContext
 * @see LogOperationDTO
 * @see LogOperationService
 * @see AuditHandlerChain
 * @see LogOperationSaveHandler
 * @see LogOperationReadHandler
 * @see LogOperationListHandler
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class LogOperationDeleteHandler
    extends AbstractLogOperationHandler<DTO<?>> {

    public LogOperationDeleteHandler(LogOperationService logOperationService,
                                     AuditHandlerChain auditHandlerChain) {
        super(logOperationService, auditHandlerChain);
    }

    @Override
    protected boolean supports(AuditContext<?> context) {
        OperationType operationType = context.getOperationType();
        return operationType != null
            && (OperationType.DELETE.equals(operationType.value())
                || "DELETED".equals(operationType.value()));
    }

    @Override
    protected LogOperationDTO buildLogOperation(AuditContext<?> context) {
        // Para DELETE, usa oldValue como referência (entidade excluída)
        Object reference = context.getOldValue();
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
