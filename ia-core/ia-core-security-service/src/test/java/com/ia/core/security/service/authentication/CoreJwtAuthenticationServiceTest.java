package com.ia.core.security.service.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.security.model.privilege.PrivilegeType;
import com.ia.core.security.model.user.User;
import com.ia.core.security.service.config.SecurityConfigurationProvider;
import com.ia.core.security.service.config.SecurityProperties;
import com.ia.core.security.service.exception.InvalidPasswordException;
import com.ia.core.security.service.exception.UserNotFountException;
import com.ia.core.security.service.model.authentication.JwtAuthenticationResponseDTO;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.privilege.port.PrivilegeRepositoryPort;
import com.ia.core.security.service.user.port.UserRepositoryPort;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.BaseEntityMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link CoreJwtAuthenticationService} e dos métodos default de
 * {@link JwtAuthenticationService}: login, refresh, geração de tokens,
 * inicialização da segurança e criação do primeiro usuário.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CoreJwtAuthenticationService")
class CoreJwtAuthenticationServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PrivilegeRepositoryPort privilegeRepository;

    @Mock
    private BaseEntityMapper<User, UserDTO> mapper;

    @Mock
    private JwtCoreManager jwtCoreManager;

    private SecurityConfigurationProvider securityConfigurationProvider;
    private SecurityProperties securityProperties;
    private CoreJwtAuthenticationService service;

    @BeforeEach
    void setUp() {
        securityProperties = new SecurityProperties();
        securityProperties.getJwt().setExpiration(60_000L);
        securityProperties.getJwt().setRefreshExpiration(120_000L);
        securityConfigurationProvider = org.mockito.Mockito.mock(SecurityConfigurationProvider.class);
        lenient().when(securityConfigurationProvider.getSecurityProperties()).thenReturn(securityProperties);
        service = new CoreJwtAuthenticationService(
            userRepository, privilegeRepository, mapper, jwtCoreManager, securityConfigurationProvider);
    }

    private static UserDTO userDTO() {
        return UserDTO.builder()
            .userCode("usuario")
            .userName("Nome")
            .password("senha")
            .build();
    }

    private final UserDTO dto = userDTO();

    private static AuthenticationRequest refreshRequest(String codUsuario, String refreshToken) {
        AuthenticationRequest request = new AuthenticationRequest(codUsuario, null);
        request.setRefreshToken(refreshToken);
        return request;
    }

    @Test
    @DisplayName("Expõe o JwtManager injetado")
    void getJwtManager() {
        assertThat(service.getJwtManager()).isSameAs(jwtCoreManager);
    }

    @Test
    @DisplayName("Expõe as expirações configuradas")
    void expiracoes() {
        assertThat(service.getExpirationTime()).isEqualTo(60_000L);
        assertThat(service.getRefreshExpirationTime()).isEqualTo(120_000L);
    }

    @Nested
    @DisplayName("getUser")
    class GetUserTests {

        @Test
        @DisplayName("Retorna o DTO do usuário encontrado")
        void encontrado() throws UserNotFountException {
            User user = new User();
            when(userRepository.findByUserCode("usuario")).thenReturn(Optional.of(user));
            when(mapper.toDTO(user)).thenReturn(dto);

            assertThat(service.getUser(new AuthenticationRequest("usuario", "senha")))
                .isSameAs(dto);
        }

        @Test
        @DisplayName("Usuário inexistente lança UserNotFountException")
        void naoEncontrado() {
            when(userRepository.findByUserCode("usuario")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getUser(new AuthenticationRequest("usuario", "senha")))
                .isInstanceOf(UserNotFountException.class)
                .hasFieldOrPropertyWithValue("userCode", "usuario");
        }

        @Test
        @DisplayName("Request ou código nulos lançam NullPointerException")
        void nulos() {
            assertThatThrownBy(() -> service.getUser(null)).isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> service.getUser(new AuthenticationRequest(null, "senha")))
                .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("initializeSecurity/createFirstUser")
    class PrimeiroUsuarioTests {

        @Test
        @DisplayName("initializeSecurity é true quando não há usuários")
        void initializeSemUsuarios() {
            when(userRepository.count()).thenReturn(0L);

            assertThat(service.initializeSecurity()).isTrue();
        }

        @Test
        @DisplayName("initializeSecurity é false quando já há usuários")
        void initializeComUsuarios() {
            when(userRepository.count()).thenReturn(1L);

            assertThat(service.initializeSecurity()).isFalse();
        }

        @Test
        @DisplayName("Cria o primeiro usuário com todos os privilégios e operações")
        void criaPrimeiroUsuario() throws ServiceException {
            when(userRepository.count()).thenReturn(0L);
            when(privilegeRepository.findAll()).thenReturn(List.of(
                Privilege.builder().name("ADMIN").type(PrivilegeType.SYSTEM).build()));
            User saved = new User();
            when(userRepository.save(any(User.class))).thenReturn(saved);
            when(mapper.toDTO(saved)).thenReturn(dto);

            UserDTO result = service.createFirstUser(new AuthenticationRequest("admin", "senha"));

            assertThat(result).isSameAs(dto);
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Sem privilégios no repositório o usuário é criado com conjunto vazio")
        void semPrivilegios() throws ServiceException {
            when(userRepository.count()).thenReturn(0L);
            when(privilegeRepository.findAll()).thenReturn(null);
            when(userRepository.save(any(User.class))).thenReturn(new User());
            when(mapper.toDTO(any(User.class))).thenReturn(dto);

            assertThat(service.createFirstUser(new AuthenticationRequest("admin", "senha")))
                .isSameAs(dto);
        }

        @Test
        @DisplayName("Segurança já inicializada lança ServiceException")
        void jaInicializado() {
            when(userRepository.count()).thenReturn(2L);

            assertThatThrownBy(() -> service.createFirstUser(new AuthenticationRequest("admin", "senha")))
                .isInstanceOf(ServiceException.class);
        }

        @Test
        @DisplayName("Request, código ou senha nulos lançam NullPointerException")
        void nulos() {
            assertThatThrownBy(() -> service.createFirstUser(null))
                .isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> service.createFirstUser(new AuthenticationRequest(null, "senha")))
                .isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> service.createFirstUser(new AuthenticationRequest("admin", null)))
                .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("login/refresh/generateToken")
    class TokensTests {

        @Test
        @DisplayName("Login com senha correta gera token de acesso e refresh")
        void loginComSucesso() throws Exception {
            User user = new User();
            when(userRepository.findByUserCode("usuario")).thenReturn(Optional.of(user));
            when(mapper.toDTO(user)).thenReturn(dto);
            when(jwtCoreManager.generateToken(eq("usuario"), eq("Nome"), anyLong(), anyCollection()))
                .thenReturn("acesso");
            when(jwtCoreManager.generateRefreshToken("usuario", "Nome", 120_000L))
                .thenReturn("refresh");

            var response = service.login(new AuthenticationRequest("usuario", "senha"),
                (armazenada, informada) -> true);

            assertThat(response).isInstanceOf(JwtAuthenticationResponseDTO.class);
            JwtAuthenticationResponseDTO dto = (JwtAuthenticationResponseDTO) response;
            assertThat(dto.getToken()).isEqualTo("acesso");
            assertThat(dto.getRefreshToken()).isEqualTo("refresh");
        }

        @Test
        @DisplayName("Login com senha incorreta lança InvalidPasswordException")
        void loginComSenhaIncorreta() {
            User user = new User();
            when(userRepository.findByUserCode("usuario")).thenReturn(Optional.of(user));
            when(mapper.toDTO(user)).thenReturn(dto);

            assertThatThrownBy(() -> service.login(new AuthenticationRequest("usuario", "errada"),
                (armazenada, informada) -> false))
                .isInstanceOf(InvalidPasswordException.class);
        }

        @Test
        @DisplayName("Refresh sem token lança InvalidPasswordException")
        void refreshSemToken() {
            assertThatThrownBy(() -> service.refreshToken(new AuthenticationRequest("usuario", null)))
                .isInstanceOf(InvalidPasswordException.class);
            assertThatThrownBy(() -> service.refreshToken(new AuthenticationRequest("usuario", "")))
                .isInstanceOf(InvalidPasswordException.class);
        }

        @Test
        @DisplayName("Refresh com token inválido lança InvalidPasswordException")
        void refreshTokenInvalido() {
            when(jwtCoreManager.validateRefreshToken("refresh")).thenReturn(false);

            assertThatThrownBy(() -> service.refreshToken(refreshRequest("usuario", "refresh")))
                .isInstanceOf(InvalidPasswordException.class);
        }

        @Test
        @DisplayName("Refresh sem código de usuário no token lança InvalidPasswordException")
        void refreshSemUsuario() {
            when(jwtCoreManager.validateRefreshToken("refresh")).thenReturn(true);
            when(jwtCoreManager.getUserCodeFromJWT("refresh")).thenReturn(null);

            assertThatThrownBy(() -> service.refreshToken(refreshRequest("usuario", "refresh")))
                .isInstanceOf(InvalidPasswordException.class);
        }

        @Test
        @DisplayName("Refresh de usuário inexistente lança UserNotFountException")
        void refreshUsuarioInexistente() {
            when(jwtCoreManager.validateRefreshToken("refresh")).thenReturn(true);
            when(jwtCoreManager.getUserCodeFromJWT("refresh")).thenReturn("fantasma");
            when(userRepository.findByUserCode("fantasma")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.refreshToken(refreshRequest("fantasma", "refresh")))
                .isInstanceOf(UserNotFountException.class);
        }

        @Test
        @DisplayName("Refresh válido gera novo token de acesso mantendo o refresh")
        void refreshComSucesso() throws Exception {
            User user = new User();
            when(jwtCoreManager.validateRefreshToken("refresh")).thenReturn(true);
            when(jwtCoreManager.getUserCodeFromJWT("refresh")).thenReturn("usuario");
            when(userRepository.findByUserCode("usuario")).thenReturn(Optional.of(user));
            when(mapper.toDTO(user)).thenReturn(dto);
            when(jwtCoreManager.generateToken(eq("usuario"), eq("Nome"), anyLong(), anyCollection()))
                .thenReturn("novo-acesso");

            JwtAuthenticationResponseDTO response =
                (JwtAuthenticationResponseDTO) service.refreshToken(refreshRequest("usuario", "refresh"));

            assertThat(response.getToken()).isEqualTo("novo-acesso");
            assertThat(response.getRefreshToken()).isEqualTo("refresh");
        }

        @Test
        @DisplayName("generateToken mapeia os privilégios do usuário para as funcionalidades")
        void generateTokenComPrivilegios() {
            UserDTO user = userDTO();
            user.setPrivileges(Set.of(com.ia.core.security.service.model.user.UserPrivilegeDTO.builder()
                .privilege(com.ia.core.security.service.model.privilege.PrivilegeDTO.builder()
                    .name("ADMIN").build())
                .build()));
            when(jwtCoreManager.generateToken(eq("usuario"), eq("Nome"), anyLong(), anyCollection()))
                .thenReturn("acesso");
            when(jwtCoreManager.generateRefreshToken("usuario", "Nome", 120_000L))
                .thenReturn("refresh");

            JwtAuthenticationResponseDTO dto = service.generateToken(user);

            assertThat(dto.getToken()).isEqualTo("acesso");
            verify(jwtCoreManager).generateToken(eq("usuario"), eq("Nome"), anyLong(),
                eq(Set.of("ADMIN")));
        }

        @Test
        @DisplayName("Usuário sem privilégios gera token com conjunto vazio")
        void generateTokenSemPrivilegios() {
            when(jwtCoreManager.generateToken(eq("usuario"), eq("Nome"), anyLong(), eq(Set.of())))
                .thenReturn("acesso");
            when(jwtCoreManager.generateRefreshToken("usuario", "Nome", 120_000L))
                .thenReturn("refresh");

            service.generateToken(userDTO());

            verify(jwtCoreManager).generateToken(eq("usuario"), eq("Nome"), anyLong(), eq(Set.of()));
        }

        @Test
        @DisplayName("login não gera token quando a senha é inválida")
        void loginInvalidoNaoGeraToken() {
            User user = new User();
            when(userRepository.findByUserCode("usuario")).thenReturn(Optional.of(user));
            when(mapper.toDTO(user)).thenReturn(dto);
            BiFunction<String, String, Boolean> checker = (armazenada, informada) -> false;

            assertThatThrownBy(() -> service.login(new AuthenticationRequest("usuario", "x"), checker))
                .isInstanceOf(InvalidPasswordException.class);

            verify(jwtCoreManager, never()).generateToken(anyString(), anyString(), anyLong(), anyCollection());
        }
    }
}
