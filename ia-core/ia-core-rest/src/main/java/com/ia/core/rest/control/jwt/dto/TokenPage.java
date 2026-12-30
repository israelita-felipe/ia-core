package com.ia.core.rest.control.jwt.dto;

import java.util.List;

/**
 * Página de tokens JWT para listagem paginada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public record TokenPage(
        List<TokenResponse> content,
        int page,
        int size,
        long total
) {
}
