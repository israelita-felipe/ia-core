package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Objects;

/**
 * Handler de gravação de operações de leitura de lista (findAll) na cadeia de
 * responsabilidade de auditoria.
 * <p>
 * Estende {@link AbstractLogOperationHandler} e constrói o
 * {@link LogOperationDTO} a partir do {@link AuditContext}, delegando a
 * persistência para {@link LogOperationService#logRead(LogOperationDTO)}
 * (transação independente).
 * <p>
 * Processa apenas operações de leitura de lista
 * ({@link OperationType#READ} com escopo de leitura {@code LIST}). O
 * {@code newValue} é esperado como uma coleção/lista serializada em JSON
 * (array), e a view de auditoria exibe cada elemento como um item separado na
 * lista de detalhes.
 * <p>
 * Operações de gravação são delegadas ao {@link LogOperationSaveHandler} e
 * {@link LogOperationDeleteHandler}, e leituras únicas ao
 * {@link LogOperationReadHandler}.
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
 * @see LogOperationReadHandler
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 3)
public class LogOperationListHandler
    extends AbstractLogOperationHandler<PageImpl<? extends Serializable>> {

    public LogOperationListHandler(LogOperationService logOperationService,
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
        return auditClass != null && Page.class.isAssignableFrom(auditClass);
    }

    @Override
    protected LogOperationDTO buildLogOperation(AuditContext<?> context) {
        // Leitura de lista: grava LogOperation com newValue (array JSON) ou sem
        // payload. Contextos com newValue == null vêm dos hooks de leitura dos
        // serviços seguros (auditoria LGPD de leitura); este handler só grava
        // quando há payload.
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
        // Leitura de lista: usa transação independente para não falhar dentro
        // de transação somente-leitura (@TransactionalReadOnly).
        return persistRead(logOperation, context);
    }
}
