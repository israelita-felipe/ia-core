package com.ia.core.security.service.jwt;

import com.ia.core.model.exception.ResourceNotFoundException;
import com.ia.core.model.filter.FieldType;
import com.ia.core.model.filter.FilterRequest;
import com.ia.core.model.filter.Operator;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.service.jwt.port.JwtTokenRecordRepositoryPort;
import com.ia.core.security.service.CrudSecuredBaseService;
import com.ia.core.security.service.jwt.config.JwtTokenServiceConfig;
import com.ia.core.security.service.model.jwt.JwtTokenDTO;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.annotations.TransactionalWrite;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Serviço de aplicação para gerenciamento de tokens JWT.
 * <p>
 * Estende {@link CrudSecuredBaseService} para herdar as operações de
 * CRUD seguro ({@code count}, {@code find}, {@code findAll}, {@code save},
 * {@code delete}) com controle de autorização e transação, e
 * implementa {@link JwtTokenManagementUseCase} adicionando operações
 * específicas de rotação e revogação.
 * <p>
 * Todas as dependências são obtidas via {@link JwtTokenServiceConfig}
 * (getConfig()), seguindo o padrão estabelecido por
 * {@code PrivilegeService}. O controller não conhece nenhum desses
 * componentes.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see CrudSecuredBaseService
 * @see JwtTokenManagementUseCase
 * @see JwtTokenDTO
 * @see JwtTokenMapper
 * @see JwtTokenRegistry
 * @see JwtTokenRevocationService
 * @see JwtTokenRotationService
 */
@Service
public class JwtTokenManagementService
    extends CrudSecuredBaseService<JwtTokenRecord, JwtTokenDTO>
    implements JwtTokenManagementUseCase {

    private final JwtCoreManager jwtCoreManager;
    private final JwtTokenRegistry jwtTokenRegistry;
    private final JwtTokenRevocationService jwtTokenRevocationService;
    private final JwtTokenRotationService jwtTokenRotationService;

    /**
     * Construtor com injeção de dependências.
     * <p>
     * Recebe apenas a configuração do serviço; os demais
     * componentes (repositório, mapper, validadores, serviços de
     * segurança) são obtidos via {@code getConfig()}.
     *
     * @param config configuração do serviço seguro de tokens
     */
    public JwtTokenManagementService(JwtTokenServiceConfig config) {
        super(config);
        this.jwtCoreManager = config.getJwtCoreManager();
        this.jwtTokenRegistry = config.getJwtTokenRegistry();
        this.jwtTokenRevocationService = config.getJwtTokenRevocationService();
        this.jwtTokenRotationService = config.getJwtTokenRotationService();
    }

    /**
     * Retorna a porta de repositório tipada.
     *
     * @return porta de persistência de registros de token
     */
    private JwtTokenRecordRepositoryPort getTokenRepositoryPort() {
        return (JwtTokenRecordRepositoryPort) getRepository();
    }

    /**
     * Extrai o {@code sub} do titular autenticado a partir do token Bearer.
     *
     * @param tokenBearer token Bearer completo (incluindo o prefixo {@code Bearer })
     * @return subject (sub) do titular autenticado
     * @throws InsufficientAuthenticationException se não for possível extrair o titular
     */
    private String extrairTitular(String tokenBearer) {
        if (tokenBearer == null || tokenBearer.isBlank()) {
            throw new org.springframework.security.authentication.InsufficientAuthenticationException(
                "Não foi possível identificar o titular autenticado");
        }
        try {
            String titular = jwtCoreManager.getUserCodeFromJWT(tokenBearer);
            if (titular == null || titular.isBlank()) {
                throw new org.springframework.security.authentication.InsufficientAuthenticationException(
                    "Não foi possível identificar o titular autenticado");
            }
            return titular;
        } catch (Exception e) {
            throw new org.springframework.security.authentication.InsufficientAuthenticationException(
                "Não foi possível identificar o titular autenticado", e);
        }
    }

    /**
     * Exige que o token pertença ao titular autenticado.
     *
     * @param titularDoToken   subject do token consultado/revogado
     * @param titularAutenticado subject do titular autenticado
     * @throws AccessDeniedException quando os titulares não coincidirem
     */
    private void exigeTitular(String titularDoToken, String titularAutenticado) {
        if (!titularDoToken.equals(titularAutenticado)) {
            throw new AccessDeniedException("Titular não autorizado a operar este token");
        }
    }

    /**
     * Retorna o nome do tipo de funcionalidade para controle de acesso.
     *
     * @return nome do tipo de funcionalidade
     */
    @Override
    public String getFunctionalityTypeName() {
        return "JWT_TOKEN_MANAGEMENT";
    }

    // -----------------------------------------------------------------------
    // CrudUseCase overrides
    // -----------------------------------------------------------------------

    /**
     * Salva (cria) um novo registro de token a partir do DTO informado.
     *
     * @param toSave DTO do token a ser criado
     * @return DTO do token salvo
     */
    @TransactionalWrite
    @Override
    public JwtTokenDTO save(JwtTokenDTO toSave) {
        JwtTokenRecord record = getMapper().toModel(toSave);
        JwtTokenRecord salvo = jwtTokenRegistry.register(
            record.getJti(), record.getSub(), record.getClientId(), record.getTipo(),
            record.getIat(), record.getExp(), null, null, null);
        return getMapper().toDTO(salvo);
    }

    /**
     * Revoga o token identificado pelo ID da entidade.
     *
     * @param id identificador da entidade do token
     */
    @TransactionalWrite
    @Override
    public void delete(Long id) {
        JwtTokenRecord record = getTokenRepositoryPort().findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Token não encontrado: " + id));
        jwtTokenRevocationService.revokeByJti(record.getJti(), "exclusao", record.getSub());
    }

    // -----------------------------------------------------------------------
    // JwtTokenManagementUseCase custom methods
    // -----------------------------------------------------------------------

    @Override
    @TransactionalWrite
    public JwtTokenDTO refresh(String jti, Instant newExp, String tokenBearer) {
        String titular = extrairTitular(tokenBearer);
        JwtTokenRecord antigo = jwtTokenRegistry.findByJti(jti)
            .orElseThrow(() -> new ResourceNotFoundException("Token não encontrado: " + jti));
        exigeTitular(antigo.getSub(), titular);

        String novoJti = UUID.randomUUID().toString();
        Instant exp = newExp != null ? newExp : Instant.now().plusSeconds(3600);
        JwtTokenRecord novo = jwtTokenRotationService.rotateNewJti(
            jti, novoJti, antigo.getSub(), exp, "refresh", antigo.getTipo(), antigo.getClientId());
        return getMapper().toDTO(novo);
    }

    @Override
    @TransactionalWrite
    public int revoke(String jti, String sub, String reason, String tokenBearer) {
        String titular = extrairTitular(tokenBearer);
        if (jti != null && !jti.isBlank()) {
            JwtTokenRecord registro = jwtTokenRegistry.findByJti(jti)
                .orElseThrow(() -> new ResourceNotFoundException("Token não encontrado: " + jti));
            exigeTitular(registro.getSub(), titular);
            jwtTokenRevocationService.revokeByJti(jti, reason != null ? reason : "revogacao", titular);
            return 1;
        }
        if (sub != null && !sub.isBlank()) {
            if (!sub.equals(titular)) {
                throw new AccessDeniedException("Não autorizado a revogar tokens de outro titular");
            }
            return jwtTokenRevocationService.revokeBySub(sub, reason != null ? reason : "revogacao", titular);
        }
        throw new org.springframework.security.authentication.InsufficientAuthenticationException(
            "Informe jti ou sub para revogação");
    }

    @Override
    @TransactionalReadOnly
    public JwtTokenDTO status(String jti, String tokenBearer) {
        String titular = extrairTitular(tokenBearer);
        JwtTokenRecord registro = jwtTokenRegistry.findByJti(jti)
            .orElseThrow(() -> new ResourceNotFoundException("Token não encontrado: " + jti));
        exigeTitular(registro.getSub(), titular);
        return getMapper().toDTO(registro);
    }

    @Override
    @TransactionalReadOnly
    public Page<JwtTokenDTO> list(SearchRequestDTO request, String tokenBearer) {
        String titular = extrairTitular(tokenBearer);
        // Força o titular no sub: um titular não-administrador vê apenas seus tokens.
        // Não há autorização por role; o sub da requisição é ignorado a favor do titular.
        SearchRequest filtrado = getSearchRequestMapper().toModel(request);
        List<FilterRequest> filters = new ArrayList<>();
        filters.add(FilterRequest.builder()
            .key("sub").operator(Operator.EQUAL)
            .fieldType(FieldType.STRING).value(titular).build());
        if (filtrado.getFilters() != null) {
            for (FilterRequest f : filtrado.getFilters()) {
                if (!"sub".equals(f.getKey())) {
                    filters.add(f);
                }
            }
        }
        filtrado.setFilters(filters);
        filtrado.setSorts(filtrado.getSorts() != null ? filtrado.getSorts() : List.of());
        filtrado.setPage(filtrado.getPage() != null ? filtrado.getPage() : 0);
        filtrado.setSize(filtrado.getSize() != null ? filtrado.getSize() : 20);
        Page<JwtTokenRecord> pagina = getTokenRepositoryPort().findAll(filtrado);
        return pagina.map(getMapper()::toDTO);
    }
}
