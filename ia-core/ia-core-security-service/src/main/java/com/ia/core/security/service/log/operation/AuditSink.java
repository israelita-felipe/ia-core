package com.ia.core.security.service.log.operation;

/**
 * Porta de escrita de auditoria (padrão Port/Adapter).
 * <p>
 * Desacopla escritores de trilha de auditoria do agregado concreto.
 * Implementações: {@link JdbcLogOperationAuditSink} (genérico),
 * {@link com.ia.core.security.service.lgpd.LgpdAuditSinkDecorator} (LGPD).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuditRecord
 * @see JdbcLogOperationAuditSink
 * @see com.ia.core.security.service.lgpd.LgpdAuditSinkDecorator
 */
public interface AuditSink {

    /**
     * Persiste a trilha correspondente ao registro.
     *
     * @param record registro de auditoria a persistir
     * @return id do log genérico persistido (nullable quando não aplicável, ex.: LGPD avulso)
     */
    Long record(AuditRecord record);
}