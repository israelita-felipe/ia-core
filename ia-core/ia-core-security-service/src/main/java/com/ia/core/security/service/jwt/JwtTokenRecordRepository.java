package com.ia.core.security.service.jwt;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório para entidade {@link JwtTokenRecord}.
 * <p>
 * Fornece operações de consulta para registro de tokens JWT
 * com suporte a revogação, renovação e validação offline.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRecord
 * @see BaseEntityRepository
 */
@Repository
public interface JwtTokenRecordRepository extends BaseEntityRepository<JwtTokenRecord>, JpaSpecificationExecutor<JwtTokenRecord> {

    /**
     * Busca registro por JWT ID (jti).
     *
     * @param jti JWT ID (claim "jti")
     * @return registro se encontrado
     */
    Optional<JwtTokenRecord> findByJti(@Param("jti") String jti);

    /**
     * Busca registros por subject (claim "sub").
     *
     * @param sub Subject (claim "sub")
     * @return lista de registros
     */
    List<JwtTokenRecord> findBySub(@Param("sub") String sub);

    /**
     * Busca registros por clientId.
     *
     * @param clientId ID do cliente OAuth2
     * @return lista de registros
     */
    List<JwtTokenRecord> findByClientId(@Param("clientId") String clientId);

    /**
     * Busca registros por status.
     *
     * @param status status do token
     * @return lista de registros
     */
    List<JwtTokenRecord> findByStatus(@Param("status") com.ia.core.security.model.jwt.JwtTokenStatus status);

    /**
     * Busca registros expirados antes da data informada.
     *
     * @param exp data de expiração limite
     * @return lista de registros
     */
    List<JwtTokenRecord> findByExpBefore(@Param("exp") java.time.Instant exp);

    /**
     * Busca registros por subject e status.
     *
     * @param sub subject
     * @param status status do token
     * @return lista de registros
     */
    List<JwtTokenRecord> findBySubAndStatus(@Param("sub") String sub, @Param("status") com.ia.core.security.model.jwt.JwtTokenStatus status);

    /**
     * Busca registro por subject e JWT ID.
     *
     * @param sub subject
     * @param jti JWT ID
     * @return registro se encontrado
     */
    Optional<JwtTokenRecord> findBySubAndJti(@Param("sub") String sub, @Param("jti") String jti);

    /**
     * Conta registros por status.
     *
     * @param status status do token
     * @return contagem
     */
    long countByStatus(@Param("status") com.ia.core.security.model.jwt.JwtTokenStatus status);

    /**
     * Conta registros expirados antes da data informada.
     *
     * @param exp data de expiração limite
     * @return contagem
     */
    long countByExpBefore(@Param("exp") java.time.Instant exp);
}
