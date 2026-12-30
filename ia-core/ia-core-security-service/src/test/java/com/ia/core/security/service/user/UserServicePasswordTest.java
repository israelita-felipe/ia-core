package com.ia.core.security.service.user;

import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.model.user.User;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.DefaultContextBuilder;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserPasswordChangeDTO;
import com.ia.core.security.service.model.user.UserPasswordEncoder;
import com.ia.core.security.service.model.user.UserPasswordResetDTO;
import com.ia.core.security.service.utils.CryptUtils;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.security.service.user.port.UserRepositoryPort;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes dos fluxos de {@link UserService#changePassword} e
 * {@link UserService#resetPassword}: sucesso e falhas de autorização,
 * existência do usuário e senha atual.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService (senhas)")
class UserServicePasswordTest {

    @Mock
    private UserServiceConfig config;

    @Mock
    private UserRepositoryPort repository;

    @Mock
    private BaseEntityMapper<User, UserDTO> mapper;

    @Mock
    private UserPasswordEncoder passwordEncoder;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    @Mock
    private Translator translator;

    @Mock
    private CoreAuthorizationManager authorizationManager;

    @Mock
    private LogOperationService logOperationService;

    private UserService service;
    private User user;
    private UserDTO dto;
    private final ContextBuilder contextBuilder = new DefaultContextBuilder<>();

    @BeforeEach
    void setUp() {
        lenient().when(config.getRepository()).thenReturn(repository);
        lenient().when(config.getMapper()).thenReturn(mapper);
        lenient().when(config.getPasswordEncoder()).thenReturn(passwordEncoder);
        lenient().when(config.getSearchRequestMapper()).thenReturn(searchRequestMapper);
        lenient().when(config.getTranslator()).thenReturn(translator);
        lenient().when(config.getAuthorizationManager()).thenReturn(authorizationManager);
        lenient().when(config.getLogOperationService()).thenReturn(logOperationService);
        lenient().when(config.getContextBuilder()).thenReturn(contextBuilder);
        lenient().when(config.getValidators()).thenReturn(List.of());
        service = new UserService(config);

        user = new User();
        user.setId(1L);
        dto = UserDTO.builder().id(1L).userCode("joao").userName("João").email("joao@exemplo.com").password("hash-1234").build();
    }

    private void stubFindAll() {
        when(searchRequestMapper.toModel(any())).thenReturn(
            SearchRequest.builder().page(0).size(10).build());
        when(authorizationManager.canRead(any(), any())).thenReturn(true);
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(user)));
        when(mapper.toDTO(user)).thenReturn(dto);
    }

    private void stubSave() {
        when(mapper.toModel(dto)).thenReturn(user);
        when(authorizationManager.canUpdate(any(), any())).thenReturn(true);
        when(repository.save(user)).thenReturn(user);
    }

    private static UserPasswordChangeDTO change() {
        UserPasswordChangeDTO change = new UserPasswordChangeDTO();
        change.setUserCode("joao");
        change.setOldPassword("senha-antiga");
        change.setNewPassword("senha-nova");
        return change;
    }

    @Test
    @DisplayName("changePassword atualiza a senha quando a senha atual confere")
    void changePasswordComSucesso() {
        stubFindAll();
        stubSave();
        try (MockedStatic<CryptUtils> crypt = mockStatic(CryptUtils.class)) {
            crypt.when(() -> CryptUtils.decrypt("senha-antiga", "joao")).thenReturn("antiga");
            crypt.when(() -> CryptUtils.decrypt("senha-nova", "joao")).thenReturn("nova");
            when(passwordEncoder.matches("antiga", "hash-1234")).thenReturn(true);
            when(passwordEncoder.encode("nova")).thenReturn("novo-hash");

            service.changePassword(change());

            org.assertj.core.api.Assertions.assertThat(dto.getPassword()).isEqualTo("novo-hash");
            verify(repository).save(user);
        }
    }

    @Test
    @DisplayName("changePassword rejeita senha atual incorreta")
    void changePasswordSenhaIncorreta() {
        stubFindAll();
        try (MockedStatic<CryptUtils> crypt = mockStatic(CryptUtils.class)) {
            crypt.when(() -> CryptUtils.decrypt(anyString(), anyString())).thenReturn("antiga");
            when(passwordEncoder.matches("antiga", "hash-1234")).thenReturn(false);

            assertThatThrownBy(() -> service.changePassword(change()))
                .isInstanceOf(com.ia.core.security.service.exception.InvalidPasswordException.class);
            verify(repository, never()).save(any());
        }
    }

    @Test
    @DisplayName("changePassword falha quando o usuário não existe")
    void changePasswordUsuarioInexistente() {
        when(searchRequestMapper.toModel(any())).thenReturn(
            SearchRequest.builder().page(0).size(10).build());
        when(authorizationManager.canRead(any(), any())).thenReturn(true);
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of()));

        assertThatThrownBy(() -> service.changePassword(change()))
            .isInstanceOf(com.ia.core.security.service.exception.UserNotFountException.class);
    }

    @Test
    @DisplayName("resetPassword gera e persiste uma nova senha")
    void resetPasswordComSucesso() {
        stubFindAll();
        stubSave();
        UserPasswordResetDTO reset = new UserPasswordResetDTO();
        reset.setUserCode("joao");
        try (MockedStatic<CryptUtils> crypt = mockStatic(CryptUtils.class)) {
            crypt.when(CryptUtils::generateDefaultSecureRandomPassword).thenReturn("Gerada@123");
            when(passwordEncoder.encode("Gerada@123")).thenReturn("hash-gerado");

            service.resetPassword(reset);

            org.assertj.core.api.Assertions.assertThat(dto.getPassword()).isEqualTo("hash-gerado");
            verify(repository).save(user);
        }
    }

    @Test
    @DisplayName("UserServiceConfig expõe o codificador de senha")
    void userServiceConfig() {
        UserServiceConfig realConfig = new UserServiceConfig(repository, mapper, searchRequestMapper, translator,
            authorizationManager, logOperationService, null, null, List.of(), null, passwordEncoder);

        org.assertj.core.api.Assertions.assertThat(realConfig.getPasswordEncoder()).isSameAs(passwordEncoder);
    }

    @Test
    @DisplayName("resetPassword falha quando o usuário não existe")
    void resetPasswordUsuarioInexistente() {
        when(searchRequestMapper.toModel(any())).thenReturn(
            SearchRequest.builder().page(0).size(10).build());
        when(authorizationManager.canRead(any(), any())).thenReturn(true);
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of()));
        UserPasswordResetDTO reset = new UserPasswordResetDTO();
        reset.setUserCode("joao");
        try (MockedStatic<CryptUtils> crypt = mockStatic(CryptUtils.class)) {
            crypt.when(CryptUtils::generateDefaultSecureRandomPassword).thenReturn("Gerada@123");

            assertThatThrownBy(() -> service.resetPassword(reset))
                .isInstanceOf(com.ia.core.security.service.exception.UserNotFountException.class);
        }
    }
}
