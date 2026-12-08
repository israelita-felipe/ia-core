package com.ia.core.security.service.authorization;

import static org.assertj.core.api.Assertions.assertThat;
import com.ia.core.security.service.context.ContextProvider;
import com.ia.core.security.service.context.ContextRegistry;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de concorrencia/estado para CoreAuthorizationManager.
 * <p>
 * Reproduz o bug C1 encontrado no code review:
 * <ul>
 *   <li>C1: InheritableThreadLocal estatico compartilhado entre todas as instancias</li>
 * </ul>
 *
 * @see <a href="bug C1">CoreAuthorizationManager.java linhas 31-45</a>
 */
@DisplayName("CoreAuthorizationManager - Bugs de estado compartilhado (Red - reproducao)")
class CoreAuthorizationManagerStateBugTest {

    @Test
    @DisplayName("C1: Deve detectar que ThreadLocal NAO e mais compartilhado entre instancias")
    void deveDetectarThreadLocalNaoCompartilhado() {
        // Criando duas instancias concretas para testar o isolamento de estado
        CoreAuthorizationManager instance1 = new TestAuthorizationManager(new TestContextRegistry());
        CoreAuthorizationManager instance2 = new TestAuthorizationManager(new TestContextRegistry());

        // Instancia 1 habilita create
        instance1.setCreateEnabled(true);

        // CORRIGIDO: Como os campos sao de instancia (nao mais static),
        // a instancia 2 NAO enxerga o estado alterado pela instancia 1.
        assertThat(instance2.isCreateEnabled()).isFalse();
    }

    @Test
    @DisplayName("C1: Deve detectar que estado de uma instancia nao afeta outra")
    void deveDetectarEstadoIsoladoEntreInstancias() {
        CoreAuthorizationManager instance1 = new TestAuthorizationManager(new TestContextRegistry());
        CoreAuthorizationManager instance2 = new TestAuthorizationManager(new TestContextRegistry());

        instance1.setReadEnabled(true);
        assertThat(instance2.isReadEnabled()).isFalse();

        instance2.setReadEnabled(false);
        assertThat(instance1.isReadEnabled()).isTrue();
    }

    /**
     * Implementacao concreta para teste, pois CoreAuthorizationManager e abstrato
     * e implementa CoreSecurityAuthorizationManager (que tem getCurrentRoles abstrato).
     */
    private static class TestAuthorizationManager extends CoreAuthorizationManager {
        TestAuthorizationManager(ContextRegistry contextRegistry) {
            super(contextRegistry);
        }

        @Override
        public CoreSecurityAuthorizationManager.HasRoles getCurrentRoles() {
            return () -> Collections.emptyList();
        }
    }

    private static class TestContextRegistry extends ContextRegistry {
        TestContextRegistry() {
            super(Collections.emptyList());
        }

        @Override
        public ContextProvider<?> getContextProvider(String contextName) {
            return null;
        }
    }
}
