package com.ia.core.security.service.authorization;

import com.ia.core.security.service.context.ContextProvider;
import com.ia.core.security.service.context.ContextRegistry;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.util.JsonUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link CoreAuthorizationManager}: flags de operação em
 * {@code InheritableThreadLocal}, verificação de papéis e resolução de valores
 * de contexto.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CoreAuthorizationManager")
class CoreAuthorizationManagerCoverageTest {

    @Mock
    private ContextRegistry contextRegistry;

    static class TestAuthorizationManager extends CoreAuthorizationManager {
        private final HasContext contexts;

        TestAuthorizationManager(ContextRegistry contextRegistry, HasContext contexts) {
            super(contextRegistry);
            this.contexts = contexts;
        }

        @Override
        public HasRoles getCurrentRoles() {
            return () -> List.of("TESTE");
        }

        @Override
        public HasContext getCurrentContexts() {
            return contexts;
        }
    }

    private CoreAuthorizationManager manager;

    @BeforeEach
    void setUp() {
        manager = new TestAuthorizationManager(contextRegistry, contextName -> List.of());
    }

    @Test
    @DisplayName("As flags de operação iniciam desabilitadas")
    void flagsIniciais() {
        assertThat(manager.isCreateEnabled()).isFalse();
        assertThat(manager.isReadEnabled()).isFalse();
        assertThat(manager.isUpdateEnabled()).isFalse();
        assertThat(manager.isDeleteEnabled()).isFalse();
        assertThat(manager.isEnabledAll()).isFalse();
    }

    @Test
    @DisplayName("Cada flag pode ser habilitada e desabilitada")
    void flagsIndividuais() {
        manager.setCreateEnabled(true);
        manager.setReadEnabled(true);
        manager.setUpdateEnabled(true);
        manager.setDeleteEnabled(true);

        assertThat(manager.isCreateEnabled()).isTrue();
        assertThat(manager.isReadEnabled()).isTrue();
        assertThat(manager.isUpdateEnabled()).isTrue();
        assertThat(manager.isDeleteEnabled()).isTrue();
        assertThat(manager.isEnabledAll()).isTrue();

        manager.setCreateEnabled(false);
        assertThat(manager.isCreateEnabled()).isFalse();
    }

    @Test
    @DisplayName("enableAll habilita e desabilita todas as operações")
    void enableAll() {
        manager.enableAll(true);
        assertThat(manager.isEnabledAll()).isTrue();

        manager.enableAll(false);
        assertThat(manager.isEnabledAll()).isFalse();
    }

    @Test
    @DisplayName("canXxx usa a flag habilitada ou o papel do usuário")
    void canOperacoes() {
        HasFunctionality root = mock(HasFunctionality.class);
        when(root.getFunctionalityTypeName()).thenReturn("TESTE");

        assertThat(manager.canCreate(root, new Object())).isTrue();
        assertThat(manager.canRead(root, new Object())).isTrue();
        assertThat(manager.canUpdate(root, new Object())).isTrue();
        assertThat(manager.canDelete(root, new Object())).isTrue();

        manager.enableAll(true);
        assertThat(manager.canCreate(root, new Object())).isTrue();
    }

    @Test
    @DisplayName("check retorna false quando o papel do usuário não corresponde")
    void checkSemPapel() {
        CoreAuthorizationManager semPapel = new TestAuthorizationManager(contextRegistry, name -> List.of()) {
            @Override
            public HasRoles getCurrentRoles() {
                return () -> List.of("OUTRO");
            }
        };
        HasFunctionality root = mock(HasFunctionality.class);
        when(root.getFunctionalityTypeName()).thenReturn("TESTE");

        assertThat(semPapel.check(root, com.ia.core.security.model.functionality.OperationEnum.READ, new Object()))
            .isFalse();
    }

    @Test
    @DisplayName("getCurrentContexts padrão não retorna contextos")
    void getCurrentContextsPadrao() {
        CoreAuthorizationManager padrao = new CoreAuthorizationManager(contextRegistry) {
            @Override
            public HasRoles getCurrentRoles() {
                return () -> List.of();
            }
        };

        assertThat(padrao.getCurrentContexts().contexts("qualquer")).isEmpty();
    }

    @Test
    @DisplayName("createContext resolve os valores do contexto no filtro")
    void createContextComProvider() {
        ContextProvider<Object> provider = mock(ContextProvider.class);
        org.mockito.Mockito.doReturn(provider).when(contextRegistry).getContextProvider("TESTE");
        FilterRequestDTO filter = FilterRequestDTO.builder().key("id").build();
        CoreAuthorizationManager comContexto = new TestAuthorizationManager(contextRegistry,
            name -> List.of(JsonUtil.toJson(filter)));
        org.mockito.Mockito.doReturn(new PageImpl<>(List.of("valor-1", "valor-2")))
            .when(provider).getContextValues(any(SearchRequestDTO.class));

        comContexto.createContext("TESTE", SearchRequestDTO.builder().build());

        ArgumentCaptor<SearchRequestDTO> captor = ArgumentCaptor.forClass(SearchRequestDTO.class);
        verify(provider).getContextValues(captor.capture());
        assertThat(captor.getValue().getContext()).hasSize(1);
        assertThat(captor.getValue().getContext().getFirst().getValue()).isEqualTo("valor-2");
    }

    @Test
    @DisplayName("createContext sem provider apenas ignora o contexto")
    void createContextSemProvider() {
        when(contextRegistry.getContextProvider("TESTE")).thenReturn(null);
        FilterRequestDTO filter = FilterRequestDTO.builder().key("id").build();
        CoreAuthorizationManager comContexto = new TestAuthorizationManager(contextRegistry,
            name -> List.of(JsonUtil.toJson(filter)));
        SearchRequestDTO request = SearchRequestDTO.builder().build();

        comContexto.createContext("TESTE", request);

        verify(contextRegistry).getContextProvider("TESTE");
        assertThat(request.getContext()).isEmpty();
    }

    @Test
    @DisplayName("createContext sem contextos registrados não consulta providers")
    void createContextSemContextos() {
        SearchRequestDTO request = SearchRequestDTO.builder().build();
        manager.createContext("TESTE", request);

        assertThat(request.getContext()).isEmpty();
    }

    @Test
    @DisplayName("hasContext expõe os contextos informados")
    void hasContext() {
        CoreAuthorizationManager.HasContext hasContext = name -> List.of("a", "b");

        Collection<String> contexts = hasContext.contexts("qualquer");

        assertThat(contexts).containsExactly("a", "b");
    }
}
