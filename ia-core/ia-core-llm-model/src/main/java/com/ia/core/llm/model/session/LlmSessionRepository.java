package com.ia.core.llm.model.session;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório para {@link LlmSession}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Repository
public interface LlmSessionRepository
    extends JpaRepository<LlmSession, Long>, JpaSpecificationExecutor<LlmSession> {

    /**
     * Busca uma sessão pelo session ID.
     *
     * @param sessionId identificador da sessão
     * @return Optional com a LlmSession encontrada
     */
    Optional<LlmSession> findBySessionId(String sessionId);

    /**
     * Lista todas as sessões de um usuário.
     *
     * @param usuarioId ID do usuário
     * @return lista de sessões
     */
    List<LlmSession> findByUsuarioId(String usuarioId);

    /**
     * Lista todas as sessões com um status específico.
     *
     * @param status status da sessão
     * @return lista de sessões
     */
    List<LlmSession> findByStatus(LlmSessionStatus status);

    /**
     * Verifica se existe uma sessão com o session ID informado.
     *
     * @param sessionId identificador da sessão
     * @return {@code true} se existir
     */
    boolean existsBySessionId(String sessionId);
}
