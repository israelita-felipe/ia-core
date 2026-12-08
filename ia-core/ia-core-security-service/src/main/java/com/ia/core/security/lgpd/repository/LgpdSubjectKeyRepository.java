package com.ia.core.security.lgpd.repository;

import com.ia.core.security.lgpd.model.LgpdSubjectKey;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório para entidade {@link LgpdSubjectKey}.
 * <p>
 * Gerencia chaves de criptografia para cripto-shredding conforme LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdSubjectKey
 * @see BaseEntityRepository
 */
@Repository
public interface LgpdSubjectKeyRepository extends BaseEntityRepository<LgpdSubjectKey>,
    JpaSpecificationExecutor<LgpdSubjectKey> {

  /**
   * Busca chaves por titular de dados.
   *
   * @param dataSubjectId identificador do titular
   * @return lista de chaves
   */
  List<LgpdSubjectKey> findByDataSubjectId(@Param("dataSubjectId") String dataSubjectId);

  /**
   * Busca chaves não destruídas (dados ainda recuperáveis).
   *
   * @return lista de chaves ativas
   */
  List<LgpdSubjectKey> findByKeyDestroyed(@Param("keyDestroyed") boolean keyDestroyed);
}
