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
 * Handler de gravação de operações de exclusão (DELETE) na cadeia de
 * responsabilidade de auditoria.
 * <p>
 * Delega a gravação da trilha técnica genérica ({@link LogOperation}) para a
 * porta de persistência ({@link LogOperationRepositoryPort}) e seta o
 * {@code logOperationId} gerado no {@link AuditContext}, permitindo que o
 * handler LGPD subsequente correlacione o registro de conformidade com o log
 * genérico.
 * <p>
 * Este handler processa apenas operações de exclusão ({@link OperationType#DELETE}).
 * Operações de gravação ({@link OperationType#INSERT}/{@link OperationType#UPDATE})
 * são delegadas ao {@link LogOperationSaveHandler} e operações de leitura
 * ({@link OperationType#READ}) aos handlers específicos
 * ({@link LogOperationReadHandler} e {@link LogOperationListHandler}).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuditHandler
 * @see AuditContext
 * @see LogOperation
 * @see LogOperationRepositoryPort
 * @see AuditHandlerChain
 * @see LogOperationSaveHandler
 * @see LogOperationReadHandler
 * @see LogOperationListHandler
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class LogOperationDeleteHandler implements AuditHandler {

    private final LogOperationService logOperationService;

    public LogOperationDeleteHandler(LogOperationService logOperationService,
                                     AuditHandlerChain auditHandlerChain) {
        this.logOperationService = logOperationService;
        if (auditHandlerChain != null) {
            auditHandlerChain.addHandler(this);
        }
    }

    /**
     * Processa o contexto de auditoria gravando a trilha técnica genérica
     * para operações de exclusão (DELETE).
     * <p>
     * Usa {@code oldValue} como referência principal (entidade excluída) para
     * determinar se há entidade a logar. Delegar para
     * {@link LogOperationService#log(AuditContext)} que constrói o
     * {@link LogOperationDTO} a partir do contexto e persiste na mesma transação.
     *
     * @param context contexto de auditoria com dados da operação
     * @return {@code true} para continuar a cadeia
     */
    @Override
    public <D extends Serializable> boolean handle(AuditContext<D> context) {
        OperationType operationType = context.getOperationType();

        // Este handler trata apenas operações de exclusão (DELETE)
        if (operationType == null || !OperationType.DELETE.equals(operationType.value())) {
            return true;
        }

        // Para DELETE, usa oldValue como referência (entidade excluída)
        Object reference = context.getOldValue();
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
