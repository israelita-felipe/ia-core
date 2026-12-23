package com.ia.core.security.service.lgpd.adapter;

import com.ia.core.security.model.lgpd.LgpdConsent;
import com.ia.core.security.service.lgpd.LgpdConsentRepository;
import com.ia.core.security.service.lgpd.port.LgpdConsentRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA da porta {@link LgpdConsentRepositoryPort}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdConsentRepositoryPort
 */
@Component
public class LgpdConsentJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<LgpdConsent, LgpdConsentRepository>
    implements LgpdConsentRepositoryPort {

  /**
   * @param jpaRepository repositório Spring Data subjacente
   */
  public LgpdConsentJpaRepositoryAdapter(LgpdConsentRepository jpaRepository) {
    super(jpaRepository);
  }

  @Override
  public List<LgpdConsent> findByDataSubjectId(String dataSubjectId) {
    return getJpaRepository().findByDataSubjectId(dataSubjectId);
  }

  @Override
  public Optional<LgpdConsent> findByDataSubjectIdAndConsentStatus(String dataSubjectId, LgpdConsent.ConsentStatus consentStatus) {
    return getJpaRepository().findByDataSubjectIdAndConsentStatus(dataSubjectId, consentStatus);
  }
}
