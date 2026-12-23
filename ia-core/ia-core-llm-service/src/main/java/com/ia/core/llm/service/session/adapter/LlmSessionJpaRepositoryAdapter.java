package com.ia.core.llm.service.session.adapter;

import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.llm.model.session.LlmSessionRepository;
import com.ia.core.llm.model.session.LlmSessionStatus;
import com.ia.core.llm.service.session.port.LlmSessionRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA da porta {@link LlmSessionRepositoryPort}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmSessionRepositoryPort
 */
@Component
public class LlmSessionJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<LlmSession, LlmSessionRepository>
    implements LlmSessionRepositoryPort {

  /**
   * @param jpaRepository repositório Spring Data subjacente
   */
  public LlmSessionJpaRepositoryAdapter(LlmSessionRepository jpaRepository) {
    super(jpaRepository);
  }

  @Override
  public Optional<LlmSession> findBySessionId(String sessionId) {
    return getJpaRepository().findBySessionId(sessionId);
  }

  @Override
  public List<LlmSession> findByUsuarioId(String usuarioId) {
    return getJpaRepository().findByUsuarioId(usuarioId);
  }

  @Override
  public List<LlmSession> findByStatus(LlmSessionStatus status) {
    return getJpaRepository().findByStatus(status);
  }

  @Override
  public boolean existsBySessionId(String sessionId) {
    return getJpaRepository().existsBySessionId(sessionId);
  }
}
