package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.service.log.operation.AuditRecord;
import com.ia.core.security.service.log.operation.AuditSink;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Decorator LGPD sobre {@link AuditSink} para coordenar escrita dupla:
 * trilha técnica genérica ({@link com.ia.core.security.service.log.operation.JdbcLogOperationAuditSink})
 * + trilha de conformidade LGPD ({@link LgpdAuditAccess}).
 * <p>
 * Sempre delega ao sink genérico; se {@link AuditRecord#personalDataProcessing()}
 * persiste também o registro LGPD correlacionado via {@code logOperationId}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuditSink
 * @see AuditRecord
 * @see LgpdAuditAccess
 * @see LgpdAuditAccessRepository
 */
@Component
@Primary
@ConditionalOnProperty(name = "ia-core.security.lgpd.enabled", havingValue = "true")
public class LgpdAuditSinkDecorator implements AuditSink {

    private final AuditSink delegate;
    private final LgpdAuditAccessRepository lgpdAuditAccessRepository;

    public LgpdAuditSinkDecorator(@Qualifier("jdbcLogOperationAuditSink") AuditSink delegate,
                                  LgpdAuditAccessRepository lgpdAuditAccessRepository) {
        this.delegate = delegate;
        this.lgpdAuditAccessRepository = lgpdAuditAccessRepository;
    }

    @Override
    @Transactional
    public Long record(AuditRecord record) {
        // 1. Sempre persiste o log genérico primeiro
        Long genId = delegate.record(record);

        // 2. Se é tratamento de dado pessoal, persiste também o registro LGPD
        if (record.personalDataProcessing()) {
            LgpdAuditAccess lgpdRecord = LgpdAuditAccess.builder()
                .userId(record.userId())
                .operacao(record.operacao())
                .dataAffected(record.dataAffected())
                .legalBasis(record.legalBasis())
                .executionContext(record.executionContext())
                .sourceIp(record.sourceIp())
                .operationTimestamp(record.timestamp() != null ? record.timestamp() : java.time.LocalDateTime.now())
                .logOperationId(genId) // Correlação fraca com o log genérico
                .build();

            lgpdAuditAccessRepository.save(lgpdRecord);
        }

        return genId;
    }
}