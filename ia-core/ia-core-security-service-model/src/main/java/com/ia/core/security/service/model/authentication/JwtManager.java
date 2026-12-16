package com.ia.core.security.service.model.authentication;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.util.Collection;

/**
 * Interface que define o contrato para gerenciamento de JWT.
 * <p>
 * Respons\u00e1vel por gerenciar as funcionalidades relacionadas a JwtManager
 * dentro do sistema: gera\u00e7\u00e3o de tokens de acesso e de refresh, extra\u00e7\u00e3o
 * de claims (c\u00f3digo do usu\u00e1rio, nome do usu\u00e1rio e funcionalidades)
 * e valida\u00e7\u00e3o de tokens JWT.
 * <p>
 * Cont\u00e9m m\u00e9todos {@code default} que delegam para {@link JwtUtil},
 * centralizando a lógica de baixo nível de manipulação de JJWT e reduzindo
 * a duplicação de código nas implementações concretas.
 * <p>
 * A interface est\u00e1 localizada em {@code security-service-model} para que
 * possa ser usada tanto pela camada service quanto pela camada view sem
 * depender de classes concretas de outras camadas.
 *
 * @author Israel Araújo
 * @since 1.0
 * @see JwtUtil
 * @see JwtCoreManager
 * @see JwtCoreViewManager
 */
public interface JwtManager {


    /**
     * Gera um token JWT de acesso com as funcionalidades do usuário.
     *
     * @param userCode         código do usuário (subject do token)
     * @param userName         nome do usuário
     * @param expiration       tempo de expiração em milissegundos
     * @param functionalities  lista de funcionalidades/privilégios do usuário
     * @param <T>              tipo genérico (mantido para compatibilidade)
     * @return token JWT assinado
     * @since 1.0
     */
    <T> String generateToken(String userCode, String userName,
                             long expiration,
                             Collection<String> functionalities);

    /**
     * Gera um token JWT de refresh.
     *
     * @param userCode   código do usuário (subject do token)
     * @param userName   nome do usuário
     * @param expiration tempo de expiração em milissegundos
     * @return token JWT de refresh assinado
     * @since 1.0
     */
    String generateRefreshToken(String userCode, String userName, long expiration);

    /**
     * Extrai as funcionalidades de um token JWT.
     *
     * @param token token JWT
     * @return coleção de funcionalidades extraídas do token
     * @since 1.0
     */
    Collection<String> getFunctionalitiesFromJWT(String token);

    /**
     * Extrai o código do usuário (subject) de um token JWT.
     *
     * @param token token JWT
     * @return código do usuário extraído do token
     * @since 1.0
     */
    String getUserCodeFromJWT(String token);

    /**
     * Extrai o nome do usuário de um token JWT.
     *
     * @param token token JWT
     * @return nome do usuário extraído do token
     * @since 1.0
     */
    String getUserNameFromJWT(String token);

    /**
     * Valida um token JWT.
     *
     * @param token token JWT
     * @return {@code true} se o token for válido, {@code false} caso contrário
     * @since 1.0
     */
    boolean validateToken(String token);

    /**
     * Valida um token JWT de refresh.
     *
     * @param token token JWT de refresh
     * @return {@code true} se o token for válido, {@code false} caso contrário
     * @since 1.0
     */
    boolean validateRefreshToken(String token);

    /**
     * Extrai a data de expiração de um token JWT.
     *
     * @param token token JWT
     * @return timestamp de expiração em milissegundos, ou -1 se não conseguir extrair
     * @since 1.0
     */
    long getExpirationFromToken(String token);

    // -----------------------------------------------------------------------
    // Métodos default delegando a JwtUtil
    // -----------------------------------------------------------------------

    /**
     * Extrai o código do usuário (subject) de um token JWT, delegando para
     * {@link JwtUtil#extractSubject(String, SecretKey)}.
     *
     * @param token token JWT
     * @param key   chave secreta para verificação de assinatura
     * @return código do usuário extraído do token, ou null se não puder ser extraído
     * @since 1.0
     */
    default String getUserCodeFromJWT(String token, SecretKey key) {
        return JwtUtil.extractSubject(token, key);
    }

    /**
     * Extrai o nome do usuário de um token JWT, delegando para
     * {@link JwtUtil#extractClaim(String, SecretKey, String, Class)}.
     * <p>
     * A claim utilizada é {@code claim.userName}.
     *
     * @param token token JWT
     * @param key   chave secreta para verificação de assinatura
     * @return nome do usuário extraído do token, ou null se não puder ser extraído
     * @since 1.0
     */
    default String getUserNameFromJWT(String token, SecretKey key) {
        return JwtUtil.extractClaim(token, key, "claim.userName", String.class);
    }

    /**
     * Extrai as funcionalidades de um token JWT, delegando para
     * {@link JwtUtil#extractClaim(String, SecretKey, String, Class)}.
     * <p>
     * A claim utilizada é {@code claim.functionalities}.
     *
     * @param token token JWT
     * @param key   chave secreta para verificação de assinatura
     * @return coleção de funcionalidades extraídas do token
     * @since 1.0
     */
    default Collection<String> getFunctionalitiesFromJWT(String token, SecretKey key) {
        return JwtUtil.extractClaim(token, key, "claim.functionalities", Collection.class);
    }

    /**
     * Valida a assinatura de um token JWT, delegando para
     * {@link JwtUtil#validateSignature(String, SecretKey)}.
     *
     * @param token token JWT
     * @param key   chave secreta para verificação de assinatura
     * @return {@code true} se a assinatura for válida, {@code false} caso contrário
     * @since 1.0
     */
    default boolean validateToken(String token, SecretKey key) {
        return JwtUtil.validateSignature(token, key);
    }

    /**
     * Valida um token JWT de refresh, delegando para
     * {@link #validateToken(String, SecretKey)}.
     *
     * @param token token JWT de refresh
     * @param key   chave secreta para verificação de assinatura
     * @return {@code true} se o token for válido, {@code false} caso contrário
     * @since 1.0
     */
    default boolean validateRefreshToken(String token, SecretKey key) {
        return validateToken(token, key);
    }

    /**
     * Extrai a data de expiração de um token JWT, delegando para
     * {@link JwtUtil#extractExpiration(String, SecretKey)}.
     *
     * @param token token JWT
     * @param key   chave secreta para verificação de assinatura
     * @return timestamp de expiração em milissegundos, ou -1 se não conseguir extrair
     * @since 1.0
     */
    default long getExpirationFromToken(String token, SecretKey key) {
        return JwtUtil.extractExpiration(token, key);
    }

    /**
     * Verifica se um token JWT está expirado, delegando para
     * {@link JwtUtil#isTokenExpired(String, SecretKey)}.
     *
     * @param token token JWT
     * @param key   chave secreta para verificação de assinatura
     * @return {@code true} se o token estiver expirado ou for inválido,
     *         {@code false} caso contrário
     * @since 1.0
     */
    default boolean isTokenExpired(String token, SecretKey key) {
        return JwtUtil.isTokenExpired(token, key);
    }

    /**
     * Constrói uma {@link SecretKey} a partir de um segredo em Base64,
     * delegando para {@link JwtUtil#buildSecretKey(String)}.
     *
     * @param base64Secret segredo JWT codificado em Base64
     * @return {@link SecretKey} gerada a partir do segredo decodificado
     * @since 1.0
     */
    default SecretKey buildSecretKey(String base64Secret) {
        return JwtUtil.buildSecretKey(base64Secret);
    }
}
