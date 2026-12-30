package com.ia.core.security.service.jwt.port;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.service.port.RepositoryPort;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência para {@link JwtTokenRecord}.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de
 * tokens JWT, sem expor detalhes de JPA/Hibernate. A identificação da
 * entidade é {@code Long} (TSID), conforme {@link JwtTokenRecord} estende
 * {@link com.ia.core.model.BaseEntity}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see RepositoryPort
 * @see JwtTokenRecord
 * @see JwtTokenRecordRepository
 */
public interface JwtTokenRecordRepositoryPort extends RepositoryPort<JwtTokenRecord, Long> {

    /**
     * Busca registro por JWT ID (jti).
     *
     * @param jti JWT ID (claim "jti")
     * @return registro se encontrado
     */
    Optional<JwtTokenRecord> findByJti(String jti);

    /**
     * Busca registros por subject (claim "sub").
     *
     * @param sub subject do token
     * @return lista de registros
     */
    List<JwtTokenRecord> findBySub(String sub);

    /**
     * Busca registros por subject e status.
     *
     * @param sub    subject do token
     * @param status status do token
     * @return lista de registros
     */
    List<JwtTokenRecord> findBySubAndStatus(String sub, JwtTokenStatus status);

    /**
     * Busca registros por clientId.
     *
     * @param clientId ID do cliente OAuth2
     * @return lista de registros
     */
    List<JwtTokenRecord> findByClientId(String clientId);

    /**
     * Busca registros por status.
     *
     * @param status status do token
     * @return lista de registros
     */
    List<JwtTokenRecord> findByStatus(JwtTokenStatus status);

    /**
     * Busca registros com expiração anterior ao instante informado.
     *
     * @param exp instante de expiração limite
     * @return lista de registros
     */
    List<JwtTokenRecord> findByExpBefore(Instant exp);
}
