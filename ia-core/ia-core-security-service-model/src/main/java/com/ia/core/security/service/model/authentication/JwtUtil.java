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
 * Utilitário estático centralizado para operações comuns de JWT (JJWT).
 * <p>
 * Fornece métodos estáticos para construção de {@link SecretKey},
 * extração de claims (subject, claim genérica, expiração),
 * validação de assinatura e verificação de expiração de tokens JWT.
 * <p>
 * Esta classe não tem dependência do Spring: construtor privado e todos
 * os métodos são estáticos públicos, podendo ser usada por qualquer
 * camada (model, service, view, rest) sem acoplamento ao contêiner.
 *
 * @author Israel Araújo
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
        // Classe utilitária - construtor privado para prevenir instanciação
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
     * Constrói uma {@link SecretKey} a partir de um segredo em Base64.
     * <p>
     * O segredo deve decodificar para ao menos 32 bytes (256 bits), mínimo
     * exigido pelo algoritmo HS256 do JJWT.
     *
     * @param base64Secret segredo JWT codificado em Base64
     * @return {@link SecretKey} gerada a partir do segredo decodificado
     * @throws IllegalArgumentException se o segredo for nulo, estiver em branco
     *                                  ou não for Base64 válido
     * @since 1.0
     */
    public static SecretKey buildSecretKey(String base64Secret) {
        if (base64Secret == null || base64Secret.isBlank()) {
            throw new IllegalArgumentException("Segredo JWT não pode ser nulo ou em branco");
        }
        byte[] bytes = Decoders.BASE64.decode(base64Secret);
        return Keys.hmacShaKeyFor(bytes);
    }

    /**
     * Extrai o subject (código do usuário) de um token JWT.
     *
     * @param token token JWT
     * @param key   chave secreta para verificação de assinatura
     * @return subject do token, ou null se não puder ser extraído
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
     * @param key        chave secreta para verificação de assinatura
     * @param claimName  nome da claim a ser extraída
     * @param claimType  classe do tipo da claim
     * @return valor da claim, ou null se não puder ser extraído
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
     * {@code false} caso a assinatura seja invála, o token esteja malformado,
     * expirado, não suportado ou qualquer outra exceção JWT ocorrer.
     *
     * @param token token JWT
     * @param key   chave secreta para verificação de assinatura
     * @return {@code true} se a assinatura for válida, {@code false} caso contrário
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
            // Assinatura inválida
            return false;
        } catch (MalformedJwtException e) {
            // Token malformado
            return false;
        } catch (ExpiredJwtException e) {
            // Token expirado (assinatura válida, mas expirado)
            return false;
        } catch (UnsupportedJwtException e) {
            // Token não suportado
            return false;
        } catch (io.jsonwebtoken.JwtException e) {
            // Outras exceções JWT
            return false;
        }
    }

    /**
     * Extrai a data de expiração de um token JWT.
     * <p>
     * Retorna o timestamp de expiração em milissegundos. Se o token está
     * expirado, retorna a data de expiração mesmo assim (extraída
     * da exceção {@link ExpiredJwtException}). Retorna -1 se não
     * conseguir extrair a expiração.
     *
     * @param token token JWT
     * @param key   chave secreta para verificação de assinatura
     * @return timestamp de expiração em ms, ou -1 em caso de erro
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
            // Token expirado - retorna a data de expiração mesmo assim
            java.util.Date expiration = e.getClaims().getExpiration();
            return expiration != null ? expiration.getTime() : -1;
        } catch (JwtException | IllegalArgumentException e) {
            return -1;
        }
    }

    /**
     * Verifica se um token JWT está expirado.
     * <p>
     * Retorna {@code true} se o token está expirado ou se não puder
     * ser extraído (erro de assinatura, token malformado, etc.).
     *
     * @param token token JWT
     * @param key   chave secreta para verificação de assinatura
     * @return {@code true} se o token está expirado ou inválido,
     *         {@code false} se está válido e não expirado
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
