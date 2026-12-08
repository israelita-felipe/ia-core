package com.ia.core.security.model.authentication;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Collection;
import java.util.Date;
import java.util.Objects;

/**
 * Gerenciador de jwt core.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a JwtCoreManager
 * dentro do sistema.
 *
 * @since 1.0
 */
@Service
public class JwtCoreManager
    implements JwtManager {

    private static final String CLAIM_FUNCTIONALITIES_KEY = "claim.functionalities";
    private static final String CLAIM_USER_NAME_KEY = "claim.userName";
    private final SecretKey signingKey;

    /**
     * Construtor público para injeção de dependência via Spring.
     * <p>
     * O parâmetro secret é injetado via @Value da propriedade jwt.secret.
     * A propriedade é obrigatória e não possui valor default por segurança.
     *
     * @param secret chave secreta JWT configurada via propriedade jwt.secret
     */
    public JwtCoreManager(@Value("${jwt.secret}") String secret) {
        Objects.requireNonNull(secret, "secret não pode ser null");
        if (secret.isBlank()) {
            throw new IllegalArgumentException("jwt.secret não pode estar em branco");
        }
        byte[] bytes = Decoders.BASE64.decode(secret);
        this.signingKey = Keys.hmacShaKeyFor(bytes);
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

        String token = Jwts.builder()
            .claim(getClaimFunctionalitiesKey(), functionalities)
            .claim(getClaimUserCodeKey(), userName)
            .subject(userCode)
            .issuedAt(currentDate)
            .expiration(expirationDate)
            .signWith(signingKey)
            .compact();
        return token;
    }

    @Override
    public String generateRefreshToken(String userCode, String userName, long expiration) {
        Objects.requireNonNull(userCode, "userCode não pode ser null");
        Objects.requireNonNull(userName, "userName não pode ser null");

        Date currentDate = new Date();
        Date expirationDate = new Date(currentDate.getTime() + expiration);

        String token = Jwts.builder()
            .claim(getClaimUserCodeKey(), userName)
            .subject(userCode)
            .issuedAt(currentDate)
            .expiration(expirationDate)
            .signWith(signingKey)
            .compact();
        return token;
    }

    public String getClaimFunctionalitiesKey() {
        return CLAIM_FUNCTIONALITIES_KEY;
    }

    /**
     * @return
     */
    public String getClaimUserCodeKey() {
        return CLAIM_USER_NAME_KEY;
    }

    @Override
    public Collection<String> getFunctionalitiesFromJWT(String token) {
        Objects.requireNonNull(token, "Token não pode ser null");

        return Jwts.parser()
            .verifyWith(signingKey)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .get(getClaimFunctionalitiesKey(), Collection.class);
    }


    @Override
    public String getUserCodeFromJWT(String token) {
        Objects.requireNonNull(token, "Token não pode ser null");

        return Jwts.parser()
            .verifyWith(signingKey)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    @Override
    public String getUserNameFromJWT(String token) {
        Objects.requireNonNull(token, "Token não pode ser null");

        return Jwts.parser()
            .verifyWith(signingKey)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .get(getClaimUserCodeKey(), String.class);
    }

    @Override
    public boolean validateToken(String token) {
        if (token == null) {
            return false;
        }

        try {
            Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.security.SignatureException e) {
            // Assinatura inválida
            return false;
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            // Token malformado
            return false;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            // Token expirado
            return false;
        } catch (io.jsonwebtoken.UnsupportedJwtException e) {
            // Token não suportado
            return false;
        } catch (io.jsonwebtoken.JwtException e) {
            // Outras exceções JWT
            return false;
        }
    }

    @Override
    public boolean validateRefreshToken(String token) {
        // Refresh tokens use the same validation logic as access tokens
        return validateToken(token);
    }

    @Override
    public long getExpirationFromToken(String token) {
        Objects.requireNonNull(token, "Token não pode ser null");
        try {
            return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration()
                .getTime();
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            // Token expirado - retorna a data de expiração mesmo assim
            return e.getClaims().getExpiration().getTime();
        } catch (Exception e) {
            return -1;
        }
    }
}
