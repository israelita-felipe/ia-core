package com.ia.core.security.service.log.operation;

import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.model.SecurityModel;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Implementação de {@link AuditSink} para persistência da trilha técnica genérica
 * ({@link LogOperation}) via porta de repositório existente.
 * <p>
 * Comportamento idêntico ao {@link com.ia.core.security.service.log.operation.LogOperationService}
 * atual, mas sem {@code ThreadLocal} / listeners — apenas persistência pura.
 * O decorator LGPD ({@link com.ia.core.security.service.lgpd.LgpdAuditSinkDecorator})
 * envolve esta implementação para coordenar escrita dupla.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuditSink
 * @see AuditRecord
 * @see LogOperationRepositoryPort
 * @see com.ia.core.security.service.lgpd.LgpdAuditSinkDecorator
 */
@Component
public class JdbcLogOperationAuditSink implements AuditSink {

    private final LogOperationRepositoryPort logOperationRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public JdbcLogOperationAuditSink(LogOperationRepositoryPort logOperationRepository) {
        this.logOperationRepository = logOperationRepository;
    }

    @Override
    @Transactional
    public Long record(AuditRecord record) {
        LogOperation entity = mapToEntity(record);
        entity = logOperationRepository.save(entity);
        entityManager.flush();
        return entity.getId();
    }

    /**
     * Mapeia {@link AuditRecord} para entidade {@link LogOperation}.
     * Espelha o builder do {@code LogOperationHandler} da cadeia de auditoria,
     * sem {@code ThreadLocal} nem listeners.
     */
    private LogOperation mapToEntity(AuditRecord record) {
        LogOperation entity = new LogOperation();
        entity.setUserName(record.userName());
        entity.setUserCode(record.userCode());
        entity.setValueId(record.valueId());
        entity.setType(record.type());
        entity.setOldValue(record.oldValue());
        entity.setNewValue(record.newValue());
        entity.setDateTimeOperation(record.timestamp() != null ? record.timestamp() : LocalDateTime.now());
        entity.setOperation(record.operation());
        return entity;
    }
}