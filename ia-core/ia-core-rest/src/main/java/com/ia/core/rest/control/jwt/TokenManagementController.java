package com.ia.core.rest.control.jwt;

import com.ia.core.model.exception.ResourceNotFoundException;
import com.ia.core.rest.control.jwt.dto.TokenPage;
import com.ia.core.rest.control.jwt.dto.TokenRefreshRequest;
import com.ia.core.rest.control.jwt.dto.TokenRevocationRequest;
import com.ia.core.rest.control.jwt.dto.TokenResponse;
import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.service.jwt.JwtTokenRecordRepository;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import com.ia.core.security.service.jwt.JwtTokenRevocationService;
import com.ia.core.security.service.jwt.JwtTokenRotationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Controller REST para gerenciamento de tokens JWT (revogacao, rotacao,
 * consulta de status e listagem).
 * <p>
 * Endpoints expostos:
 * <ul>
 *   <li>{@code POST /auth/tokens/refresh} - rotaciona um token (revoga o
 *       anterior e emite um novo).</li>
 *   <li>{@code POST /auth/tokens/revoke} - revoga um token por {@code jti}
 *       ou todos os tokens de um {@code sub}.</li>
 *   <li>{@code GET /auth/tokens/{jti}/status} - consulta o status de um token.</li>
 *   <li>{@code GET /auth/tokens} - lista tokens paginada com filtros.</li>
 * </ul>
 * <p>
 * A autorizacao segue o modelo: o titular opera apenas os seus proprios tokens
 * e um administrador ({@code ROLE_ADMIN} / {@code ROLE_DPO}) opera qualquer
 * token.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRegistry
 * @see JwtTokenRevocationService
 * @see JwtTokenRotationService
 */
@Tag(name = "Token Management", description = "Gerenciamento de tokens JWT (revogacao, rotacao e consulta)")
@Validated
@RestController
@RequestMapping("/auth/tokens")
@SecurityRequirement(name = "bearerAuth")
public class TokenManagementController {

    private final JwtCoreManager jwtCoreManager;
    private final JwtTokenRegistry registry;
    private final JwtTokenRecordRepository repository;
    private final JwtTokenRevocationService revocationService;
    private final JwtTokenRotationService rotationService;

    public TokenManagementController(JwtCoreManager jwtCoreManager,
                                     JwtTokenRegistry registry,
                                     JwtTokenRecordRepository repository,
                                     JwtTokenRevocationService revocationService,
                                     JwtTokenRotationService rotationService) {
        this.jwtCoreManager = jwtCoreManager;
        this.registry = registry;
        this.repository = repository;
        this.revocationService = revocationService;
        this.rotationService = rotationService;
    }

    // -----------------------------------------------------------------------
    // Helpers de seguranca
    // -----------------------------------------------------------------------

    /**
     * Retorna o {@code sub} do titular autenticado a partir do token Bearer
     * presente na requisição.
     */
    private String currentUserCode(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return null;
        }
        String token = auth.substring(7);
        try {
            return jwtCoreManager.getUserCodeFromJWT(token);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }
        return auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))
            || auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_DPO"));
    }

    private void exigeTitularOuAdmin(String subDoToken, HttpServletRequest request) {
        String meuSub = currentUserCode(request);
        if (meuSub == null) {
            throw new InsufficientAuthenticationException("Não foi possível identificar o titular autenticado");
        }
        if (!isAdmin() && !meuSub.equals(subDoToken)) {
            throw new AccessDeniedException("Titular não autorizado a operar este token");
        }
    }

    // -----------------------------------------------------------------------
    // Endpoints
    // -----------------------------------------------------------------------

    /**
     * Rotaciona um token: revoga o anterior e emite um novo com novo
     * {@code jti}.
     */
    @Operation(summary = "Rotaciona um token JWT", description = "Revoga o token informado e emite um novo token de acesso")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token rotacionado",
            content = @Content(schema = @Schema(implementation = TokenResponse.class))),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Token não encontrado")
    })
    @PostMapping("/refresh")
    @Transactional
    public ResponseEntity<TokenResponse> refresh(
            HttpServletRequest request,
            @RequestBody @jakarta.validation.Valid TokenRefreshRequest body) {
        String jti = body.jti();
        if (jti == null || jti.isBlank()) {
            throw new InsufficientAuthenticationException("jti do token não informado");
        }
        JwtTokenRecord antigo = registry.findByJti(jti)
            .orElseThrow(() -> new ResourceNotFoundException("Token não encontrado: " + jti));
        exigeTitularOuAdmin(antigo.getSub(), request);

        String novoJti = UUID.randomUUID().toString();
        Instant newExp = body.newExp() != null ? body.newExp() : Instant.now().plusSeconds(3600);
        String clientId = antigo.getClientId();
        String tipo = antigo.getTipo();

        JwtTokenRecord novo = rotationService.rotateNewJti(jti, novoJti, antigo.getSub(),
            newExp, "refresh", tipo, clientId);
        return ResponseEntity.ok(toResponse(novo));
    }

    /**
     * Revoga um token por {@code jti} ou todos os tokens ativos de um
     * {@code sub}.
     */
    @Operation(summary = "Revoga um token JWT", description = "Revoga um token por jti ou todos os tokens de um sub")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Token revogado"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Token não encontrado")
    })
    @PostMapping("/revoke")
    @Transactional
    public ResponseEntity<Void> revoke(HttpServletRequest request,
                                       @RequestBody @jakarta.validation.Valid TokenRevocationRequest body) {
        if (body.jti() != null && !body.jti().isBlank()) {
            JwtTokenRecord registro = registry.findByJti(body.jti())
                .orElseThrow(() -> new ResourceNotFoundException("Token não encontrado: " + body.jti()));
            exigeTitularOuAdmin(registro.getSub(), request);
            revocationService.revokeByJti(body.jti(), body.reason() != null ? body.reason() : "revogacao",
                currentUserCode(request));
        } else if (body.sub() != null && !body.sub().isBlank()) {
            if (!isAdmin() && !body.sub().equals(currentUserCode(request))) {
                throw new AccessDeniedException("Não autorizado a revogar tokens de outro titular");
            }
            revocationService.revokeBySub(body.sub(), body.reason() != null ? body.reason() : "revogacao",
                currentUserCode(request));
        } else {
            throw new InsufficientAuthenticationException("Informe jti ou sub para revogação");
        }
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Consulta o status de um token por {@code jti}.
     */
    @Operation(summary = "Consulta o status de um token", description = "Retorna o status e metadados de um token JWT")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status do token",
            content = @Content(schema = @Schema(implementation = TokenResponse.class))),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Token não encontrado")
    })
    @GetMapping("/{jti}/status")
    public ResponseEntity<TokenResponse> status(
            HttpServletRequest request,
            @PathVariable @Parameter(description = "JWT ID do token") String jti) {
        JwtTokenRecord registro = registry.findByJti(jti)
            .orElseThrow(() -> new ResourceNotFoundException("Token não encontrado: " + jti));
        exigeTitularOuAdmin(registro.getSub(), request);
        return ResponseEntity.ok(toResponse(registro));
    }

    /**
     * Lista tokens com paginação e filtros opcionais.
     * <p>
     * Um titular não-administrador vê apenas os seus próprios tokens
     * ({@code sub} forçado ao titular autenticado).
     */
    @Operation(summary = "Lista tokens JWT", description = "Retorna uma lista paginada de tokens com filtros opcionais")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tokens",
            content = @Content(schema = @Schema(implementation = TokenPage.class))),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping
    public ResponseEntity<TokenPage> list(HttpServletRequest request,
                                          @RequestParam(required = false) String sub,
                                          @RequestParam(required = false) String clientId,
                                          @RequestParam(required = false) String status,
                                          @RequestParam(required = false) String tipo,
                                          @RequestParam(required = false) @Parameter(description = "expira antes de (ISO-8601)") String expBefore,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        String meuSub = currentUserCode(request);
        if (meuSub == null) {
            throw new InsufficientAuthenticationException("Não foi possível identificar o titular autenticado");
        }
        if (!isAdmin() && sub != null && !sub.equals(meuSub)) {
            throw new AccessDeniedException("Não autorizado a listar tokens de outro titular");
        }
        if (!isAdmin()) {
            sub = meuSub;
        }
        final String filtroSub = sub;

        Specification<JwtTokenRecord> spec = (root, query, cb) -> cb.conjunction();
        if (filtroSub != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("sub"), filtroSub));
        }
        if (clientId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("clientId"), clientId));
        }
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), JwtTokenStatus.valueOf(status)));
        }
        if (tipo != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("tipo"), tipo));
        }
        if (expBefore != null) {
            spec = spec.and((root, query, cb) -> cb.lessThan(root.get("exp"), Instant.parse(expBefore)));
        }

        Page<JwtTokenRecord> pagina = repository.findAll(spec,
            PageRequest.of(page, size, Sort.by("exp").descending()));

        List<TokenResponse> content = pagina.getContent().stream().map(this::toResponse).toList();
        return ResponseEntity.ok(new TokenPage(content, pagina.getNumber(), pagina.getSize(), pagina.getTotalElements()));
    }

    // -----------------------------------------------------------------------
    // Mapeamento entidade -> DTO
    // -----------------------------------------------------------------------

    private TokenResponse toResponse(JwtTokenRecord r) {
        return new TokenResponse(r.getJti(), r.getSub(), r.getClientId(), r.getTipo(), r.getIat(),
            r.getExp(), r.getStatus() != null ? r.getStatus().name() : null,
            r.getRevokedAt(), r.getRevokedReason(), r.getRevokedBy());
    }
}
