package com.ia.core.security.service.lgpd;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.Serializable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes complementares de {@link AuditHandlerChain}: registro na cabeça,
 * remoção, ignorância de nulos e imutabilidade da visão dos handlers.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("AuditHandlerChain")
class AuditHandlerChainCoverageTest {

    private static AuditHandler handler() {
        return new AuditHandler() {
            @Override
            public <D extends Serializable> boolean handle(AuditContext<D> context) {
                return true;
            }
        };
    }

    @Test
    @DisplayName("addHandler ignora nulo")
    void addHandlerNulo() {
        AuditHandlerChain chain = new AuditHandlerChain();

        chain.addHandler(null);

        assertThat(chain.getHandlers()).isEmpty();
    }

    @Test
    @DisplayName("addHandlerFirst ignora nulo")
    void addHandlerFirstNulo() {
        AuditHandlerChain chain = new AuditHandlerChain();

        chain.addHandlerFirst(null);

        assertThat(chain.getHandlers()).isEmpty();
    }

    @Test
    @DisplayName("addHandlerFirst insere no início da lista")
    void addHandlerFirst() {
        AuditHandlerChain chain = new AuditHandlerChain();
        AuditHandler primeiro = handler();
        AuditHandler segundo = handler();
        chain.addHandler(primeiro);
        chain.addHandlerFirst(segundo);

        assertThat(chain.getHandlers()).containsExactly(segundo, primeiro);
    }

    @Test
    @DisplayName("removeHandler remove apenas handlers registrados")
    void removeHandler() {
        AuditHandlerChain chain = new AuditHandlerChain();
        AuditHandler registrado = handler();
        chain.addHandler(registrado);

        assertThat(chain.removeHandler(registrado)).isTrue();
        assertThat(chain.removeHandler(handler())).isFalse();
        assertThat(chain.getHandlers()).isEmpty();
    }

    @Test
    @DisplayName("A visão dos handlers é imutável")
    void handlersImutaveis() {
        AuditHandlerChain chain = new AuditHandlerChain();

        assertThatThrownBy(() -> chain.getHandlers().add(handler()))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("Cadeia vazia executa com sucesso")
    void cadeiaVazia() {
        assertThat(new AuditHandlerChain().execute(new AuditContext<>())).isTrue();
    }
}
