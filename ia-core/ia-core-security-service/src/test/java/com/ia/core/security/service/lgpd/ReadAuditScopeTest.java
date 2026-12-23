package com.ia.core.security.service.lgpd;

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
 * Testes de {@link ReadAuditScope} (T-014): profundidade de chamadas
 * aninhadas, deduplicação por requisição e limpeza do estado.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("ReadAuditScope")
class ReadAuditScopeTest {

    @AfterEach
    void tearDown() {
        ReadAuditScope.clear();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("Primeira entrada é a mais externa; aninhada não é")
    void chamadaAninhada() {
        assertThat(ReadAuditScope.enter()).isTrue();
        assertThat(ReadAuditScope.currentDepth()).isEqualTo(1);

        assertThat(ReadAuditScope.enter()).isFalse();
        assertThat(ReadAuditScope.currentDepth()).isEqualTo(2);

        ReadAuditScope.close();
        assertThat(ReadAuditScope.currentDepth()).isEqualTo(1);
        ReadAuditScope.close();
        assertThat(ReadAuditScope.currentDepth()).isZero();
    }

    @Test
    @DisplayName("Chamadas em sequência voltam a ser mais externas")
    void chamadasSequenciais() {
        assertThat(ReadAuditScope.enter()).isTrue();
        ReadAuditScope.close();

        assertThat(ReadAuditScope.enter()).isTrue();
        ReadAuditScope.close();
    }

    @Test
    @DisplayName("close sem enter não falha")
    void closeSemEnter() {
        assertThatCode(ReadAuditScope::close).doesNotThrowAnyException();
        assertThat(ReadAuditScope.currentDepth()).isZero();
    }

    @Test
    @DisplayName("Mesma leitura é deduplicada no mesmo escopo")
    void deduplicacao() {
        ReadAuditScope.enter();

        assertThat(ReadAuditScope.markIfAbsent("READ|findAll|Tipo|ids=[1] total=1")).isTrue();
        assertThat(ReadAuditScope.markIfAbsent("READ|findAll|Tipo|ids=[1] total=1")).isFalse();
        assertThat(ReadAuditScope.markIfAbsent("READ|findAll|Tipo|ids=[2] total=1")).isTrue();

        ReadAuditScope.close();
    }

    @Test
    @DisplayName("Chave vazia não é deduplicada")
    void chaveVazia() {
        assertThat(ReadAuditScope.markIfAbsent(null)).isTrue();
        assertThat(ReadAuditScope.markIfAbsent(" ")).isTrue();
    }

    @Test
    @DisplayName("Durante uma requisição, a deduplicação sobrevive ao fim da leitura")
    void deduplicacaoPorRequisicao() {
        RequestContextHolder.setRequestAttributes(new InMemoryRequestAttributes());

        try {
            ReadAuditScope.enter();
            assertThat(ReadAuditScope.markIfAbsent("READ|find|Tipo|id=1")).isTrue();
            ReadAuditScope.close();

            // Nova leitura na mesma requisição: a chave já foi auditada
            ReadAuditScope.enter();
            assertThat(ReadAuditScope.markIfAbsent("READ|find|Tipo|id=1")).isFalse();
            ReadAuditScope.close();
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    @DisplayName("Fora de requisição, o conjunto é limpo ao fim da leitura mais externa")
    void semRequisicaoLimpaAoFechar() {
        ReadAuditScope.enter();
        assertThat(ReadAuditScope.markIfAbsent("READ|find|Tipo|id=1")).isTrue();
        ReadAuditScope.close();

        ReadAuditScope.enter();
        assertThat(ReadAuditScope.markIfAbsent("READ|find|Tipo|id=1")).isTrue();
        ReadAuditScope.close();
    }

    /**
     * Implementação mínima de atributos de requisição em memória.
     */
    private static final class InMemoryRequestAttributes extends AbstractRequestAttributes {

        private final Map<String, Object> requestScope = new HashMap<>();

        @Override
        public Object getAttribute(String name, int scope) {
            return requestScope.get(name);
        }

        @Override
        public void setAttribute(String name, Object value, int scope) {
            requestScope.put(name, value);
        }

        @Override
        public void removeAttribute(String name, int scope) {
            requestScope.remove(name);
        }

        @Override
        public String[] getAttributeNames(int scope) {
            return requestScope.keySet().toArray(String[]::new);
        }

        @Override
        public void registerDestructionCallback(String name, Runnable callback, int scope) {
            // sem ciclo de vida nos testes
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
            // sem sessão nos testes
        }
    }
}
