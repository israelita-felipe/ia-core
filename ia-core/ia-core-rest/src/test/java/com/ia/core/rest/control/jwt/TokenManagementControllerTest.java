package com.ia.core.rest.control.jwt;

import com.ia.core.model.exception.ResourceNotFoundException;
import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.service.jwt.JwtTokenManagementUseCase;
import com.ia.core.security.service.model.jwt.JwtTokenDTO;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@DisplayName("Testes de autorizacao e mapeamento de TokenManagementController")
class TokenManagementControllerTest {

    private static final String JTI = "jti-abc";
    private static final Instant NOW = Instant.now();
    private static final Instant EXP = NOW.plusSeconds(3600);

    private JwtTokenDTO dto(String sub, String tipo) {
        return JwtTokenDTO.builder()
            .jti(JTI).sub(sub).clientId("client-1").tipo(tipo)
            .iat(NOW.minusSeconds(3600)).exp(EXP).status(JwtTokenStatus.ACTIVE).build();
    }

    @Test
    @DisplayName("Titular consegue consultar o status do proprio token")
    void titularConsultaStatusProprioToken() throws Exception {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        JwtTokenManagementUseCase service = mock(JwtTokenManagementUseCase.class);
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getHeader("Authorization")).thenReturn("Bearer token-de-sub-1");
        when(jwtCoreManager.getUserCodeFromJWT("token-de-sub-1")).thenReturn("sub-1");
        when(service.status(JTI, "Bearer token-de-sub-1")).thenReturn(dto("sub-1", "ACCESS"));

        TokenManagementController c = new TokenManagementController(service);

        JwtTokenDTO resp = c.status(request, JTI).getBody();

        assertThat(resp).isNotNull();
        assertThat(resp.getJti()).isEqualTo(JTI);
        assertThat(resp.getSub()).isEqualTo("sub-1");
        verify(service).status(JTI, "Bearer token-de-sub-1");
        verify(jwtCoreManager, never()).getUserCodeFromJWT(any());
    }

    @Test
    @DisplayName("Titular nao pode consultar token de outro titular (403)")
    void titularNaoPodeConsultarTokenDeOutroTitular() {
        JwtTokenManagementUseCase service = mock(JwtTokenManagementUseCase.class);
        when(service.status(JTI, "Bearer token-de-sub-2")).thenThrow(new AccessDeniedException("Titular não autorizado"));
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer token-de-sub-2");

        TokenManagementController c = new TokenManagementController(service);

        assertThatThrownBy(() -> c.status(request, JTI))
            .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("Token inexistente retorna 404")
    void tokenInexistenteRetorna404() {
        JwtTokenManagementUseCase service = mock(JwtTokenManagementUseCase.class);
        when(service.status("inexistente", "Bearer token-de-sub-1"))
            .thenThrow(new ResourceNotFoundException("Token não encontrado: inexistente"));
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer token-de-sub-1");

        TokenManagementController c = new TokenManagementController(service);

        assertThatThrownBy(() -> c.status(request, "inexistente"))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Refresh delega ao service passando jti, newExp e bearer")
    void refreshDelegaoAoService() {
        JwtTokenManagementUseCase service = mock(JwtTokenManagementUseCase.class);
        when(service.refresh(JTI, EXP, "Bearer token-de-sub-1")).thenReturn(dto("sub-1", "ACCESS"));
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer token-de-sub-1");

        TokenManagementController c = new TokenManagementController(service);

        com.ia.core.rest.control.jwt.dto.TokenRefreshRequest body =
            new com.ia.core.rest.control.jwt.dto.TokenRefreshRequest(JTI, EXP);
        JwtTokenDTO resp = c.refresh(request, body).getBody();

        assertThat(resp).isNotNull();
        assertThat(resp.getJti()).isEqualTo(JTI);
        verify(service).refresh(JTI, EXP, "Bearer token-de-sub-1");
    }

    @Test
    @DisplayName("Revoga por jti delega ao service")
    void revogaPorJtiDelegaoAoService() {
        JwtTokenManagementUseCase service = mock(JwtTokenManagementUseCase.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer token-de-sub-1");

        TokenManagementController c = new TokenManagementController(service);

        com.ia.core.rest.control.jwt.dto.TokenRevocationRequest body =
            new com.ia.core.rest.control.jwt.dto.TokenRevocationRequest(JTI, null, "teste");
        c.revoke(request, body);

        verify(service).revoke(JTI, null, "teste", "Bearer token-de-sub-1");
    }

    @Test
    @DisplayName("Revoga por sub delega ao service")
    void revogaPorSubDelegaoAoService() {
        JwtTokenManagementUseCase service = mock(JwtTokenManagementUseCase.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer token-de-sub-1");

        TokenManagementController c = new TokenManagementController(service);

        com.ia.core.rest.control.jwt.dto.TokenRevocationRequest body =
            new com.ia.core.rest.control.jwt.dto.TokenRevocationRequest(null, "sub-1", "teste");
        c.revoke(request, body);

        verify(service).revoke(null, "sub-1", "teste", "Bearer token-de-sub-1");
    }
}
