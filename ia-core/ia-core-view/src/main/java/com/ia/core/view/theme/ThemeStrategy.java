package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import java.util.Map;

/**
 * Strategy para troca de temas visuais da camada View.
 *
 * <p>Permite alternar entre Lumo e Material Design 3 sem acoplar o restante da
 * aplicação aos detalhes de implementação do tema.</p>
 */
public interface ThemeStrategy {

    /**
     * Carrega os estilos do tema na UI atual.
     *
     * @param ui UI onde o tema será aplicado
     */
    void loadStylesheets(UI ui);

    /**
     * Remove os assets carregados por este tema.
     *
     * <p>Implementação padrão vazia: temas que não devem ser removidos (ex.:
     * base Lumo) não precisam implementar. Temas alternativos (MD3) removem
     * seus stylesheets para não acumular ao trocar de tema.</p>
     *
     * @param ui UI de onde o tema será removido
     */
    default void unloadStylesheets(UI ui) {
        // no-op por padrão
    }

    /**
     * Retorna o nome do tema.
     *
     * @return nome do tema
     */
    String getName();

    /**
     * Retorna os tokens do tema em formato de mapa.
     *
     * @return mapa de tokens
     */
    Map<String, String> getTokens();
}

