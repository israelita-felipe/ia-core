package com.ia.core.security.view.authentication;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Interceptor Feign que adiciona o token JWT de acesso (Bearer) às requisições
 * autenticadas.
 * <p>
 * A detecção de respostas 401 e a renovação automática de token são
 * responsabilidade dos invocation handlers Feign ({@code RefreshTokenFeignInvocationHandler}
 * e {@code ExpiredTokenFeignInvocationHandler}); este interceptor apenas
 * propaga o access token atual no cabeçalho {@code Authorization}, em conjunto
 * com {@link SecurityRefreshTokenHandler} e {@link SecurityTokenExpiredHandler}.
 * <p>
 * O {@link AuthenticationDetails} é resolvido via {@link ObjectProvider} para
 * permitir que este interceptor seja um bean singleton enquanto o
 * {@code AuthenticationDetails} tem escopo de sessão Vaadin.
 * A resolução ocorre apenas quando {@link #apply(RequestTemplate)} é executado,
 * ou seja, durante uma requisição real com sessão Vaadin ativa.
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

    private final ObjectProvider<AuthenticationDetails> authenticationDetailsProvider;

    /**
     * Constrói o interceptor com um provedor de detalhes de autenticação corrente.
     * O uso de {@link ObjectProvider} permite injeção lazy de um bean com escopo
     * de sessão Vaadin a partir de um bean singleton.
     *
     * @param authenticationDetailsProvider provedor de detalhes da autenticação corrente
     */
    @Autowired
    public JwtRefreshRequestInterceptor(ObjectProvider<AuthenticationDetails> authenticationDetailsProvider) {
        this.authenticationDetailsProvider = authenticationDetailsProvider;
    }

    /**
     * Adiciona o cabeçalho Authorization com o token JWT Bearer à requisição Feign,
     * se houver uma autenticação corrente válida.
     *
     * @param template modelo da requisição Feign a ser modificada
     */
    @Override
    public void apply(RequestTemplate template) {
        AuthenticationDetails authenticationDetails = authenticationDetailsProvider.getIfAvailable();
        if (authenticationDetails != null && authenticationDetails.isAuthenticated()) {
            String token = authenticationDetails.getToken();
            if (token != null && !token.isEmpty()) {
                template.header(AUTHORIZATION_HEADER, BEARER_PREFIX + token);
            }
        }
    }
}
