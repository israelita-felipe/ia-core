package com.ia.core.security.service.model.authentication;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;

import javax.crypto.SecretKey;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Utilit\u00e1rio est\u00e1tico centralizado para opera\u00e7\u00f5es comuns de JWT (JJWT).
 * <p>
 * Fornece m\u00e9todos est\u00e1ticos para constru\u00e7\u00e3o de {@link SecretKey},
 * extra\u00e7\u00e3o de claims (subject, claim gen\u00e9rica, expira\u00e7\u00e3o),
 * valida\u00e7\u00e3o de assinatura e verifica\u00e7\u00e3o de expira\u00e7\u00e3o de tokens JWT.
 * <p>
 * Esta classe n\u00e3o tem depend\u00eancia do Spring: construtor privado e todos
 * os m\u00e9todos s\u00e3o est\u00e1ticos p\u00fablicos, podendo ser usada por qualquer
 * camada (model, service, view, rest) sem acoplamento ao cont\u00eainer.
 *
 * @author Israel Ara\u00fajo
 * @since 1.0
 */
public final class JwtUtil {
    public static final String CLAIM_FUNCTIONALITIES_KEY = "claim.functionalities";
    public static final String CLAIM_USER_NAME_KEY = "claim.userName";
    public static final String CLAIM_JTI_KEY = "jti";

    /**
     * Nome da variavel de ambiente que contem o segredo JWT.
     *
     * @since 1.0
     */
    public static final String JWT_SECRET_ENV = "JWT_SECRET";

    private JwtUtil() {
        // Classe utilit\u00e1ria - construtor privado para prevenir instancia\u00e7\u00e3o
    }

    // -----------------------------------------------------------------------
    // Chain de SecretProvider
    // -----------------------------------------------------------------------

    /**
     * Provedor de segredo JWT. Implementações retornam o segredo em Base64
     * ou {@code null}/vazio quando não houver segredo disponível.
     * <p>
     * A chain de provedores é consultada em ordem de adição por
     * {@link #getJwtSecret()}. O primeiro provedor a retornar um valor não nulo
     * e não em branco vence.
     *
     * @since 2.0
     */
    @FunctionalInterface
    public interface SecretProvider {
        /**
         * Retorna o segredo JWT em Base64, ou {@code null}/vazio se não
         * houver segredo disponível neste provedor.
         *
         * @return segredo JWT em Base64, ou {@code null}/vazio
         * @since 2.0
         */
        String getSecret();
    }

    /**
     * Provedor que lê o segredo JWT da variável de ambiente {@code JWT_SECRET}.
     * <p>
     * Definido estaticamente, mas só é ativado na chain quando adicionado
     * manualmente via {@link #addSecretProvider(SecretProvider)}.
     * Exemplo: {@code JwtUtil.addSecretProvider(JwtUtil.environment_provider);}
     *
     * @since 2.0
     */
    public static final SecretProvider environment_provider = () ->
        System.getenv(JWT_SECRET_ENV);

    /**
     * Provedor que lê o segredo JWT de uma propriedade de sistema.
     * <p>
     * A propriedade de sistema consultada é {@code jwt.secret}.
     * Definido estaticamente, mas só é ativado na chain quando adicionado
     * manualmente via {@link #addSecretProvider(SecretProvider)}.
     * Exemplo: {@code JwtUtil.addSecretProvider(JwtUtil.system_property_provider);}
     *
     * @since 2.0
     */
    public static final SecretProvider system_property_provider = () ->
        System.getProperty("jwt.secret");

    /**
     * Chain de provedores de segredo JWT. Os provedores são consultados em
     * ordem de adição; o primeiro a retornar um valor não nulo e não em branco
     * vence.
     *
     * @since 2.0
     */
    private static final List<SecretProvider> secretProviderChain = new CopyOnWriteArrayList<>();

    static {
        // Inicializa automaticamente os provedores que não dependem do Spring,
        // garantindo que estejam disponíveis mesmo que configureJwtSecretProviders()
        // não seja chamado antes de getJwtSecret().
        secretProviderChain.add(environment_provider);
        secretProviderChain.add(system_property_provider);
    }

    /**
     * Adiciona um provedor à chain de segredos JWT.
     * <p>
     * Os provedores são consultados em ordem de adição por
     * {@link #getJwtSecret()}. O primeiro a retornar um valor não nulo e não
     * em branco é usado.
     *
     * @param provider provedor de segredo JWT a ser adicionado
     * @since 2.0
     */
    public static void addSecretProvider(SecretProvider provider) {
        if (provider != null) {
            secretProviderChain.add(provider);
        }
    }

    /**
     * Constr\u00f2i uma {@link SecretKey} a partir de um segredo em Base64.
     * <p>
     * O segredo deve decodificar para ao menos 32 bytes (256 bits), m\u00ednimo
     * exigido pelo algoritmo HS256 do JJWT.
     *
     * @param base64Secret segredo JWT codificado em Base64
     * @return {@link SecretKey} gerada a partir do segredo decodificado
     * @throws IllegalArgumentException se o segredo for nulo, estiver em branco
     *                                  ou n\u00e3o for Base64 v\u00e1lido
     * @since 1.0
     */
    public static SecretKey buildSecretKey(String base64Secret) {
        if (base64Secret == null || base64Secret.isBlank()) {
            throw new IllegalArgumentException("Segredo JWT n\u00e3o pode ser nulo ou em branco");
        }
        byte[] bytes = Decoders.BASE64.decode(base64Secret);
        return Keys.hmacShaKeyFor(bytes);
    }

    /**
     * Extrai o subject (c\u00f3digo do usu\u00e1rio) de um token JWT.
     *
     * @param token token JWT
     * @param key   chave secreta para verifica\u00e7\u00e3o de assinatura
     * @return subject do token, ou null se n\u00e3o puder ser extra\u00eddo
     * @since 1.0
     */
    public static String extractSubject(String token, SecretKey key) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        try {
            Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Extrai qualquer claim de um token JWT.
     *
     * @param <T>        tipo da claim
     * @param token      token JWT
     * @param key        chave secreta para verifica\u00e7\u00e3o de assinatura
     * @param claimName  nome da claim a ser extra\u00edda
     * @param claimType  classe do tipo da claim
     * @return valor da claim, ou null se n\u00e3o puder ser extra\u00eddo
     * @since 1.0
     */
    public static <T> T extractClaim(String token, SecretKey key, String claimName, Class<T> claimType) {
        if (token == null || token.isEmpty() || claimName == null || claimType == null) {
            return null;
        }
        try {
            Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
            return claims.get(claimName, claimType);
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Valida a assinatura de um token JWT.
     * <p>
     * Retorna {@code true} se o token estiver assinado com a chave fornecida,
     * {@code false} caso a assinatura seja inv\u00e1la, o token esteja malformado,
     * expirado, n\u00e3o suportado ou qualquer outra exce\u00e7\u00e3o JWT ocorrer.
     *
     * @param token token JWT
     * @param key   chave secreta para verifica\u00e7\u00e3o de assinatura
     * @return {@code true} se a assinatura for v\u00e1lida, {@code false} caso contr\u00e1rio
     * @since 1.0
     */
    public static boolean validateSignature(String token, SecretKey key) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        try {
            Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (SignatureException e) {
            // Assinatura inv\u00e1lida
            return false;
        } catch (MalformedJwtException e) {
            // Token malformado
            return false;
        } catch (ExpiredJwtException e) {
            // Token expirado (assinatura v\u00e1lida, mas expirado)
            return false;
        } catch (UnsupportedJwtException e) {
            // Token n\u00e3o suportado
            return false;
        } catch (io.jsonwebtoken.JwtException e) {
            // Outras exce\u00e7\u00f5es JWT
            return false;
        }
    }

    /**
     * Extrai a data de expira\u00e7\u00e3o de um token JWT.
     * <p>
     * Retorna o timestamp de expira\u00e7\u00e3o em milissegundos. Se o token est\u00e1
     * expirado, retorna a data de expira\u00e7\u00e3o mesmo assim (extra\u00edda
     * da exce\u00e7\u00e3o {@link ExpiredJwtException}). Retorna -1 se n\u00e3o
     * conseguir extrair a expira\u00e7\u00e3o.
     *
     * @param token token JWT
     * @param key   chave secreta para verifica\u00e7\u00e3o de assinatura
     * @return timestamp de expira\u00e7\u00e3o em ms, ou -1 em caso de erro
     * @since 1.0
     */
    public static long extractExpiration(String token, SecretKey key) {
        if (token == null || token.isEmpty()) {
            return -1;
        }
        try {
            Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
            java.util.Date expiration = claims.getExpiration();
            return expiration != null ? expiration.getTime() : -1;
        } catch (ExpiredJwtException e) {
            // Token expirado - retorna a data de expira\u00e7\u00e3o mesmo assim
            java.util.Date expiration = e.getClaims().getExpiration();
            return expiration != null ? expiration.getTime() : -1;
        } catch (JwtException | IllegalArgumentException e) {
            return -1;
        }
    }

    /**
     * Verifica se um token JWT est\u00e1 expirado.
     * <p>
     * Retorna {@code true} se o token est\u00e1 expirado ou se n\u00e3o puder
     * ser extra\u00eddo (erro de assinatura, token malformado, etc.).
     *
     * @param token token JWT
     * @param key   chave secreta para verifica\u00e7\u00e3o de assinatura
     * @return {@code true} se o token est\u00e1 expirado ou inv\u00e1lido,
     *         {@code false} se est\u00e1 v\u00e1lido e n\u00e3o expirado
     * @since 1.0
     */
    public static boolean isTokenExpired(String token, SecretKey key) {
        if (token == null || token.isEmpty()) {
            return true;
        }
        try {
            Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
            return false;
        } catch (ExpiredJwtException e) {
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return true;
        }
    }

    /**
     * Obtém o segredo JWT da variável de ambiente {@code JWT_SECRET}.
     * <p>
     * O valor deve ser uma string em Base64 que decodifique para ao menos
     * 32 bytes (256 bits), mínimo exigido pelo algoritmo HS256 do JJWT.
     *
     * @return valor da variável de ambiente {@code JWT_SECRET}
     * @throws IllegalStateException se a variável de ambiente não estiver definida
     *                               ou estiver em branco
     * @since 1.0
     */
    public static String getJwtSecret() {
        // 1. Consulta a chain de SecretProvider em ordem de adição
        for (SecretProvider provider : secretProviderChain) {
            String secret = provider.getSecret();
            if (secret != null && !secret.isBlank()) {
                return secret;
            }
        }
        return null;
    }

    /**
     * Constrói uma {@link SecretKey} a partir do segredo JWT obtido da
     * variável de ambiente {@code JWT_SECRET}.
     * <p>
     * É um atalho para {@link #buildSecretKey(String)} passando o valor de
     * {@link #getJwtSecret()}.
     *
     * @return {@link SecretKey} construída a partir do segredo JWT da variável de ambiente
     * @throws IllegalStateException se a variável de ambiente {@code JWT_SECRET} não estiver definida
     * @throws IllegalArgumentException se o segredo não for Base64 válido ou tiver menos de 32 bytes
     * @since 1.0
     */
    public static SecretKey getSigningKey() {
        return buildSecretKey(getJwtSecret());
    }
}
