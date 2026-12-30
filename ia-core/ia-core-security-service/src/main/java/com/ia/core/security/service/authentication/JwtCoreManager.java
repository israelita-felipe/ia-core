package com.ia.core.security.service.authentication;

import com.ia.core.security.service.authentication.event.TokenIssuedEvent;
import com.ia.core.security.service.authentication.event.TokenIssuedEventPublisher;
import com.ia.core.security.service.jwt.JwtTokenValidationService;
import com.ia.core.security.service.model.authentication.JwtManager;
import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.security.service.config.SecurityConfigurationProvider;
import com.ia.core.security.service.config.SecurityProperties;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;

/**
 * Gerenciador de JWT core.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a JwtCoreManager
 * dentro do sistema: geração de tokens de acesso e de refresh, extração de
 * claims (código do usuário, nome do usuário e funcionalidades) e validação
 * de tokens JWT.
 * </p>
 * <p>
 * O segredo JWT é obtido de {@link SecurityConfigurationProvider}, através de
 * {@code securityConfigurationProvider.getSecurityProperties().getJwt().getSecret()},
 * correspondente à propriedade {@code ia-core.security.jwt.secret}. O valor
 * padrão de {@link SecurityProperties.JwtConfig#getSecret()} é {@code ""};
 * nesse caso (e quando o segredo é nulo) a construção falha imediatamente,
 * em vez de assinar tokens com uma chave fraca ou vazia. Cada aplicação
 * DEVE definir {@code ia-core.security.jwt.secret} no seu
 * {@code application.yml} em produção; o default de desenvolvimento está em
 * {@code application-security-service.yml}
 * ({@code ia-core.security.jwt.secret}).
 * </p>
 * <p>
 * As operações comuns de extração de claims, validação de assinatura e
 * expiração são delegadas para {@link JwtUtil}, centralizando a lógica de
 * baixo nível de manipulação de JJWT.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see JwtUtil
 * @see JwtManager
 */
@Service
public class JwtCoreManager
    implements JwtManager {

    private final SecretKey signingKey;
    private final TokenIssuedEventPublisher eventPublisher;
    private final JwtTokenValidationService validationService;

    /**
     * Construtor público para injeção de dependência via Spring.
     * <p>
     * O segredo JWT é obtido de {@link SecurityConfigurationProvider} via
     * {@code securityConfigurationProvider.getSecurityProperties().getJwt().getSecret()}.
     * O segredo deve ser uma string em Base64 que decodifique para ao menos
     * 32 bytes (256 bits), mínimo exigido pelo HS256.
     * </p>
     *
     * @param securityConfigurationProvider provedor de configuração de segurança
     *                                      de onde o segredo JWT é obtido
     * @param eventPublisher                publicador de eventos de token emitido
     * @throws NullPointerException     se o provedor, suas propriedades, a
     *                                  configuração JWT ou o segredo forem nulos
     * @throws IllegalArgumentException se o segredo JWT estiver em branco
     *                                  (ex.: default {@code ""} de
     *                                  {@code ia-core.security.jwt.secret}
     *                                  não sobrescrito)
     */
    public JwtCoreManager(SecurityConfigurationProvider securityConfigurationProvider,
                          TokenIssuedEventPublisher eventPublisher,
                          JwtTokenValidationService validationService) {
        Objects.requireNonNull(securityConfigurationProvider, "securityConfigurationProvider não pode ser null");
        Objects.requireNonNull(eventPublisher, "eventPublisher não pode ser null");
        Objects.requireNonNull(validationService, "validationService não pode ser null");
        String secret = Objects.requireNonNull(
            securityConfigurationProvider.getSecurityProperties().getJwt().getSecret(),
            "secret não pode ser null");
        if (secret.isBlank()) {
            throw new IllegalArgumentException(
                "ia-core.security.jwt.secret não pode estar em branco");
        }
        byte[] bytes = Decoders.BASE64.decode(secret);
        this.signingKey = Keys.hmacShaKeyFor(bytes);
        this.eventPublisher = eventPublisher;
        this.validationService = validationService;
    }

    @Override
    public <T> String generateToken(String userCode, String userName,
                                    long expiration,
                                    Collection<String> functionalities) {

        Objects.requireNonNull(userCode, "userCode não pode ser null");
        Objects.requireNonNull(userName, "userName não pode ser null");
        Objects.requireNonNull(functionalities, "functionalities não pode ser null");
        // context pode ser null - é opcional

        Date currentDate = new Date();
        Date expirationDate = new Date(currentDate.getTime() + expiration);
        String jti = UUID.randomUUID().toString();

        String token = Jwts.builder()
            .claim(getClaimFunctionalitiesKey(), functionalities)
            .claim(getClaimUserCodeKey(), userName)
            .claim(JwtUtil.CLAIM_JTI_KEY, jti)
            .subject(userCode)
            .issuedAt(currentDate)
            .expiration(expirationDate)
            .signWith(signingKey)
            .compact();

        eventPublisher.publish(this, jti, userCode,
            TokenIssuedEvent.TokenType.ACCESS, currentDate.toInstant(), expirationDate.toInstant());
        return token;
    }

    @Override
    public String generateRefreshToken(String userCode, String userName, long expiration) {
        Objects.requireNonNull(userCode, "userCode não pode ser null");
        Objects.requireNonNull(userName, "userName não pode ser null");

        Date currentDate = new Date();
        Date expirationDate = new Date(currentDate.getTime() + expiration);
        String jti = UUID.randomUUID().toString();

        String token = Jwts.builder()
            .claim(getClaimUserCodeKey(), userName)
            .claim(JwtUtil.CLAIM_JTI_KEY, jti)
            .subject(userCode)
            .issuedAt(currentDate)
            .expiration(expirationDate)
            .signWith(signingKey)
            .compact();

        eventPublisher.publish(this, jti, userCode,
            TokenIssuedEvent.TokenType.REFRESH, currentDate.toInstant(), expirationDate.toInstant());
        return token;
    }

    /**
     * @return claim functionalities key
     */
    public String getClaimFunctionalitiesKey() {
        return JwtUtil.CLAIM_FUNCTIONALITIES_KEY;
    }

    /**
     * @return
     */
    public String getClaimUserCodeKey() {
        return JwtUtil.CLAIM_USER_NAME_KEY;
    }

    @Override
    public Collection<String> getFunctionalitiesFromJWT(String token) {
        Objects.requireNonNull(token, "Token não pode ser null");
        return JwtUtil.extractClaim(token, signingKey, getClaimFunctionalitiesKey(), Collection.class);
    }

    @Override
    public String getUserCodeFromJWT(String token) {
        Objects.requireNonNull(token, "Token não pode ser null");
        return JwtUtil.extractSubject(token, signingKey);
    }

    @Override
    public String getUserNameFromJWT(String token) {
        Objects.requireNonNull(token, "Token não pode ser null");
        return JwtUtil.extractClaim(token, signingKey, getClaimUserCodeKey(), String.class);
    }

    @Override
    public boolean validateToken(String token) {
        return validarTokenDoTipo(token, JwtTokenValidationService.TIPO_ACCESS);
    }

    @Override
    public boolean validateRefreshToken(String token) {
        return validarTokenDoTipo(token, JwtTokenValidationService.TIPO_REFRESH);
    }

    private boolean validarTokenDoTipo(String token, String tipoEsperado) {
        if (token == null) {
            return false;
        }
        if (!JwtUtil.validateSignature(token, signingKey)) {
            return false;
        }
        String jti = JwtUtil.extractClaim(token, signingKey, JwtUtil.CLAIM_JTI_KEY, String.class);
        if (jti == null || jti.isBlank()) {
            // Token legado sem jti: fail-closed imediato (T-014 / OQ-JWT-008).
            return false;
        }
        return validationService.isValid(jti, tipoEsperado);
    }

    /**
     * Verifica se o token está assinado com a chave corrente e já expirou.
     * <p>
     * Diferente de {@link JwtUtil#isTokenExpired(String, javax.crypto.SecretKey)},
     * que retorna {@code true} para qualquer falha de JWT, este método retorna
     * {@code true} apenas quando a assinatura é válida e a expiração passou.
     * Assinatura inválida, token malformado, tipo divergente ou ausência de
     * registro são classificados como não-expirados (inválidos), permitindo
     * ao REST distinguir 401 expirado de 401 inválido.
     * </p>
     *
     * @param token token JWT a verificar
     * @return {@code true} se a assinatura for válida e o token estiver expirado;
     *         {@code false} caso contrário (inclusive token nulo/branco)
     * @since 1.0.0
     */
    public boolean isTokenExpired(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token);
            return false;
        } catch (ExpiredJwtException e) {
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public long getExpirationFromToken(String token) {
        Objects.requireNonNull(token, "Token não pode ser null");
        return JwtUtil.extractExpiration(token, signingKey);
    }
}
