package com.ia.core.security.service.jwt;

import com.ia.core.model.exception.ResourceNotFoundException;
import com.ia.core.model.filter.FieldType;
import com.ia.core.model.filter.FilterRequest;
import com.ia.core.model.filter.Operator;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.jwt.JwtTokenMapper;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import com.ia.core.security.service.jwt.JwtTokenRevocationService;
import com.ia.core.security.service.jwt.JwtTokenRotationService;
import com.ia.core.security.service.jwt.config.JwtTokenServiceConfig;
import com.ia.core.security.service.jwt.port.JwtTokenRecordRepositoryPort;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.jwt.JwtTokenDTO;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@DisplayName("Testes de unidade para JwtTokenManagementService")
class JwtTokenManagementServiceTest {

    private static final String JTI = "jti-abc";
    private static final String TITULAR = "sub-1";
    private static final String TOKEN = "Bearer token-de-" + TITULAR;
    private static final Instant NOW = Instant.now();
    private static final Instant EXP = NOW.plusSeconds(3600);

    private JwtTokenRecord registro(String sub) {
        return JwtTokenRecord.builder()
            .jti(JTI).sub(sub).clientId("client-1").tipo("ACCESS")
            .iat(NOW.minusSeconds(3600)).exp(EXP).status(JwtTokenStatus.ACTIVE).build();
    }

    private JwtTokenServiceConfig testConfig(JwtCoreManager jwtCoreManager,
                                             JwtTokenRegistry jwtTokenRegistry,
                                             JwtTokenRevocationService jwtTokenRevocationService,
                                             JwtTokenRotationService jwtTokenRotationService,
                                             JwtTokenRecordRepositoryPort port,
                                             JwtTokenMapper mapper,
                                             SearchRequestMapper searchRequestMapper) {
        JwtTokenRecordRepositoryPort repository = port;
        Translator translator = mock(Translator.class);
        CoreAuthorizationManager authorizationManager = mock(CoreAuthorizationManager.class);
        LogOperationService logOperationService = mock(LogOperationService.class);
        AuditHandlerChain auditHandlerChain = mock(AuditHandlerChain.class);
        ContextBuilder contextBuilder = mock(ContextBuilder.class);
        ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
        return new JwtTokenServiceConfig(
            repository, mapper, searchRequestMapper, translator,
            authorizationManager, logOperationService, auditHandlerChain,
            contextBuilder, List.of(), eventPublisher,
            jwtCoreManager, jwtTokenRegistry, jwtTokenRevocationService, jwtTokenRotationService);
    }

    private JwtTokenManagementService serviceWith(JwtCoreManager jwtCoreManager,
                                                  JwtTokenRegistry jwtTokenRegistry,
                                                  JwtTokenRevocationService jwtTokenRevocationService,
                                                  JwtTokenRotationService jwtTokenRotationService,
                                                  JwtTokenRecordRepositoryPort port,
                                                  JwtTokenMapper mapper,
                                                  SearchRequestMapper searchRequestMapper) {
        return new JwtTokenManagementService(
            testConfig(jwtCoreManager, jwtTokenRegistry, jwtTokenRevocationService, jwtTokenRotationService, port, mapper, searchRequestMapper));
    }

    @Test
    @DisplayName("Refresh rotaciona token do titular e retorna o novo DTO")
    void refreshRotacionaTokenDoTitular() {
        JwtTokenRecord novo = registro("sub-2");
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        when(jwtCoreManager.getUserCodeFromJWT(anyString())).thenReturn(TITULAR);
        JwtTokenRegistry jwtTokenRegistry = mock(JwtTokenRegistry.class);
        when(jwtTokenRegistry.findByJti(JTI)).thenReturn(java.util.Optional.of(registro(TITULAR)));
        JwtTokenRotationService rotation = mock(JwtTokenRotationService.class);
        when(rotation.rotateNewJti(anyString(), anyString(), eq(TITULAR), any(), eq("refresh"), anyString(), anyString()))
            .thenReturn(novo);
        JwtTokenMapper mapper = mock(JwtTokenMapper.class);
        when(mapper.toDTO(novo)).thenReturn(JwtTokenDTO.builder().jti("novo-jti").build());

        JwtTokenManagementService s = serviceWith(jwtCoreManager, jwtTokenRegistry,
            mock(JwtTokenRevocationService.class), rotation,
            mock(JwtTokenRecordRepositoryPort.class), mapper, mock(SearchRequestMapper.class));

        JwtTokenDTO resultado = s.refresh(JTI, EXP, TOKEN);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getJti()).isEqualTo("novo-jti");
        verify(rotation).rotateNewJti(eq(JTI), anyString(), eq(TITULAR), any(), eq("refresh"), anyString(), anyString());
    }

    @Test
    @DisplayName("Refresh recusa titular diferente do token")
    void refreshRecusaTitularDiferente() {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        when(jwtCoreManager.getUserCodeFromJWT(anyString())).thenReturn("outro");
        JwtTokenRegistry jwtTokenRegistry = mock(JwtTokenRegistry.class);
        when(jwtTokenRegistry.findByJti(JTI)).thenReturn(java.util.Optional.of(registro(TITULAR)));
        JwtTokenMapper mapper = mock(JwtTokenMapper.class);
        JwtTokenManagementService s = serviceWith(jwtCoreManager, jwtTokenRegistry,
            mock(JwtTokenRevocationService.class), mock(JwtTokenRotationService.class),
            mock(JwtTokenRecordRepositoryPort.class), mapper, mock(SearchRequestMapper.class));

        assertThatThrownBy(() -> s.refresh(JTI, EXP, TOKEN))
            .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("Refresh token inexistente lança ResourceNotFoundException")
    void refreshTokenInexistente() {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        when(jwtCoreManager.getUserCodeFromJWT(anyString())).thenReturn(TITULAR);
        JwtTokenRegistry jwtTokenRegistry = mock(JwtTokenRegistry.class);
        when(jwtTokenRegistry.findByJti(JTI)).thenReturn(java.util.Optional.empty());
        JwtTokenMapper mapper = mock(JwtTokenMapper.class);
        JwtTokenManagementService s = serviceWith(jwtCoreManager, jwtTokenRegistry,
            mock(JwtTokenRevocationService.class), mock(JwtTokenRotationService.class),
            mock(JwtTokenRecordRepositoryPort.class), mapper, mock(SearchRequestMapper.class));

        assertThatThrownBy(() -> s.refresh(JTI, EXP, TOKEN))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Revoke por jti do titular chama revocation service")
    void revokeDoTitular() {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        when(jwtCoreManager.getUserCodeFromJWT(anyString())).thenReturn(TITULAR);
        JwtTokenRegistry jwtTokenRegistry = mock(JwtTokenRegistry.class);
        when(jwtTokenRegistry.findByJti(JTI)).thenReturn(java.util.Optional.of(registro(TITULAR)));
        JwtTokenRevocationService revocation = mock(JwtTokenRevocationService.class);
        JwtTokenMapper mapper = mock(JwtTokenMapper.class);
        JwtTokenManagementService s = serviceWith(jwtCoreManager, jwtTokenRegistry, revocation,
            mock(JwtTokenRotationService.class), mock(JwtTokenRecordRepositoryPort.class), mapper, mock(SearchRequestMapper.class));

        int revogados = s.revoke(JTI, null, "teste", TOKEN);

        assertThat(revogados).isEqualTo(1);
        verify(revocation).revokeByJti(JTI, "teste", TITULAR);
    }

    @Test
    @DisplayName("Revoke por jti recusa titular diferente")
    void revokeRecusaTitularDiferente() {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        when(jwtCoreManager.getUserCodeFromJWT(anyString())).thenReturn("outro");
        JwtTokenRegistry jwtTokenRegistry = mock(JwtTokenRegistry.class);
        when(jwtTokenRegistry.findByJti(JTI)).thenReturn(java.util.Optional.of(registro(TITULAR)));
        JwtTokenMapper mapper = mock(JwtTokenMapper.class);
        JwtTokenManagementService s = serviceWith(jwtCoreManager, jwtTokenRegistry,
            mock(JwtTokenRevocationService.class), mock(JwtTokenRotationService.class),
            mock(JwtTokenRecordRepositoryPort.class), mapper, mock(SearchRequestMapper.class));

        assertThatThrownBy(() -> s.revoke(JTI, null, "teste", TOKEN))
            .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("Revoke por sub apenas quando sub igual ao titular")
    void revokePorSubApenasTitular() {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        when(jwtCoreManager.getUserCodeFromJWT(anyString())).thenReturn(TITULAR);
        JwtTokenRevocationService revocation = mock(JwtTokenRevocationService.class);
        when(revocation.revokeBySub(TITULAR, "teste", TITULAR)).thenReturn(3);
        JwtTokenMapper mapper = mock(JwtTokenMapper.class);
        JwtTokenManagementService s = serviceWith(jwtCoreManager, mock(JwtTokenRegistry.class), revocation,
            mock(JwtTokenRotationService.class), mock(JwtTokenRecordRepositoryPort.class), mapper, mock(SearchRequestMapper.class));

        int revogados = s.revoke(null, TITULAR, "teste", TOKEN);

        assertThat(revogados).isEqualTo(3);
        verify(revocation).revokeBySub(TITULAR, "teste", TITULAR);
    }

    @Test
    @DisplayName("Revoke por sub recusa sub diferente do titular")
    void revokePorSubRecusaSubDiferente() {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        when(jwtCoreManager.getUserCodeFromJWT(anyString())).thenReturn(TITULAR);
        JwtTokenMapper mapper = mock(JwtTokenMapper.class);
        JwtTokenManagementService s = serviceWith(jwtCoreManager, mock(JwtTokenRegistry.class),
            mock(JwtTokenRevocationService.class), mock(JwtTokenRotationService.class),
            mock(JwtTokenRecordRepositoryPort.class), mapper, mock(SearchRequestMapper.class));

        assertThatThrownBy(() -> s.revoke(null, "outro", "teste", TOKEN))
            .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("Status consulta registro do titular")
    void statusConsultaRegistroDoTitular() {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        when(jwtCoreManager.getUserCodeFromJWT(anyString())).thenReturn(TITULAR);
        JwtTokenRecord reg = registro(TITULAR);
        JwtTokenRegistry jwtTokenRegistry = mock(JwtTokenRegistry.class);
        when(jwtTokenRegistry.findByJti(JTI)).thenReturn(java.util.Optional.of(reg));
        JwtTokenMapper mapper = mock(JwtTokenMapper.class);
        when(mapper.toDTO(reg)).thenReturn(JwtTokenDTO.builder().jti(JTI).sub(TITULAR).build());
        JwtTokenManagementService s = serviceWith(jwtCoreManager, jwtTokenRegistry,
            mock(JwtTokenRevocationService.class), mock(JwtTokenRotationService.class),
            mock(JwtTokenRecordRepositoryPort.class), mapper, mock(SearchRequestMapper.class));

        JwtTokenDTO resultado = s.status(JTI, TOKEN);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getJti()).isEqualTo(JTI);
        verify(jwtTokenRegistry).findByJti(JTI);
    }

    @Test
    @DisplayName("Status recusa titular diferente")
    void statusRecusaTitularDiferente() {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        when(jwtCoreManager.getUserCodeFromJWT(anyString())).thenReturn("outro");
        JwtTokenRegistry jwtTokenRegistry = mock(JwtTokenRegistry.class);
        when(jwtTokenRegistry.findByJti(JTI)).thenReturn(java.util.Optional.of(registro(TITULAR)));
        JwtTokenMapper mapper = mock(JwtTokenMapper.class);
        JwtTokenManagementService s = serviceWith(jwtCoreManager, jwtTokenRegistry,
            mock(JwtTokenRevocationService.class), mock(JwtTokenRotationService.class),
            mock(JwtTokenRecordRepositoryPort.class), mapper, mock(SearchRequestMapper.class));

        assertThatThrownBy(() -> s.status(JTI, TOKEN))
            .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("List impõe sub do titular e delega ao port")
    void listImpõeSubDoTitular() {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        when(jwtCoreManager.getUserCodeFromJWT(anyString())).thenReturn(TITULAR);
        JwtTokenRecordRepositoryPort port = mock(JwtTokenRecordRepositoryPort.class);

        SearchRequestDTO request = SearchRequestDTO.builder()
            .filters(List.of(FilterRequestDTO.builder().key("clientId").operator(OperatorDTO.EQUAL)
                .fieldType(FieldType.STRING).value("c1").build()))
            .page(0).size(10).build();
        SearchRequest modelRequest = SearchRequest.builder()
            .filters(List.of(FilterRequest.builder().key("clientId").operator(Operator.EQUAL)
                .fieldType(FieldType.STRING).value("c1").build()))
            .page(0).size(10).build();
        SearchRequestMapper searchRequestMapper = mock(SearchRequestMapper.class);
        when(searchRequestMapper.toModel(request)).thenReturn(modelRequest);
        when(port.findAll(any(SearchRequest.class))).thenReturn(mock(Page.class));
        JwtTokenMapper mapper = mock(JwtTokenMapper.class);
        when(mapper.toDTO(any())).thenReturn(JwtTokenDTO.builder().build());
        JwtTokenManagementService s = serviceWith(jwtCoreManager, mock(JwtTokenRegistry.class),
            mock(JwtTokenRevocationService.class), mock(JwtTokenRotationService.class), port, mapper, searchRequestMapper);

        s.list(request, TOKEN);

        verify(searchRequestMapper).toModel(request);
        verify(port).findAll(argThat((SearchRequest sr) -> {
            List<FilterRequest> fs = sr.getFilters();
            return fs != null
                && fs.stream().anyMatch(f -> "sub".equals(f.getKey()) && TITULAR.equals(f.getValue()))
                && !fs.stream().anyMatch(f -> "sub".equals(f.getKey()) && !TITULAR.equals(f.getValue()));
        }));
    }

    @Test
    @DisplayName("Bearer nulo lança InsufficientAuthenticationException no service")
    void bearerNuloLancaInsufficientAuthenticationException() {
        JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        JwtTokenManagementService s = serviceWith(jwtCoreManager, mock(JwtTokenRegistry.class),
            mock(JwtTokenRevocationService.class), mock(JwtTokenRotationService.class),
            mock(JwtTokenRecordRepositoryPort.class), mock(JwtTokenMapper.class),
            mock(SearchRequestMapper.class));

        assertThatThrownBy(() -> s.status(JTI, null))
            .isInstanceOf(InsufficientAuthenticationException.class);
    }
}
