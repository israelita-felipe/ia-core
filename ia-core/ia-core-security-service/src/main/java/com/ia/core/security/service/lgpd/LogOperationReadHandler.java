package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * Handler de gravação de operações de leitura única (find/findById) na cadeia
 * de responsabilidade de auditoria.
 * <p>
 * Delega a gravação da trilha técnica genérica ({@link LogOperation}) para a
 * porta de persistência ({@link LogOperationRepositoryPort}) e seta o
 * {@code logOperationId} gerado no {@link AuditContext}, permitindo que o
 * handler LGPD subsequente correlacione o registro de conformidade com o log
 * genérico.
 * <p>
 * Este handler processa apenas operações de leitura única
 * ({@link OperationType#READ} com escopo de leitura {@code ITEM}). Operações
 * de gravação são delegadas ao {@link LogOperationSaveHandler} e
 * {@link LogOperationDeleteHandler}, e leituras de lista ao
 * {@link LogOperationListHandler}.
 * <p>
 * Executa em transação independente ({@link LogOperationService#logRead(AuditContext)}
 * com {@code @TransactionalWriteIndependent}) para não falhar quando chamado
 * dentro de uma transação de leitura ({@code @TransactionalReadOnly}).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuditHandler
 * @see AuditContext
 * @see LogOperation
 * @see LogOperationRepositoryPort
 * @see AuditHandlerChain
 * @see LogOperationSaveHandler
 * @see LogOperationDeleteHandler
 * @see LogOperationListHandler
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class LogOperationReadHandler implements AuditHandler {

    private final LogOperationService logOperationService;

    public LogOperationReadHandler(LogOperationService logOperationService,
                                   AuditHandlerChain auditHandlerChain) {
        this.logOperationService = logOperationService;
        if (auditHandlerChain != null) {
            auditHandlerChain.addHandler(this);
        }
    }

    /**
     * Processa o contexto de auditoria gravando a trilha técnica genérica
     * para operações de leitura única (find/findById).
     * <p>
     * Grava a trilha técnica com {@code newValue} (DTO lido, quando disponível)
     * e sem {@code oldValue}, permitindo que a view de auditoria exiba leituras
     * a partir de {@link LogOperation}.
     * <p>
     * Usa {@link LogOperationService#logRead(AuditContext)} com transação
     * independente para garantir que a gravação não falhe quando chamada dentro
     * de uma transação de leitura somente.
     *
     * @param context contexto de auditoria com dados da operação
     * @return {@code true} para continuar a cadeia
     */
    @Override
    public <D extends Serializable> boolean handle(AuditContext<D> context) {
        OperationType operationType = context.getOperationType();

        // Este handler trata apenas operações de leitura única (READ com escopo ITEM)
        if (operationType == null || !OperationType.READ.equals(operationType.value())) {
            return true;
        }
        if (context.getReadScope() != AuditContext.ReadScope.ITEM) {
            return true;
        }

        // Leitura única: grava LogOperation com newValue (DTO lido) ou sem payload.
        // Usa logRead() com transacao independente para nao falhar quando chamado
        // dentro de transacao de leitura (@TransactionalReadOnly).
        // Contextos com newValue == null vêm do LgpdReadAuditSupport (auditoria
        // LGPD de leitura); este handler só grava a trilha técnica LogOperation
        // quando há payload (DTO lido).
        if (context.getNewValue() == null) {
            return true;
        }
        LogOperationDTO log = logOperationService.logRead(context);
        if (log != null) {
            context.setLogOperationId(log.getId());
        }
        return true;
    }
}
