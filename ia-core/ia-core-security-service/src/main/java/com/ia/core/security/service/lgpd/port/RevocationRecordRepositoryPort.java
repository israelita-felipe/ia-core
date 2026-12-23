package com.ia.core.security.service.lgpd.port;

import com.ia.core.security.model.lgpd.RevocationRecord;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;

/**
 * Porta de persistência de {@link RevocationRecord}.
 * <p>
 * Define o contrato de acesso a dados do agregado sem expor detalhes de JPA.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see RevocationRecord
 */
public interface RevocationRecordRepositoryPort extends RepositoryPort<RevocationRecord, Long> {

  List<RevocationRecord> findByDataSubjectId(String dataSubjectId);
  List<RevocationRecord> findByNotificationStatus(
      RevocationRecord.NotificationStatus status);
}
