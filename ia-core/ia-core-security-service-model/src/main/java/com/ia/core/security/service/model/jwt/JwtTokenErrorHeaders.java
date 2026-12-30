package com.ia.core.security.service.model.jwt;

/**
 * Constantes compartilhadas do contrato de erros de token JWT.
 * <p>
 * Utilizadas pela camada REST para escrever os headers de falha e pela camada
 * view/Feign para ler esses headers e mapear as exceções. Mantidas em um
 * módulo comum ({@code ia-core-security-service-model}) para evitar duplicação
 * e acoplamento entre a camada REST e a camada view.
 * </p>
 * <p>
 * O contrato é:
 * <ul>
 *     <li>{@link #HEADER_INVALID_TOKEN} com valor {@link #CODE_INVALID_TOKEN} ou
 *     {@link #CODE_USER_NOT_FOUND} para token inválido, revogado, sem registro,
 *     de tipo divergente ou usuário inexistente;</li>
 *     <li>{@link #HEADER_EXPIRED_TOKEN} com valor {@link #CODE_EXPIRED_TOKEN}
 *     adicionalmente para token expirado;</li>
 *     <li>a camada Feign prioriza {@link #HEADER_EXPIRED_TOKEN} sobre
 *     {@link #HEADER_INVALID_TOKEN} e preserva o conteúdo do body.</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see com.ia.core.rest.filter.OncePerRequestAuthenticationFilter
 * @see com.ia.core.view.config.feign.FeignErrorDecoder
 */
public final class JwtTokenErrorHeaders {

    /**
     * Header indicando falha de token (inválido, revogado, sem registro,
     * tipo divergente ou usuário inexistente).
     */
    public static final String HEADER_INVALID_TOKEN = "x-service-error-invalid-token";

    /**
     * Header indicando token expirado, com precedência sobre
     * {@link #HEADER_INVALID_TOKEN}.
     */
    public static final String HEADER_EXPIRED_TOKEN = "x-service-error-expired-token";

    /**
     * Código de erro para token inválido/revogado/sem registro/tipo divergente.
     */
    public static final String CODE_INVALID_TOKEN = "INVALID_TOKEN";

    /**
     * Código de erro para token expirado.
     */
    public static final String CODE_EXPIRED_TOKEN = "EXPIRED_TOKEN";

    /**
     * Código de erro para usuário não localizado no contexto de um token válido.
     */
    public static final String CODE_USER_NOT_FOUND = "USER_NOT_FOUND";

    private JwtTokenErrorHeaders() {
        // Classe de constantes - construtor privado para prevenir instanciação
    }
}