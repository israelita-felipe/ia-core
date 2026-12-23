package com.ia.core.security.service.lgpd.adapter;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.service.lgpd.LgpdAuditAccessRepository;
import com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Adaptador JPA da porta {@link LgpdAuditAccessRepositoryPort}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditAccessRepositoryPort
 */
@Component
public class LgpdAuditAccessJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<LgpdAuditAccess, LgpdAuditAccessRepository>
    implements LgpdAuditAccessRepositoryPort {

  /**
   * @param jpaRepository repositório Spring Data subjacente
   */
  public LgpdAuditAccessJpaRepositoryAdapter(LgpdAuditAccessRepository jpaRepository) {
    super(jpaRepository);
  }

  @Override
  public List<LgpdAuditAccess> findByUserId(String userId) {
    return getJpaRepository().findByUserId(userId);
  }

  @Override
  public List<LgpdAuditAccess> findByOperacao(LgpdAuditAccess.OperationType operacao) {
    return getJpaRepository().findByOperacao(operacao);
  }

  @Override
  public List<LgpdAuditAccess> findByOperationTimestampBetween(LocalDateTime inicio,
                                                               LocalDateTime fim) {
    return getJpaRepository().findByOperationTimestampBetween(inicio, fim);
  }
}
