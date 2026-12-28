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
 * Handler de gravação de operações de escrita (INSERT/UPDATE) na cadeia de
 * responsabilidade de auditoria.
 * <p>
 * Delega a gravação da trilha técnica genérica ({@link LogOperation}) para a
 * porta de persistência ({@link LogOperationRepositoryPort}) e seta o
 * {@code logOperationId} gerado no {@link AuditContext}, permitindo que o
 * handler LGPD subsequente correlacione o registro de conformidade com o log
 * genérico.
 * <p>
 * Este handler processa apenas operações de gravação ({@link OperationType#INSERT}
 * e {@link OperationType#UPDATE}). Operações de leitura ({@link OperationType#READ})
 * e exclusão ({@link OperationType#DELETE}) são delegadas aos handlers
 * específicos ({@link LogOperationReadHandler} e {@link LogOperationDeleteHandler}).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuditHandler
 * @see AuditContext
 * @see LogOperation
 * @see LogOperationRepositoryPort
 * @see AuditHandlerChain
 * @see LogOperationDeleteHandler
 * @see LogOperationReadHandler
 * @see LogOperationListHandler
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LogOperationSaveHandler implements AuditHandler {

    private final LogOperationService logOperationService;

    public LogOperationSaveHandler(LogOperationService logOperationService,
                                   AuditHandlerChain auditHandlerChain) {
        this.logOperationService = logOperationService;
        if (auditHandlerChain != null) {
            auditHandlerChain.addHandler(this);
        }
    }

    /**
     * Processa o contexto de auditoria gravando a trilha técnica genérica
     * para operações de gravação (INSERT/UPDATE).
     * <p>
     * Usa {@code newValue} como referência principal (entidade inserida/atualizada)
     * ou {@code oldValue} (entidade excluída) para determinar se há entidade a logar.
     * Delegar para {@link LogOperationService#log(AuditContext)} que constrói o
     * {@link LogOperationDTO} a partir do contexto e persiste na mesma transação.
     *
     * @param context contexto de auditoria com dados da operação
     * @return {@code true} para continuar a cadeia
     */
    @Override
    public <D extends Serializable> boolean handle(AuditContext<D> context) {
        OperationType operationType = context.getOperationType();

        // Este handler trata apenas operações de gravação (INSERT/UPDATE)
        if (operationType == null
            || !OperationType.INSERT.equals(operationType.value())
            && !OperationType.UPDATE.equals(operationType.value())) {
            return true;
        }

        // Usa newValue como referência principal (entidade inserida/atualizada)
        // ou oldValue (entidade excluída) para determinar se há entidade a logar
        Object reference = context.getNewValue() != null ? context.getNewValue() : context.getOldValue();
        if (reference == null) {
            return true;
        }

        // Delega para o LogOperationService que serializa oldValue/newValue
        // para JSON e persiste o LogOperation
        LogOperationDTO log = logOperationService.log(context);
        if (log != null) {
            context.setLogOperationId(log.getId());
        }
        return true;
    }
}
