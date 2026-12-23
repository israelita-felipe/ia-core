package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;

/**
 * Utilitário para carregar, atualizar e remover assets de tema (stylesheets e
 * blocos de estilo) de forma idempotente.
 *
 * <p>Diferente de {@link com.vaadin.flow.component.page.Page#addStyleSheet(String)},
 * que sempre adiciona um novo elemento, os assets aqui são identificados por
 * {@code id}: aplicar o mesmo tema duas vezes atualiza o elemento existente em
 * vez de duplicá-lo.</p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class ThemeAssetLoader {

    /** Script JS que cria/atualiza um {@code <link rel="stylesheet">} por id. */
    static final String JS_UPSERT_STYLESHEET =
        "var link = document.getElementById($0);"
            + " if (!link) { link = document.createElement('link'); link.id = $0;"
            + " link.rel = 'stylesheet'; document.head.appendChild(link); }"
            + " link.href = $1;";

    /** Script JS que cria/atualiza um {@code <style>} por id. */
    static final String JS_UPSERT_STYLE =
        "var style = document.getElementById($0);"
            + " if (!style) { style = document.createElement('style'); style.id = $0;"
            + " document.head.appendChild(style); }"
            + " style.textContent = $1;";

    /** Script JS que remove um elemento por id. */
    static final String JS_REMOVE =
        "var element = document.getElementById($0); if (element) { element.remove(); }";

    /** Script JS que define um atributo no elemento raiz. */
    static final String JS_SET_ATTRIBUTE =
        "document.documentElement.setAttribute($0, $1);";

    /** Script JS que remove um atributo do elemento raiz. */
    static final String JS_REMOVE_ATTRIBUTE =
        "document.documentElement.removeAttribute($0);";

    private ThemeAssetLoader() {
        // Utility class
    }

    /**
     * Cria ou atualiza um stylesheet identificado por {@code id}.
     *
     * @param ui   UI alvo ({@code null} é ignorado)
     * @param id   identificador único do asset
     * @param href URL do stylesheet
     */
    public static void upsertStylesheet(UI ui, String id, String href) {
        if (!isReady(ui) || isBlank(id) || isBlank(href)) {
            return;
        }
        ui.getPage().executeJs(JS_UPSERT_STYLESHEET, id, href);
    }

    /**
     * Cria ou atualiza um bloco de estilo identificado por {@code id}.
     *
     * @param ui  UI alvo ({@code null} é ignorado)
     * @param id  identificador único do asset
     * @param css conteúdo CSS
     */
    public static void upsertStyle(UI ui, String id, String css) {
        if (!isReady(ui) || isBlank(id) || css == null) {
            return;
        }
        ui.getPage().executeJs(JS_UPSERT_STYLE, id, css);
    }

    /**
     * Remove um asset pelo id, quando existir.
     *
     * @param ui UI alvo ({@code null} é ignorado)
     * @param id identificador do asset
     */
    public static void remove(UI ui, String id) {
        if (!isReady(ui) || isBlank(id)) {
            return;
        }
        ui.getPage().executeJs(JS_REMOVE, id);
    }

    /**
     * Define um atributo no elemento raiz do documento.
     *
     * @param ui    UI alvo ({@code null} é ignorado)
     * @param name  nome do atributo
     * @param value valor; quando vazio, o atributo é removido
     */
    public static void setDocumentAttribute(UI ui, String name, String value) {
        if (!isReady(ui) || isBlank(name)) {
            return;
        }
        if (isBlank(value)) {
            ui.getPage().executeJs(JS_REMOVE_ATTRIBUTE, name);
        } else {
            ui.getPage().executeJs(JS_SET_ATTRIBUTE, name, value);
        }
    }

    private static boolean isReady(UI ui) {
        return ui != null && ui.getPage() != null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
