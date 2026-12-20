package com.ia.core.security.service.lgpd;

import org.junit.jupiter.api.Test;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários para {@link AuditHandlerChain}: ordem de execução e
 * interrupção quando um handler retorna {@code false}, auto-registro via
 * construtor, ordenação por {@link Order} e tolerância a registro concorrente.
 */
class AuditHandlerChainTest {

    private static AuditHandler handler(java.util.function.Consumer<AuditContext<?>> action,
                                        boolean result) {
        return new AuditHandler() {
            @Override
            public <D extends Serializable> boolean handle(AuditContext<D> context) {
                action.accept(context);
                return result;
            }
        };
    }

    @Test
    void execute_handlersNaOrdem_deveExecutarTodos() {
        List<String> ordem = new ArrayList<>();
        AuditHandlerChain chain = new AuditHandlerChain();
        chain.addHandler(handler(ctx -> {
            ordem.add("log");
            ctx.setLogOperationId(42L);
        }, true));
        chain.addHandler(handler(ctx -> ordem.add("lgpd:" + ctx.getLogOperationId()), true));

        boolean result = chain.execute(new AuditContext<>());

        assertThat(result).isTrue();
        assertThat(ordem).containsExactly("log", "lgpd:42");
    }

    @Test
    void execute_handlerRetornaFalse_deveInterromperCadeia() {
        List<String> ordem = new ArrayList<>();
        AuditHandlerChain chain = new AuditHandlerChain();
        chain.addHandler(handler(ctx -> { }, false));
        chain.addHandler(handler(ctx -> ordem.add("nao-deve-executar"), true));

        boolean result = chain.execute(new AuditContext<>());

        assertThat(result).isFalse();
        assertThat(ordem).isEmpty();
    }

    @Order(2)
    static class SegundoHandler implements AuditHandler {
        private final List<String> ordem;
        private final AuditHandlerChain chain;

        SegundoHandler(AuditHandlerChain chain, List<String> ordem) {
            this.chain = chain;
            this.ordem = ordem;
            if (chain != null) {
                chain.addHandler(this);
            }
        }

        @Override
        public <D extends Serializable> boolean handle(AuditContext<D> context) {
            ordem.add("segundo");
            return true;
        }
    }

    @Order(1)
    static class PrimeiroHandler implements AuditHandler {
        private final List<String> ordem;

        PrimeiroHandler(AuditHandlerChain chain, List<String> ordem) {
            this.ordem = ordem;
            if (chain != null) {
                chain.addHandler(this);
            }
        }

        @Override
        public <D extends Serializable> boolean handle(AuditContext<D> context) {
            ordem.add("primeiro");
            return true;
        }
    }

    @Test
    void construtor_handlerSeAutoRegistraNaChain() {
        AuditHandlerChain chain = new AuditHandlerChain();
        List<String> ordem = new ArrayList<>();

        PrimeiroHandler handler = new PrimeiroHandler(chain, ordem);

        assertThat(chain.getHandlers()).containsExactly(handler);
    }

    @Test
    void execute_deveRespeitarOrderETaoSomenteOrdemDeRegistro() {
        AuditHandlerChain chain = new AuditHandlerChain();
        List<String> ordem = new ArrayList<>();
        // Registro em ordem inversa à de execução (@Order decide, não o registro)
        new SegundoHandler(chain, ordem);
        new PrimeiroHandler(chain, ordem);

        boolean result = chain.execute(new AuditContext<>());

        assertThat(result).isTrue();
        assertThat(ordem).containsExactly("primeiro", "segundo");
    }

    @Component
    static class HandlerComponent implements AuditHandler {
        HandlerComponent(AuditHandlerChain chain) {
            if (chain != null) {
                chain.addHandler(this);
            }
        }

        @Override
        public <D extends Serializable> boolean handle(AuditContext<D> context) {
            return true;
        }
    }

    @Test
    void addHandler_segundaInstanciaComponentMesmaClasse_deveSerIgnorada() {
        AuditHandlerChain chain = new AuditHandlerChain();

        new HandlerComponent(chain);
        new HandlerComponent(chain);

        assertThat(chain.getHandlers()).hasSize(1);
    }

    @Test
    void execute_registroConcorrenteDuranteExecucao_naoDeveFalharNemAfetarSnapshot() {
        AuditHandlerChain chain = new AuditHandlerChain();
        List<String> ordem = new ArrayList<>();
        chain.addHandler(new AuditHandler() {
            @Override
            public <D extends Serializable> boolean handle(AuditContext<D> context) {
                ordem.add("registrador");
                // Registro durante a execução não pode lançar ConcurrentModificationException
                chain.addHandler(handler(new_ctx -> ordem.add("tardio"), true));
                return true;
            }
        });

        boolean result = chain.execute(new AuditContext<>());

        assertThat(result).isTrue();
        // snapshot da execução não inclui o handler registrado tardiamente
        assertThat(ordem).containsExactly("registrador");
        // mas ele está registrado para a próxima execução
        assertThat(chain.getHandlers()).hasSize(2);
    }
}
