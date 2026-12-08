package com.ia.core.security.lgpd.service;

import com.ia.core.security.lgpd.model.LgpdAuditAccess;
import com.ia.core.security.lgpd.model.LgpdAuditAccess.OperationType;
import com.ia.core.security.lgpd.repository.LgpdAuditAccessRepository;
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
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditAccess
 * @see LgpdAuditAccessRepository
 */
@Service
public class LgpdAuditService {

  private final LgpdAuditAccessRepository auditRepository;

  public LgpdAuditService(LgpdAuditAccessRepository auditRepository) {
    this.auditRepository = auditRepository;
  }

  /**
   * Registra uma operação de tratamento de dados pessoais no log de auditoria.
   *
   * @param userId         identificador do usuário
   * @param operation      tipo de operação
   * @param dataAffected   dados afetados
   * @param legalBasis     base legal para a operação
   * @param executionContext contexto de execução
   * @param sourceIp       endereço IP de origem
   * @return registro de auditoria criado
   */
  @Transactional
  public LgpdAuditAccess logOperation(String userId, OperationType operation,
                                      String dataAffected, String legalBasis,
                                      String executionContext, String sourceIp) {
    LgpdAuditAccess record = new LgpdAuditAccess(
        userId, operation, dataAffected, legalBasis, executionContext, sourceIp);
    return auditRepository.save(record);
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
    return auditRepository.findByOperation(operation);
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
          record.getOperation(), record.getLegalBasis(), record.getExecutionContext()));
    }
    return sb.toString();
  }
}
