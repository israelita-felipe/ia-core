package com.ia.core.security.lgpd.repository;

import com.ia.core.security.lgpd.model.LgpdForgettablePayload;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório para entidade {@link LgpdForgettablePayload}.
 * <p>
 * Fornece operações para gerenciamento de dados esquecíveis conforme
 * Artigo 18, inciso IV da LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdForgettablePayload
 * @see BaseEntityRepository
 */
@Repository
public interface LgpdForgettablePayloadRepository extends BaseEntityRepository<LgpdForgettablePayload>,
    JpaSpecificationExecutor<LgpdForgettablePayload> {

  /**
   * Busca payloads esquecíveis por titular de dados.
   *
   * @param dataSubjectId identificador do titular
   * @return lista de payloads
   */
  List<LgpdForgettablePayload> findByDataSubjectId(@Param("dataSubjectId") String dataSubjectId);

  /**
   * Busca payloads por status de processamento.
   *
   * @param status status de processamento
   * @return lista de payloads
   */
  List<LgpdForgettablePayload> findByProcessingStatus(
      @Param("status") com.ia.core.security.lgpd.model.LgpdForgettablePayload.ProcessingStatus status);
}
