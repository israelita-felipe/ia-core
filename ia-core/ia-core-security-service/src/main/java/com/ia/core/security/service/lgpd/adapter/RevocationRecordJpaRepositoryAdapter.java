package com.ia.core.security.service.lgpd.adapter;

import com.ia.core.security.model.lgpd.RevocationRecord;
import com.ia.core.security.service.lgpd.RevocationRecordRepository;
import com.ia.core.security.service.lgpd.port.RevocationRecordRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Adaptador JPA da porta {@link RevocationRecordRepositoryPort}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see RevocationRecordRepositoryPort
 */
@Component
public class RevocationRecordJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<RevocationRecord, RevocationRecordRepository>
    implements RevocationRecordRepositoryPort {

  /**
   * @param jpaRepository repositório Spring Data subjacente
   */
  public RevocationRecordJpaRepositoryAdapter(RevocationRecordRepository jpaRepository) {
    super(jpaRepository);
  }

  @Override
  public List<RevocationRecord> findByDataSubjectId(String dataSubjectId) {
    return getJpaRepository().findByDataSubjectId(dataSubjectId);
  }

  @Override
  public List<RevocationRecord> findByNotificationStatus(RevocationRecord.NotificationStatus status) {
    return getJpaRepository().findByNotificationStatus(status);
  }
}
