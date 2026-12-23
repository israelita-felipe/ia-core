package com.ia.core.security.service.lgpd.port;

import com.ia.core.security.model.lgpd.LgpdConsent;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência de {@link LgpdConsent}.
 * <p>
 * Define o contrato de acesso a dados do agregado sem expor detalhes de JPA.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdConsent
 */
public interface LgpdConsentRepositoryPort extends RepositoryPort<LgpdConsent, Long> {

  List<LgpdConsent> findByDataSubjectId(String dataSubjectId);
  Optional<LgpdConsent> findByDataSubjectIdAndConsentStatus(String dataSubjectId,
                                                     LgpdConsent.ConsentStatus consentStatus);
}
