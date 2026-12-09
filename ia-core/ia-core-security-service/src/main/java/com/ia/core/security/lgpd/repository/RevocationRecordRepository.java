package com.ia.core.security.lgpd.repository;

import com.ia.core.security.model.lgpd.RevocationRecord;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório para entidade {@link RevocationRecord}.
 * <p>
 * Gerencia registros de propagação de revogação de consentimento a
 * terceiros e processadores.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see RevocationRecord
 * @see BaseEntityRepository
 */
@Repository
public interface RevocationRecordRepository extends BaseEntityRepository<RevocationRecord>,
    JpaSpecificationExecutor<RevocationRecord> {

  /**
   * Busca registros de revogação por titular de dados.
   *
   * @param dataSubjectId identificador do titular
   * @return lista de registros
   */
  List<RevocationRecord> findByDataSubjectId(@Param("dataSubjectId") String dataSubjectId);

  /**
   * Busca registros por status de notificação.
   *
   * @param status status de notificação
   * @return lista de registros
   */
  List<RevocationRecord> findByNotificationStatus(
      @Param("status") com.ia.core.security.model.lgpd.RevocationRecord.NotificationStatus status);
}
