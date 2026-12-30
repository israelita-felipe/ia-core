package com.ia.core.view.feign;

import com.vaadin.flow.component.UI;

/**
 * Mantém a {@link UI} corrente para ser acessada em threads assíncronas
 * (ex.: chamadas Feign executadas via {@code CompletableFuture.supplyAsync}),
 * onde o {@code UI.getCurrent()} do Vaadin não está disponível.
 * <p>
 * Deve ser populado antes da chamada Feign assíncrona e limpo após.
 */
public final class UIContextHolder {

    private static final ThreadLocal<UI> CURRENT_UI = new ThreadLocal<>();

    private UIContextHolder() {
    }

    /**
     * Define a UI corrente.
     *
     * @param ui UI a ser armazenada
     */
    public static void setCurrentUI(UI ui) {
        CURRENT_UI.set(ui);
    }

    /**
     * Retorna a UI armazenada, ou {@code null} se nenhuma estiver definida.
     *
     * @return UI armazenada ou null
     */
    public static UI getCurrentUI() {
        return CURRENT_UI.get();
    }

    /**
     * Remove a UI armazenada.
     */
    public static void clear() {
        CURRENT_UI.remove();
    }
}
