package com.ia.core.security.service.lgpd.masking;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.context.request.AbstractRequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Testes de {@link LgpdMaskingContext}: ativação, profundidade, manutenção
 * durante a requisição e limpeza.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("LgpdMaskingContext")
class LgpdMaskingContextTest {

    @AfterEach
    void tearDown() {
        LgpdMaskingContext.clear();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("Ativa e desativa o mascaramento no thread atual")
    void ativaEDesativa() {
        assertThat(LgpdMaskingContext.isActive()).isFalse();

        LgpdMaskingContext.activate();
        assertThat(LgpdMaskingContext.isActive()).isTrue();

        LgpdMaskingContext.deactivate();
        assertThat(LgpdMaskingContext.isActive()).isFalse();
    }

    @Test
    @DisplayName("Chamadas aninhadas mantêm o mascaramento até a última desativação")
    void aninhamento() {
        LgpdMaskingContext.activate();
        LgpdMaskingContext.activate();

        LgpdMaskingContext.deactivate();
        assertThat(LgpdMaskingContext.isActive()).isTrue();

        LgpdMaskingContext.deactivate();
        assertThat(LgpdMaskingContext.isActive()).isFalse();
    }

    @Test
    @DisplayName("Desativação sem ativação não falha")
    void desativacaoSemAtivacao() {
        assertThatCode(LgpdMaskingContext::deactivate).doesNotThrowAnyException();
        assertThat(LgpdMaskingContext.isActive()).isFalse();
    }

    @Test
    @DisplayName("Durante uma requisição o atributo permanece até o clear")
    void permaneceNaRequisicao() {
        RequestContextHolder.setRequestAttributes(new InMemoryRequestAttributes());

        LgpdMaskingContext.activate();
        LgpdMaskingContext.deactivate();

        // A serialização da resposta acontece depois do findAll: o atributo mantém
        // o mascaramento ativo até o fim da requisição.
        assertThat(LgpdMaskingContext.isActive()).isTrue();

        LgpdMaskingContext.clear();
        assertThat(LgpdMaskingContext.isActive()).isFalse();
    }

    @Test
    @DisplayName("Fora de uma listagem a requisição não ativa o mascaramento")
    void requisicaoSemAtivacao() {
        RequestContextHolder.setRequestAttributes(new InMemoryRequestAttributes());

        assertThat(LgpdMaskingContext.isActive()).isFalse();
    }

    /**
     * Implementação mínima de atributos de requisição em memória, sem depender
     * da API de servlet.
     */
    private static final class InMemoryRequestAttributes extends AbstractRequestAttributes {

        private final Map<String, Object> requestScope = new HashMap<>();
        private final Map<String, Object> sessionScope = new HashMap<>();

        @Override
        public Object getAttribute(String name, int scope) {
            return scopeMap(scope).get(name);
        }

        @Override
        public void setAttribute(String name, Object value, int scope) {
            scopeMap(scope).put(name, value);
        }

        @Override
        public void removeAttribute(String name, int scope) {
            scopeMap(scope).remove(name);
        }

        @Override
        public String[] getAttributeNames(int scope) {
            return scopeMap(scope).keySet().toArray(String[]::new);
        }

        @Override
        public void registerDestructionCallback(String name, Runnable callback, int scope) {
            // sem ciclo de vida de sessão nos testes
        }

        @Override
        public Object resolveReference(String key) {
            return null;
        }

        @Override
        public String getSessionId() {
            return "test-session";
        }

        @Override
        public Object getSessionMutex() {
            return this;
        }

        @Override
        protected void updateAccessedSessionAttributes() {
            // sessão em memória não expira nos testes
        }

        private Map<String, Object> scopeMap(int scope) {
            return scope == SCOPE_REQUEST ? requestScope : sessionScope;
        }
    }
}
