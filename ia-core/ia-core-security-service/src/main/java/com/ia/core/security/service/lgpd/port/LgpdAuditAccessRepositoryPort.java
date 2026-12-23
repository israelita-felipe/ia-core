package com.ia.core.security.service.lgpd.port;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.service.port.RepositoryPort;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Porta de persistência de {@link LgpdAuditAccess}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditAccess
 */
public interface LgpdAuditAccessRepositoryPort extends RepositoryPort<LgpdAuditAccess, Long> {

  /**
   * @param userId identificador do usuário
   * @return registros do usuário
   */
  List<LgpdAuditAccess> findByUserId(String userId);

  /**
   * @param operacao tipo de operação LGPD
   * @return registros da operação
   */
  List<LgpdAuditAccess> findByOperacao(LgpdAuditAccess.OperationType operacao);

  /**
   * @param inicio início do período
   * @param fim    fim do período
   * @return registros no período
   */
  List<LgpdAuditAccess> findByOperationTimestampBetween(LocalDateTime inicio, LocalDateTime fim);
}
