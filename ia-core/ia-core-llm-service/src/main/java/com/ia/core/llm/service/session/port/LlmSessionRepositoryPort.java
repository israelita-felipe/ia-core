package com.ia.core.llm.service.session.port;

import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.llm.model.session.LlmSessionStatus;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência de {@link LlmSession}.
 * <p>
 * Define o contrato de acesso a dados do agregado sem expor detalhes de JPA.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmSession
 */
public interface LlmSessionRepositoryPort extends RepositoryPort<LlmSession, Long> {

  Optional<LlmSession> findBySessionId(String sessionId);
  List<LlmSession> findByUsuarioId(String usuarioId);
  List<LlmSession> findByStatus(LlmSessionStatus status);
  boolean existsBySessionId(String sessionId);
}
