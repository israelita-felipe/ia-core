package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.Serializable;

import static com.ia.core.security.service.lgpd.AbstractLogOperationHandler.mapOperationType;
import static com.ia.core.security.service.lgpd.AbstractLogOperationHandler.toJson;
import static com.ia.core.security.service.lgpd.AbstractLogOperationHandler.toJsonIfNotString;

/**
 * Handler gen\u00e9rico da cadeia de responsabilidade de auditoria (LEGADO).
 * <p>
 * {@code Deprecated}: substitu\u00eddo pelos handlers específicos
 * {@link LogOperationSaveHandler} (INSERT/UPDATE), {@link LogOperationDeleteHandler}
 * (DELETE), {@link LogOperationReadHandler} (READ ITEM) e
 * {@link LogOperationListHandler} (READ LIST). Mantido somente para
 * compatibilidade de testes unit\u00e1rios que o exercitam isoladamente.
 * <p>
 * N\u00e3o \u00e9 mais anotado com {@link Component} para n\u00e3o ser auto-registrado
 * na {@link AuditHandlerChain} por component-scan, evitando grava\u00e7\u00e3o
 * duplicada de {@link LogOperation} junto aos handlers divididos por opera\u00e7\u00e3o.
 *
 * @author Israel Ara\u00fajo
 * @since 1.0.0
 * @deprecated Use {@link LogOperationSaveHandler}, {@link LogOperationDeleteHandler},
 *             {@link LogOperationReadHandler} ou {@link LogOperationListHandler} em vez deste.
 * @see AuditHandler
 * @see AuditContext
 * @see LogOperation
 * @see LogOperationRepositoryPort
 * @see AuditHandlerChain
 */
@Deprecated
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LogOperationHandler implements AuditHandler {

    private final LogOperationService logOperationService;

    public LogOperationHandler(LogOperationService logOperationService,
                               AuditHandlerChain auditHandlerChain) {
        this.logOperationService = logOperationService;
        if (auditHandlerChain != null) {
            auditHandlerChain.addHandler(this);
        }
    }

    /**
     * Processa o contexto de auditoria gravando a trilha técnica genérica.
     * <p>
     * Para operações de leitura ({@link OperationType#READ}) grava a
     * trilha técnica com {@code newValue} (DTO lido, quando disponível) e sem
     * {@code oldValue}, permitindo que a view de auditoria exiba leituras
     * a partir de {@link LogOperation}. Nas demais operações, delega para
     * {@link LogOperationService#log(AuditContext)} que constrói o
     * {@link LogOperationDTO} a partir do contexto (usando oldValue/newValue
     * com a semântica: INSERT=newValue, UPDATE=oldValue+newValue, DELETE=oldValue)
     * e persiste na mesma transação.
     *
     * @param context contexto de auditoria com dados da operação
     * @return {@code true} para continuar a cadeia
     */
    @Override
    public <D extends Serializable> boolean handle(AuditContext<D> context) {
        OperationType operationType = context.getOperationType();

        if (operationType != null && OperationType.READ.equals(operationType.value())) {
            // Leitura: constroi LogOperation manualmente e grava com
            // transacao independente (@TransactionalWriteIndependent).
            OperationEnum operation = mapOperationType(context.getOperationType());
            LogOperationDTO log = LogOperationDTO.builder()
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
            LogOperationDTO saved = logOperationService.logRead(log);
            if (saved != null) {
                context.setLogOperationId(saved.getId());
            }
            return true;
        }

        // Usa newValue como referência principal (entidade inserida/atualizada)
        // ou oldValue (entidade excluída) para determinar se há entidade a logar
        Object reference = context.getNewValue() != null ? context.getNewValue() : context.getOldValue();
        if (reference == null) {
            return false;
        }

        // Constrói LogOperationDTO manualmente e delega para
        // LogOperationService.log(LogOperationDTO)
        OperationEnum operation = mapOperationType(context.getOperationType());
        LogOperationDTO log = LogOperationDTO.builder()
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
        LogOperationDTO saved = logOperationService.log(log);
        if (saved != null) {
            context.setLogOperationId(saved.getId());
        }
        return true;
    }
}
