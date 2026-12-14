package com.ia.core.security.service.lgpd;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Cadeia de responsabilidade para handlers de auditoria.
 * <p>
 * Os handlers se auto-registram na cadeia a partir de seus construtores
 * (que recebem a cadeia atual), de modo que criar um novo handler não exige
 * alterar esta classe nem a configuração que monta a cadeia — basta declarar
 * o handler como bean e, quando a ordem importar, anotá-lo com {@link Order}
 * (handlers sem anotação executam por último, na ordem de registro).
 * <p>
 * Thread-safe: a lista de handlers é um {@link CopyOnWriteArrayList} e cada
 * {@link #execute(AuditContext)} trabalha sobre um snapshot ordenado, de modo
 * que registros concorrentes durante uma execução não afetam a iteração em
 * curso. Uma segunda instância da mesma classe de handler é ignorada no
 * registro (proteção contra criação do mesmo handler por component-scan e por
 * {@code @Bean} de configuração ao mesmo tempo).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class AuditHandlerChain {

    private final List<AuditHandler> handlers = new CopyOnWriteArrayList<>();

    /**
     * Registra um handler ao final da cadeia. Uma segunda instância de uma
     * classe de handler {@link Component} já registrada é ignorada (proteção
     * contra criação do mesmo handler por component-scan e por {@code @Bean}
     * de configuração ao mesmo tempo); handlers não-{@code Component} são
     * sempre registrados.
     *
     * @param handler handler a ser registrado ({@code null} é ignorado)
     */
    public void addHandler(AuditHandler handler) {
        if (handler == null) {
            return;
        }
        if (isDuplicateComponentHandler(handler)) {
            return;
        }
        handlers.add(handler);
    }

    /**
     * Registra um handler no início da cadeia (a ordenação por {@link Order}
     * em {@link #execute(AuditContext)} continua prevalecendo sobre a posição
     * de registro). Mesma proteção contra duplicidade de
     * {@link #addHandler(AuditHandler)}.
     *
     * @param handler handler a ser registrado ({@code null} é ignorado)
     */
    public void addHandlerFirst(AuditHandler handler) {
        if (handler == null) {
            return;
        }
        if (isDuplicateComponentHandler(handler)) {
            return;
        }
        handlers.add(0, handler);
    }

    private boolean isDuplicateComponentHandler(AuditHandler handler) {
        if (!handler.getClass().isAnnotationPresent(Component.class)) {
            return false;
        }
        for (AuditHandler existing : handlers) {
            if (existing.getClass() == handler.getClass()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Remove um handler da cadeia.
     */
    public boolean removeHandler(AuditHandler handler) {
        return handlers.remove(handler);
    }

    /**
     * Executa a cadeia de handlers em sequência, ordenados por {@link Order}
     * (sem anotação: {@link Ordered#LOWEST_PRECEDENCE}; empates mantêm a ordem
     * de registro), até que um retorne false ou todos sejam processados.
     *
     * @param context contexto de auditoria
     * @return true se todos os handlers processaram com sucesso
     */
    public boolean execute(AuditContext context) {
        List<AuditHandler> ordered = handlers.stream()
            .sorted(Comparator.comparingInt(AuditHandlerChain::orderOf))
            .toList();
        for (AuditHandler handler : ordered) {
            boolean continueChain = handler.handle(context);
            if (!continueChain) {
                return false;
            }
        }
        return true;
    }

    /**
     * Retorna os handlers registrados, na ordem de registro.
     */
    public List<AuditHandler> getHandlers() {
        return List.copyOf(handlers);
    }

    private static int orderOf(AuditHandler handler) {
        Order order = AnnotationUtils.findAnnotation(handler.getClass(), Order.class);
        return order != null ? order.value() : Ordered.LOWEST_PRECEDENCE;
    }
}
