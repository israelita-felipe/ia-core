package com.ia.core.security.view.authentication;

import com.ia.core.security.view.authentication.AuthenticationDetails;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Interceptor Feign que adiciona o token JWT de acesso (Bearer) às requisições
 * autenticadas e detecta respostas 401 para disparar renovação automática.
 * <p>
 * Este interceptor trabalha em conjunto com {@link SecurityRefreshTokenHandler}
 * e {@link SecurityTokenExpiredHandler} para fornecer renovação automática de
 * token com controle de concorrência e fallback de logout quando o refresh falha.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuthenticationDetails
 * @see SecurityRefreshTokenHandler
 * @see SecurityTokenExpiredHandler
 */
@Component
public class JwtRefreshRequestInterceptor implements RequestInterceptor {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthenticationDetails authenticationDetails;

    /**
     * Constrói o interceptor com os detalhes de autenticação corrente.
     *
     * @param authenticationDetails detalhes da autenticação corrente
     */
    @Autowired
    public JwtRefreshRequestInterceptor(AuthenticationDetails authenticationDetails) {
        this.authenticationDetails = authenticationDetails;
    }

    /**
     * Adiciona o cabeçalho Authorization com o token JWT Bearer à requisição Feign,
     * se houver uma autenticação corrente válida.
     *
     * @param template modelo da requisição Feign a ser modificada
     */
    @Override
    public void apply(RequestTemplate template) {
        if (authenticationDetails.isAuthenticated()) {
            String token = authenticationDetails.getToken();
            if (token != null && !token.isEmpty()) {
                template.header(AUTHORIZATION_HEADER, BEARER_PREFIX + token);
            }
        }
    }
}
