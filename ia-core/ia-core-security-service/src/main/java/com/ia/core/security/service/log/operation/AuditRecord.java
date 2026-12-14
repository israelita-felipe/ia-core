package com.ia.core.security.service.log.operation;

import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.lgpd.LgpdAuditAccess;

import java.time.LocalDateTime;

/**
 * DTO interno de escrita de auditoria (porta {@link AuditSink}).
 * <p>
 * Carrega ambos os enums de operação: genérico ({@link OperationEnum}) e
 * LGPD ({@link LgpdAuditAccess.OperationType}). Cada sink usa o seu.
 * <p>
 * Fábricas estáticas {@link #generic(...)} e {@link #lgpd(...)} deixam a
 * intenção explícita no ponto de chamada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuditSink
 * @see com.ia.core.security.service.log.operation.JdbcLogOperationAuditSink
 * @see com.ia.core.security.service.lgpd.LgpdAuditSinkDecorator
 */
public record AuditRecord(
    /**
     * Nome do ator (campo genérico user_name).
     */
    String userName,
    /**
     * Código do ator (campo genérico user_code).
     */
    String userCode,
    /**
     * Identificador do usuário no domínio LGPD (nullable fora de LGPD).
     */
    String userId,
    /**
     * Operação genérica (CREATE/READ/UPDATE/DELETE) — nullable fora de CRUD.
     */
    OperationEnum operation,
    /**
     * Operação LGPD (CREATE/READ/UPDATE/DELETE/EXPORT/ANONYMIZE) — nullable fora de LGPD.
     */
    LgpdAuditAccess.OperationType operacao,
    /**
     * Tipo/entidade afetada (ex.: nome da tabela ou classe).
     */
    String type,
    /**
     * Identificador do registro afetado (PK).
     */
    Long valueId,
    /**
     * Valor anterior (JSON) — apenas operações de UPDATE/DELETE.
     */
    String oldValue,
    /**
     * Valor novo (JSON) — apenas operações de CREATE/UPDATE.
     */
    String newValue,
    /**
     * Base legal LGPD (Art. 7º) — apenas quando personalDataProcessing=true.
     */
    String legalBasis,
    /**
     * Dados pessoais afetados — apenas quando personalDataProcessing=true.
     */
    String dataAffected,
    /**
     * Contexto de execução (módulo, funcionalidade, etc.).
     */
    String executionContext,
    /**
     * IP de origem.
     */
    String sourceIp,
    /**
     * Timestamp da operação.
     */
    LocalDateTime timestamp,
    /**
     * Flag: se true, o registro é tratamento de dado pessoal (dispara persistência LGPD no decorator).
     */
    boolean personalDataProcessing
) {

    /**
     * Fábrica para registro de trilha técnica genérica (CREATE/READ/UPDATE/DELETE).
     * <p>
     * operation = enum genérico; operacao = null; personalDataProcessing = false.
     */
    public static AuditRecord generic(String userName, String userCode,
                                      OperationEnum operation, String type,
                                      Long valueId, String oldValue, String newValue,
                                      LocalDateTime timestamp) {
        return new AuditRecord(userName, userCode, null, operation, null,
            type, valueId, oldValue, newValue, null, null, null, null, timestamp, false);
    }

    /**
     * Fábrica para registro de tratamento de dado pessoal (LGPD).
     * <p>
     * operation = null (ou genérico se originado de CRUD); operacao = enum LGPD;
     * personalDataProcessing = true; campos LGPD preenchidos.
     */
    public static AuditRecord lgpd(String userName, String userCode, String userId,
                                   LgpdAuditAccess.OperationType operacao,
                                   OperationEnum operation, String type,
                                   Long valueId, String oldValue, String newValue,
                                   String legalBasis, String dataAffected,
                                   String executionContext, String sourceIp,
                                   LocalDateTime timestamp) {
        return new AuditRecord(userName, userCode, userId, operation, operacao,
            type, valueId, oldValue, newValue, legalBasis, dataAffected,
            executionContext, sourceIp, timestamp, true);
    }
}