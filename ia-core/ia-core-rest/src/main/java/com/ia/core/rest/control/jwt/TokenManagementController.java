package com.ia.core.rest.control.jwt;

import com.ia.core.rest.control.DefaultBaseController;
import com.ia.core.rest.control.jwt.dto.TokenRefreshRequest;
import com.ia.core.rest.control.jwt.dto.TokenRevocationRequest;
import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.service.jwt.JwtTokenManagementUseCase;
import com.ia.core.security.service.model.jwt.JwtTokenDTO;
import com.ia.core.service.usecase.CrudUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST para gerenciamento de tokens JWT (revogacao, rotacao,
 * consulta de status e listagem).
 * <p>
 * Adaptador REST fino: depende apenas de {@link JwtTokenManagementUseCase} e
 * de DTOs. Toda a lógica de negócio (validação de titular,
 * decisão de revogar por jti/sub, lançamento de exceção de negócio,
 * montagem de filtros) reside no serviço. O controller não conhece
 * {@link com.ia.core.security.service.authentication.JwtCoreManager},
 * repositório nem entidades JPA.
 * <p>
 * Estende {@link DefaultBaseController} para herdar as operações de
 * CRUD seguro ({@code count}, {@code find}, {@code delete}, {@code save},
 * {@code findAll}). O {@code findAll} (\texttt{POST /auth/tokens/all}) é
 * herdado e filtrado por titular no serviço; não há método
 * {@code list} separado.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see DefaultBaseController
 * @see JwtTokenManagementUseCase
 */
@Tag(name = "Token Management", description = "Gerenciamento de tokens JWT (revogacao, rotacao e consulta)")
@Validated
@RestController
@RequestMapping("/auth/tokens")
@SecurityRequirement(name = "bearerAuth")
public class TokenManagementController
    extends DefaultBaseController<JwtTokenRecord, JwtTokenDTO> {

    public TokenManagementController(JwtTokenManagementUseCase service) {
        super(service);
    }

    /**
     * Extrai o token Bearer do cabeçalho Authorization.
     */
    private String bearerToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return null;
        }
        return auth;
    }

    // -----------------------------------------------------------------------
    // Endpoints customizados (delegam toda a lógica de negócio ao service)
    // -----------------------------------------------------------------------

    /**
     * Rotaciona um token: revoga o anterior e emite um novo com novo
     * {@code jti}.
     * <p>
     * A validação do jti e do titular é de responsabilidade do serviço.
     */
    @Operation(summary = "Rotaciona um token JWT", description = "Revoga o token informado e emite um novo token de acesso")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token rotacionado",
            content = @Content(schema = @Schema(implementation = JwtTokenDTO.class))),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Token não encontrado")
    })
    @PostMapping("/refresh")
    public ResponseEntity<JwtTokenDTO> refresh(
            HttpServletRequest request,
            @RequestBody @Valid TokenRefreshRequest body) {
        String titular = bearerToken(request);
        JwtTokenDTO dto = getService().refresh(body.jti(), body.newExp(), titular);
        return ResponseEntity.ok(dto);
    }

    /**
     * Revoga um token por {@code jti} ou todos os tokens ativos de um
     * {@code sub}. A decisão de forma de revogar é do serviço.
     */
    @Operation(summary = "Revoga um token JWT", description = "Revoga um token por jti ou todos os tokens de um sub")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Token revogado"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Token não encontrado")
    })
    @PostMapping("/revoke")
    public ResponseEntity<Void> revoke(HttpServletRequest request,
                                       @RequestBody @Valid TokenRevocationRequest body) {
        String titular = bearerToken(request);
        getService().revoke(body.jti(), body.sub(), body.reason(), titular);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Consulta o status de um token por {@code jti}.
     * <p>
     * Exceções de negócio (401, 403, 404) são lançadas pelo serviço.
     */
    @Operation(summary = "Consulta o status de um token", description = "Retorna o status e metadados de um token JWT")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status do token",
            content = @Content(schema = @Schema(implementation = JwtTokenDTO.class))),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Token não encontrado")
    })
    @GetMapping("/{jti}/status")
    public ResponseEntity<JwtTokenDTO> status(
            HttpServletRequest request,
            @PathVariable @Parameter(description = "JWT ID do token") String jti) {
        String titular = bearerToken(request);
        JwtTokenDTO dto = getService().status(jti, titular);
        return ResponseEntity.ok(dto);
    }

    @Override
    public JwtTokenManagementUseCase getService() {
        return (JwtTokenManagementUseCase) super.getService();
    }
}
