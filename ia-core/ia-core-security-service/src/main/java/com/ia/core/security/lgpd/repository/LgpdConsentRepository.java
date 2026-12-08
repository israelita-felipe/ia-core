package com.ia.core.security.lgpd.repository;

import com.ia.core.security.lgpd.model.LgpdConsent;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositório para entidade {@link LgpdConsent}.
 * <p>
 * Fornece operações de consulta específicas para consentimentos LGPD,
 * incluindo busca por titular de dados e status de consentimento.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdConsent
 * @see BaseEntityRepository
 */
@Repository
public interface LgpdConsentRepository extends BaseEntityRepository<LgpdConsent>,
    JpaSpecificationExecutor<LgpdConsent> {

  /**
   * Busca consentimento por titular de dados e status ativo.
   *
   * @param dataSubjectId identificador do titular
   * @return consentimento ativo, se existir
   */
  Optional<LgpdConsent> findByDataSubjectIdAndConsentStatus(
      @Param("dataSubjectId") String dataSubjectId,
      @Param("consentStatus") com.ia.core.security.lgpd.model.LgpdConsent.ConsentStatus consentStatus);

  /**
   * Busca todos os consentimentos de um titular.
   *
   * @param dataSubjectId identificador do titular
   * @return lista de consentimentos
   */
  List<LgpdConsent> findByDataSubjectId(@Param("dataSubjectId") String dataSubjectId);

  /**
   * Busca consentimentos revogados após uma data.
   *
   * @param after data de referência
   * @return lista de consentimentos revogados
   */
  List<LgpdConsent> findByConsentStatusAndIndicationAtTimeAfter(
      @Param("consentStatus") com.ia.core.security.lgpd.model.LgpdConsent.ConsentStatus consentStatus,
      @Param("after") LocalDateTime after);
}
