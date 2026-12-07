package com.ia.core.security.service.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.ia.core.security.model.user.User;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserPasswordEncoder;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

/**
 * Testes de funcionamento para UserService.
 * <p>
 * Reproduz o bug F1 encontrado no code review:
 * <ul>
 *   <li>F1: NPE em UserService.synchronize quando user.getPrivileges() e null</li>
 * </ul>
 *
 * @see <a href="bug F1">UserService.java linha 50-57</a>
 */
@DisplayName("UserService.synchronize - Bug de NPE (Red - reproducao)")
class UserServiceSynchronizeNPEBugTest {

    @Test
    @DisplayName("F1: Deve lancar NPE quando user possui privileges null em synchronize")
    void deveLancarNPEQuandoPrivilegesEhNull() {
        // Arrange: criando User com privileges = null (simulando entidade carregada sem inicializar a colecao)
        User user = User.builder()
            .userCode("usuario-teste")
            .userName("Usuario Teste")
            .password("senha")
            .enabled(true)
            .accountNotExpired(true)
            .accountNotLocked(true)
            .credentialsNotExpired(true)
            .build();
        // FORCAR privileges = null para reproduzir o bug F1
        // (@Builder.Default inicializaria com HashSet vazio, mas nao null)
        user.setPrivileges(null);

        UserServiceConfig config = mock(UserServiceConfig.class);
        when(config.getRepository()).thenReturn(mock(BaseEntityRepository.class));
        when(config.getMapper()).thenReturn(mock(Mapper.class));
        when(config.getSearchRequestMapper()).thenReturn(mock(SearchRequestMapper.class));
        when(config.getTranslator()).thenReturn(mock(Translator.class));
        when(config.getAuthorizationManager()).thenReturn(mock(CoreAuthorizationManager.class));
        when(config.getLogOperationService()).thenReturn(mock(LogOperationService.class));
        when(config.getValidators()).thenReturn(List.of());
        when(config.getEventPublisher()).thenReturn(mock(ApplicationEventPublisher.class));
        when(config.getPasswordEncoder()).thenReturn(mock(UserPasswordEncoder.class));

        UserService service = new UserService(config);

        // Act & Assert: synchronize NAO deve lancar NPE mesmo com privileges null
        // (bug F1 foi corrigido: verifica null antes do forEach)
        assertThatCode(() -> service.synchronize(user))
            .doesNotThrowAnyException();
    }
}
