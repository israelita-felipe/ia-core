package com.ia.core.view.components.list;

import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingIntrospector;
import com.vaadin.flow.component.grid.Grid;

/**
 * Aplica mascaramento LGPD às colunas de propriedade de um {@link Grid}.
 * <p>
 * Para cada coluna com chave (colunas criadas por
 * {@link Grid#addColumn(String)}), resolve o caminho da propriedade no tipo do
 * bean via {@link LgpdMaskingIntrospector}; quando o campo (ou caminho
 * aninhado) está anotado com {@code mask != NONE}, troca o renderer por
 * {@link LgpdMaskingRenderer}. Colunas sem chave (renderer customizado) são
 * ignoradas, pois não é possível inferir o campo com segurança.
 * <p>
 * O mascaramento acontece no servidor: o valor completo não trafega para o
 * DOM.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdMaskingRenderer
 */
public final class LgpdGridMaskingConfigurer {

    private LgpdGridMaskingConfigurer() {
        throw new IllegalStateException("Classe utilitária - não deve ser instanciada");
    }

    /**
     * Configura o mascaramento das colunas do grid.
     *
     * @param grid     grid exibido na listagem
     * @param beanType tipo do bean das linhas
     */
    public static void configure(Grid<?> grid, Class<?> beanType) {
        if (grid == null || beanType == null) {
            return;
        }
        grid.getColumns().forEach(column -> configureColumn(column, beanType));
    }

    private static <T> void configureColumn(Grid.Column<T> column, Class<?> beanType) {
        String propertyPath = column.getKey();
        if (propertyPath == null || propertyPath.isBlank()) {
            return;
        }
        LgpdMaskingIntrospector.maskTypeFor(beanType, propertyPath)
            .ifPresent(maskType -> column.setRenderer(new LgpdMaskingRenderer<>(propertyPath, maskType)));
    }
}
