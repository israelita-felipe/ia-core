package com.ia.core.rest.control.jwt;

import com.ia.core.rest.control.jwt.dto.TokenResponse;
import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.service.jwt.JwtTokenRecordRepository;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import com.ia.core.security.service.jwt.JwtTokenRevocationService;
import com.ia.core.security.service.jwt.JwtTokenRotationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@DisplayName("Testes de autorizacao e mapeamento de TokenManagementController")
class TokenManagementControllerTest {

    private static final String JTI = "jti-abc";
    private static final Instant NOW = Instant.now();
    private static final Instant EXP = NOW.plusSeconds(3600);

    private JwtTokenRecord registro(String sub, String tipo) {
        return JwtTokenRecord.builder()
            .jti(JTI).sub(sub).clientId("client-1").tipo(tipo)
            .iat(NOW.minusSeconds(3600)).exp(EXP).status(JwtTokenStatus.ACTIVE).build();
    }

    private Object[] build(boolean admin, String meuSub, JwtTokenRecord record) {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        JwtTokenRecordRepository repository = mock(JwtTokenRecordRepository.class);
        JwtTokenRevocationService revocation = mock(JwtTokenRevocationService.class);
        JwtTokenRotationService rotation = mock(JwtTokenRotationService.class);
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getHeader("Authorization")).thenReturn("Bearer token-de-" + meuSub);
        when(jwtCoreManager.getUserCodeFromJWT("token-de-" + meuSub)).thenReturn(meuSub);
        when(registry.findByJti(JTI)).thenReturn(java.util.Optional.ofNullable(record));

        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
            new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                meuSub, null,
                admin ? List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))
                    : List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"))));

        TokenManagementController c = new TokenManagementController(
            jwtCoreManager, registry, repository, revocation, rotation);
        return new Object[]{c, registry, request};
    }

    @Test
    @DisplayName("Titular consegue consultar o status do proprio token")
    void titularConsultaStatusProprioToken() throws Exception {
        Object[] b = build(false, "sub-1", registro("sub-1", "ACCESS"));
        TokenManagementController c = (TokenManagementController) b[0];
        HttpServletRequest request = (HttpServletRequest) b[2];
        TokenResponse resp = c.status(request, JTI).getBody();
        assertThat(resp).isNotNull();
        assertThat(resp.jti()).isEqualTo(JTI);
        assertThat(resp.sub()).isEqualTo("sub-1");
    }

    @Test
    @DisplayName("Titular nao pode consultar token de outro titular (403)")
    void titularNaoPodeConsultarTokenDeOutroTitular() {
        Object[] b = build(false, "sub-2", registro("sub-1", "ACCESS"));
        TokenManagementController c = (TokenManagementController) b[0];
        HttpServletRequest request = (HttpServletRequest) b[2];
        assertThatThrownBy(() -> c.status(request, JTI))
            .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
    }

    @Test
    @DisplayName("Administrador pode consultar token de qualquer titular")
    void administradorPodeConsultarTokenDeQualquerTitular() throws Exception {
        Object[] b = build(true, "admin", registro("sub-1", "ACCESS"));
        TokenManagementController c = (TokenManagementController) b[0];
        HttpServletRequest request = (HttpServletRequest) b[2];
        TokenResponse resp = c.status(request, JTI).getBody();
        assertThat(resp).isNotNull();
    }

    @Test
    @DisplayName("Token inexistente retorna 404")
    void tokenInexistenteRetorna404() {
        Object[] b = build(false, "sub-1", null);
        TokenManagementController c = (TokenManagementController) b[0];
        HttpServletRequest request = (HttpServletRequest) b[2];
        assertThatThrownBy(() -> c.status(request, "inexistente"))
            .isInstanceOf(com.ia.core.model.exception.ResourceNotFoundException.class);
    }
}
