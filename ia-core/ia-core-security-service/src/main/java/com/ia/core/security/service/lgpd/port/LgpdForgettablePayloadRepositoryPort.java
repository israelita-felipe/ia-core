package com.ia.core.security.service.lgpd.port;

import com.ia.core.security.model.lgpd.LgpdForgettablePayload;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;

/**
 * Porta de persistência de {@link LgpdForgettablePayload}.
 * <p>
 * Define o contrato de acesso a dados do agregado sem expor detalhes de JPA.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdForgettablePayload
 */
public interface LgpdForgettablePayloadRepositoryPort extends RepositoryPort<LgpdForgettablePayload, Long> {

  List<LgpdForgettablePayload> findByDataSubjectId(String dataSubjectId);
  List<LgpdForgettablePayload> findByProcessingStatus(
      LgpdForgettablePayload.ProcessingStatus status);
}
