package com.ia.core.security.service.jwt;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;

import java.time.Instant;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de registro de tokens JWT emitidos.
 * <p>
 * Fornece operações de consulta e atualização de registros de token
 * ({@link JwtTokenRecord}) para suporte a revogação, rotação e validação
 * offline. Implementado por {@code JwtTokenRegistryService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRecord
 * @see JwtTokenStatus
 * @see JwtTokenRecordRepository
 */
public interface JwtTokenRegistry {

    /**
     * Registra um token emitido com status {@code ACTIVE}.
     *
     * @param jti          JWT ID (claim "jti")
     * @param sub          subject (claim "sub")
     * @param clientId     ID do cliente OAuth2 (opcional)
     * @param tipo         tipo do token (ACCESS/REFRESH)
     * @param issuedAt     instante de emissão (claim "iat")
     * @param expiresAt    instante de expiração (claim "exp")
     * @param scopes       escopos do token (opcional)
     * @param tokenHash    hash SHA-256 do token para detecção de replay (opcional)
     * @param metadata     metadados extras (JSON) (opcional)
     * @return registro persistido
     */
    JwtTokenRecord register(String jti, String sub, String clientId, String tipo,
                            Instant issuedAt, Instant expiresAt, String scopes,
                            String tokenHash, String metadata);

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
     * @param sub Subject (claim "sub")
     * @return lista de registros
     */
    List<JwtTokenRecord> findBySub(String sub);

    /**
     * Revoga um token por JWT ID (jti).
     *
     * @param jti   JWT ID do token
     * @param reason motivo da revogação
     * @param by    quem revogou
     * @return {@code true} se revogou, {@code false} se já estivesse revogado/expirado
     */
    boolean revokeByJti(String jti, String reason, String by);

    /**
     * Revoga todos os tokens ativos de um subject.
     *
     * @param sub   subject dos tokens
     * @param reason motivo da revogação
     * @param by    quem revogou
     * @return quantidade de tokens revogados
     */
    int revokeBySub(String sub, String reason, String by);

    /**
     * Revoga todos os tokens ativos de um clientId.
     *
     * @param clientId ID do cliente OAuth2
     * @param reason  motivo da revogação
     * @param by      quem revogou
     * @return quantidade de tokens revogados
     */
    int revokeByClientId(String clientId, String reason, String by);

    /**
     * Revoga todos os tokens ativos que contêm o escopo informado.
     * <p>
     * Como os escopos são armazenados como JSON, a correspondência é feita por
     * contenção de substring no campo {@code scopes}.
     *
     * @param scope  escopo a ser revogado
     * @param reason motivo da revogação
     * @param by     quem revogou
     * @return quantidade de tokens revogados
     */
    int revokeByScope(String scope, String reason, String by);

    /**
     * Atualiza o status de um registro.
     *
     * @param jti    JWT ID do token
     * @param status novo status
     * @return {@code true} se atualizou, {@code false} se não encontrado
     */
    boolean updateStatus(String jti, JwtTokenStatus status);

    /**
     * Marca como {@code EXPIRED} todos os tokens {@code ACTIVE} com
     * expiração anterior ao instante informado.
     *
     * @param before instante de corte (tokens com exp < before expiram)
     * @return quantidade de tokens expirados
     */
    int expireTokensBefore(Instant before);

    /**
     * Atualiza a expiracao (exp) de um token.
     *
     * @param jti     JWT ID do token
     * @param newExp  nova expiracao
     * @return {@code true} se atualizou, {@code false} se nao encontrado
     */
    boolean updateExpiration(String jti, Instant newExp);
}
