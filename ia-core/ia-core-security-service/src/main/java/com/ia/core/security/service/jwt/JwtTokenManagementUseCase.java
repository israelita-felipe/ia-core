package com.ia.core.security.service.jwt;

import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.service.model.jwt.JwtTokenDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.usecase.CrudUseCase;
import org.springframework.data.domain.Page;

import java.time.Instant;

/**
 * Caso de uso para gerenciamento de tokens JWT.
 * <p>
 * Estende {@link CrudUseCase} para herdar as operações de leitura
 * ({@code count}, {@code find}, {@code findAll}) e gravação/exclusão
 * ({@code save}, {@code delete}) do padrão estabelecido no ia-core, além
 * de adicionar operações específicas de rotação e revogação.
 * <p>
 * Implementado por {@link JwtTokenManagementService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see CrudUseCase
 * @see JwtTokenManagementService
 * @see JwtTokenDTO
 */
public interface JwtTokenManagementUseCase extends CrudUseCase<JwtTokenDTO> {

    /**
     * Rotaciona um token: revoga o anterior e emite um novo com novo {@code jti}.
     *
     * @param jti         JWT ID do token a ser rotacionado
     * @param newExp      nova expiração do token (opcional)
     * @param tokenBearer token Bearer completo (incluindo o prefixo {@code Bearer })
     * @return DTO do novo token
     */
    JwtTokenDTO refresh(String jti, Instant newExp, String tokenBearer);

    /**
     * Revoga um token por {@code jti} ou todos os tokens ativos de um
     * {@code sub}. A decisão de forma de revogar é do serviço.
     *
     * @param jti         JWT ID do token (opcional)
     * @param sub         subject dos tokens (opcional)
     * @param reason      motivo da revogação
     * @param tokenBearer token Bearer completo (incluindo o prefixo {@code Bearer })
     * @return quantidade de tokens revogados (quando revoga por sub)
     */
    int revoke(String jti, String sub, String reason, String tokenBearer);

    /**
     * Consulta o status de um token por JWT ID (jti).
     *
     * @param jti         JWT ID do token
     * @param tokenBearer token Bearer completo (incluindo o prefixo {@code Bearer })
     * @return DTO do token
     */
    JwtTokenDTO status(String jti, String tokenBearer);

    /**
     * Lista tokens com paginação e filtros, restringidos ao titular autenticado.
     *
     * @param request     requisição de busca (filtros, paginação e ordenação)
     * @param tokenBearer token Bearer completo (incluindo o prefixo {@code Bearer })
     * @return página de DTOs de token
     */
    Page<JwtTokenDTO> list(SearchRequestDTO request, String tokenBearer);
}
