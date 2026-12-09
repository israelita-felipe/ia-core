package com.ia.core.security.lgpd.repository;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositório para entidade {@link LgpdAuditAccess}.
 * <p>
 * Fornece operações de consulta para auditoria de tratamento de dados
 * pessoais conforme Artigo 37 da LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditAccess
 * @see BaseEntityRepository
 */
@Repository
public interface LgpdAuditAccessRepository extends BaseEntityRepository<LgpdAuditAccess>,
    JpaSpecificationExecutor<LgpdAuditAccess> {

  /**
   * Busca registros de auditoria por usuário.
   *
   * @param userId identificador do usuário
   * @return lista de registros
   */
  List<LgpdAuditAccess> findByUserId(@Param("userId") String userId);

  /**
   * Busca registros de auditoria por tipo de operação.
   *
   * @param operation tipo de operação
   * @return lista de registros
   */
  List<LgpdAuditAccess> findByOperation(@Param("operation") com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType operation);

  /**
   * Busca registros de auditoria em um período de tempo.
   *
   * @param start data inicial
   * @param end   data final
   * @return lista de registros
   */
  List<LgpdAuditAccess> findByOperationTimestampBetween(
      @Param("start") LocalDateTime start,
      @Param("end") LocalDateTime end);
}
