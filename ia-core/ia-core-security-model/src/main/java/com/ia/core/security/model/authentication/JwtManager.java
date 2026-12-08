package com.ia.core.security.model.authentication;

import java.util.Collection;

/**
 * Interface que define o contrato para jwt.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a JwtManager
 * dentro do sistema.
 *
 * @since 1.0
 */
public interface JwtManager {

    <T> String generateToken(String userCode, String userName,
                             long expiration,
                             Collection<String> functionalities);

    String generateRefreshToken(String userCode, String userName, long expiration);

    /**
     * @param token
     * @return
     */
    Collection<String> getFunctionalitiesFromJWT(String token);

    
    /**
     * @param token
     * @return
     */
    String getUserCodeFromJWT(String token);

    /**
     * @param token
     * @return
     */
    String getUserNameFromJWT(String token);

    boolean validateToken(String token);

    boolean validateRefreshToken(String token);

    /**
     * Extrai a data de expiração do token JWT.
     *
     * @param token token JWT
     * @return timestamp de expiração em milissegundos, ou -1 se não conseguir extrair
     */
    long getExpirationFromToken(String token);

}
