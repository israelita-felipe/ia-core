package com.ia.core.security.service.lgpd.adapter;

import com.ia.core.security.model.lgpd.LgpdForgettablePayload;
import com.ia.core.security.service.lgpd.LgpdForgettablePayloadRepository;
import com.ia.core.security.service.lgpd.port.LgpdForgettablePayloadRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Adaptador JPA da porta {@link LgpdForgettablePayloadRepositoryPort}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdForgettablePayloadRepositoryPort
 */
@Component
public class LgpdForgettablePayloadJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<LgpdForgettablePayload, LgpdForgettablePayloadRepository>
    implements LgpdForgettablePayloadRepositoryPort {

  /**
   * @param jpaRepository repositório Spring Data subjacente
   */
  public LgpdForgettablePayloadJpaRepositoryAdapter(LgpdForgettablePayloadRepository jpaRepository) {
    super(jpaRepository);
  }

  @Override
  public List<LgpdForgettablePayload> findByDataSubjectId(String dataSubjectId) {
    return getJpaRepository().findByDataSubjectId(dataSubjectId);
  }

  @Override
  public List<LgpdForgettablePayload> findByProcessingStatus(LgpdForgettablePayload.ProcessingStatus status) {
    return getJpaRepository().findByProcessingStatus(status);
  }
}
