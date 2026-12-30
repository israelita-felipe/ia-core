package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.service.dto.DTO;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * Handler de gravação de operações de leitura única (find/findById) na cadeia
 * de responsabilidade de auditoria.
 * <p>
 * Estende {@link AbstractLogOperationHandler} e constrói o
 * {@link LogOperationDTO} a partir do {@link AuditContext}, delegando a
 * persistência para {@link LogOperationService#logRead(LogOperationDTO)}
 * (transação independente).
 * <p>
 * Processa apenas operações de leitura única
 * ({@link OperationType#READ} com escopo de leitura {@code ITEM}). Operações
 * de gravação são delegadas ao {@link LogOperationSaveHandler} e
 * {@link LogOperationDeleteHandler}, e leituras de lista ao
 * {@link LogOperationListHandler}.
 * <p>
 * Executa em transação independente ({@link LogOperationService#logRead(LogOperationDTO)}
 * com {@code @TransactionalWriteIndependent}) para não falhar quando chamado
 * dentro de uma transação de leitura ({@code @TransactionalReadOnly}).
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
 * @see LogOperationDeleteHandler
 * @see LogOperationListHandler
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class LogOperationReadHandler
    extends AbstractLogOperationHandler<DTO<?>> {

    public LogOperationReadHandler(LogOperationService logOperationService,
                                   AuditHandlerChain auditHandlerChain) {
        super(logOperationService, auditHandlerChain);
    }

    @Override
    protected boolean supports(AuditContext<?> context) {
        OperationType operationType = context.getOperationType();
        if (operationType == null || !OperationType.READ.equals(operationType.value())) {
            return false;
        }
        Class<?> auditClass = context.resolveAuditClass();
        return auditClass != null && DTO.class.isAssignableFrom(auditClass);
    }

    @Override
    protected LogOperationDTO buildLogOperation(AuditContext<?> context) {
        // Contextos com newValue == null vêm dos hooks de leitura dos serviços
        // seguros (auditoria LGPD de leitura); este handler só grava a trilha
        // técnica LogOperation quando há payload (DTO lido).
        if (context.getNewValue() == null) {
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
            .newValue(toJsonIfNotString(context.getNewValue()))
            .sourceIp(context.getSourceIp())
            .userCode(context.getUserCode())
            .userName(context.getUserName())
            .build();
    }

    @Override
    protected LogOperationDTO persist(LogOperationDTO logOperation, AuditContext<?> context) {
        // Leitura única: usa transação independente para não falhar dentro
        // de transação somente-leitura (@TransactionalReadOnly).
        return persistRead(logOperation, context);
    }
}
