package com.ia.core.view.components.configuracao.page;

import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.form.FormView;
import com.vaadin.flow.component.Component;

import java.io.Serializable;
import java.util.TreeMap;

/**
 * View genérica para formulários baseados em mapas simples.
 * <p>
 * Fornece funcionalidade básica para exibição e edição de mapas,
 * delegando a criação dos campos para as subclasses.
 * <p>
 * <strong>Binding:</strong> Os campos devem ser atualizados manualmente
 * pois Map não tem propriedades fixas para reflexão.
 *
 * @param <K> Tipo da chave do mapa
 * @param <V> Tipo do valor do mapa
 * @author Israel Araújo
 * @since 1.0.0
 */
public abstract class MapFormView<K, V> extends FormView<TreeMap<K, V>>
    implements Serializable {

    private static final long serialVersionUID = -1234567890123456776L;

    /**
     * Cria uma nova MapFormView.
     *
     * @param viewModel   view model para mapas
     * @param viewFactory fábrica genérica de diálogos
     */
    public MapFormView(MapFormViewModel<K, V> viewModel,
                       ViewFactory viewFactory) {
        super(viewModel, viewFactory);
        setSizeFull();
    }

    /**
     * Cria o layout com os campos do mapa.
     * Implementação padrão itera sobre as chaves do mapa.
     * <p>
     * Cada entrada ocupa a largura total do formulário: os campos de mapa são
     * compostos (ex.: um {@link com.vaadin.flow.component.formlayout.FormLayout}
     * por categoria) e o layout responsivo 1/2/4/6/6 é aplicado dentro deles,
     * não espremendo o composto em uma coluna.
     */
    @Override
    public void createLayout() {
        getViewModel().getModel().forEach((key, value) -> {
            Component field = createFieldForKey(key, value);
            if (field != null) {
                add(field, maxColumnSize());
            }
        });
    }

    /**
     * Cria um campo para uma chave/valor específica do mapa.
     *
     * @param key   chave do mapa
     * @param value valor associado
     * @return componente Vaadin para o campo
     */
    protected abstract Component createFieldForKey(K key, V value);

}
