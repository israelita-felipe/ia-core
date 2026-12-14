package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType;
import com.ia.core.security.service.log.operation.AuditRecord;
import com.ia.core.security.service.log.operation.AuditSink;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Serviço para auditoria de operações de tratamento de dados pessoais conforme
 * Artigo 37 da LGPD (registro de operações).
 * <p>
 * Fornece métodos para registrar operações de tratamento e consultar
 * registros de auditoria para relatórios de conformidade.
 * <p>
 * A escrita é delegada para {@link AuditSink} (decorado quando LGPD habilitado),
 * garantindo coordenação entre trilha técnica genérica e trilha de conformidade LGPD.
 * <p>
 * <b>Não dispara listeners de {@link com.ia.core.security.service.log.operation.LogOperationService}.</b>
 * O caminho de escrita para a trilha genérica usa {@link AuditSink}
 * ({@link com.ia.core.security.service.log.operation.JdbcLogOperationAuditSink}),
 * sem {@code ThreadLocal} nem listeners {@code AFTER_PERSIST/UPDATE/DELETE}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditAccess
 * @see LgpdAuditAccessRepository
 * @see AuditSink
 * @see com.ia.core.security.service.log.operation.AuditRecord
 */
@Service
public class LgpdAuditService {

    private final LgpdAuditAccessRepository auditRepository;
    private final com.ia.core.security.service.log.operation.AuditSink auditSink;

    public LgpdAuditService(LgpdAuditAccessRepository auditRepository,
                            com.ia.core.security.service.log.operation.AuditSink auditSink) {
        this.auditRepository = auditRepository;
        this.auditSink = auditSink;
    }

    /**
     * Resolve o nome do usuário autenticado no contexto de segurança Spring.
     *
     * @return nome do usuário ou "anonymous" se não houver autenticação ativa
     */
    private static String resolveUserName() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        var principal = authentication.getPrincipal();
        if (principal instanceof UserDetails ud) {
            return ud.getUsername();
        }
        return String.valueOf(principal);
    }

    /**
     * Registra uma operação de tratamento de dados pessoais no log de auditoria.
     * <p>
     * Delegado para {@link AuditSink} que coordena escrita dupla:
     * trilha técnica genérica + trilha LGPD (quando personalDataProcessing=true).
     * <p>
     * Os campos {@code userName} e {@code userCode} da {@link LogOperation}
     * genérica são preenchidos a partir do contexto de segurança para evitar
     * violação de constraint {@code NOT NULL}.
     *
     * @param userId           identificador do usuário
     * @param operation        tipo de operação LGPD
     * @param dataAffected     dados afetados
     * @param legalBasis       base legal para a operação
     * @param executionContext contexto de execução
     * @param sourceIp         endereço IP de origem
     * @return ID do log genérico persistido
     */
    @Transactional
    public Long logOperation(String userId, OperationType operation,
                             String dataAffected, String legalBasis,
                             String executionContext, String sourceIp) {
        String userName = resolveUserName();
        com.ia.core.security.service.log.operation.AuditRecord record =
            com.ia.core.security.service.log.operation.AuditRecord.lgpd(
                userName, userName, userId, operation, null, null, null, null,
                null, legalBasis, dataAffected, executionContext, sourceIp,
                LocalDateTime.now());
        return auditSink.record(record);
    }

    /**
     * Busca registros de auditoria por usuário.
     *
     * @param userId identificador do usuário
     * @return lista de registros
     */
    @Transactional(readOnly = true)
    public List<LgpdAuditAccess> getAuditByUser(String userId) {
        return auditRepository.findByUserId(userId);
    }

    /**
     * Busca registros de auditoria por tipo de operação.
     *
     * @param operation tipo de operação
     * @return lista de registros
     */
    @Transactional(readOnly = true)
    public List<LgpdAuditAccess> getAuditByOperation(OperationType operation) {
        return auditRepository.findByOperacao(operation);
    }

    /**
     * Busca registros de auditoria em um período de tempo.
     *
     * @param start data inicial
     * @param end   data final
     * @return lista de registros
     */
    @Transactional(readOnly = true)
    public List<LgpdAuditAccess> getAuditByPeriod(LocalDateTime start, LocalDateTime end) {
        return auditRepository.findByOperationTimestampBetween(start, end);
    }

    /**
     * Gera relatório de operações de tratamento (ROPA) para o período especificado.
     *
     * @param start data inicial
     * @param end   data final
     * @return relatório ROPA em formato de texto
     */
    @Transactional(readOnly = true)
    public String generateRopaReport(LocalDateTime start, LocalDateTime end) {
        List<LgpdAuditAccess> records = getAuditByPeriod(start, end);
        StringBuilder sb = new StringBuilder();
        sb.append("Relatório de Operações de Tratamento (ROPA)\n");
        sb.append("Período: ").append(start).append(" a ").append(end).append("\n");
        sb.append("Total de operações: ").append(records.size()).append("\n\n");
        for (LgpdAuditAccess record : records) {
            sb.append(String.format("%s | %s | %s | %s | %s%n",
                record.getOperationTimestamp(), record.getUserId(),
                record.getOperacao(), record.getLegalBasis(), record.getExecutionContext()));
        }
        return sb.toString();
    }
}