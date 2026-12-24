package com.ia.core.view.components.editor;

import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.view.components.IView;
import com.ia.core.view.components.dialog.DialogHeaderBar;
import com.ia.core.view.components.dialog.exception.ExceptionViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.editor.viewModel.IEditorViewModel;
import com.ia.core.view.components.editor.viewModel.IEditorViewModel.EditorAction;
import com.ia.core.view.properties.HasCancelAction;
import com.ia.core.view.utils.Size;
import com.ia.core.view.utils.ViewSizeTokens;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.icon.VaadinIcon;
import lombok.Getter;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Implementação padrão de um editor
 *
 * @param <T> Tipo de dado do editor
 * @param <V> Tipo do conteúdo do editor
 * @author Israel Araújo
 */
public abstract class EditorView<T extends Serializable, V extends IView<T>>
    extends Dialog
    implements IEditorView<T, V>, HasCancelAction<T> {
    /**
     * Serial UID
     */
    private static final long serialVersionUID = -5171343260346422988L;
    /**
     * View Model do editor
     */
    private IEditorViewModel<T> viewModel;
    /**
     * Mapa de botões do editor
     */
    private Map<EditorAction<T>, Button> editorButtons = new HashMap<>();

    private final ViewFactory viewFactory;
    /**
     * Contrutor padrão
     *
     * @param viewModel {@link IEditorViewModel}
     * @param viewFactory fábrica de vistas
     */
    public EditorView(IEditorViewModel<T> viewModel,
                      ViewFactory viewFactory) {
        setId(createId());
        this.viewModel = viewModel;
        this.viewFactory = viewFactory;
        createLayout();
        refreshButtons();
    }

    public IEditorViewModel<T> getViewModel() {
        return viewModel;
    }

    public ViewFactory getViewFactory() {
        return viewFactory;
    }

    @Override
    public void addAction(EditorAction<T> action) {
        Button button = createActionButton(action);
        editorButtons.put(action, button);
        getFooter().add(button);
    }

    @Override
    public void addActions(Collection<EditorAction<T>> actions) {
        actions.forEach(this::addAction);
    }

    @Override
    public void cancelAction(T item) {
        close();
    }

    /**
     * Cria o botão de ação de uma {@link EditorAction}
     *
     * @param action ação a ser executada
     * @return {@link Button}
     */
    public Button createActionButton(EditorAction<T> action) {
        return new Button(action.getLabel(), action.getIcon().create(),
            click -> {
                viewModel.executeEditorAction(action);
            });
    }

    /**
     * @return {@link EditorAction}
     */
    public EditorAction<T> createCancelAction() {
        return EditorAction.<T>builder().label($(CoreApplicationTranslator.ACTION.CANCEL))
            .icon(VaadinIcon.CLOSE).action(this::cancelAction).build();
    }

    @Override
    public Collection<EditorAction<T>> createDefaultEditorActions() {
        return Arrays.asList(createCancelAction());
    }

    /**
     * Cria o layout da aplicação
     */
    protected void createLayout() {
        setCloseOnEsc(true);
        setCloseOnOutsideClick(false);
        setResizable(true);
        setDraggable(true);
        DialogHeaderBar.addTo(this);
        Component content = createContentView(viewModel.getContentViewModel())
            .cast(Component.class);
        // Contêiner de consulta do editor: as regras de responsividade do
        // conteúdo respondem à largura do editor, não à viewport (B-05/D-17).
        content.addClassName("ia-editor-content");
        add(content);
        getFooter().getElement().getClassList().add("ia-editor-actions");
        addActions(createDefaultEditorActions());
    }

    @Override
    public Locale getLocale() {
        return super.getLocale();
    }

    @Override
    public void handleError(Exception ex) {
        IEditorView.super.handleError(ex);
        ExceptionViewFactory.handle(ex);
    }

    @Override
    public boolean refreshAction(EditorAction<T> action) {
        return action.getEnableFunction().apply(getViewModel().getModel());
    }

    /**
     * Atualiza o botão em relação a ação
     *
     * @param action {@link EditorAction}
     * @param button {@link Button}
     */
    public void refreshButton(EditorAction<T> action, Button button) {
        boolean status = refreshAction(action);
        button.setEnabled(status);
    }

    @Override
    public void refreshButtons() {
        editorButtons.entrySet().forEach(entry -> {
            refreshButton(entry.getKey(), entry.getValue());
        });
    }

    @Override
    public void setSize(Size width, Size height) {
        setWidth(ViewSizeTokens.fluid(width, ViewSizeTokens.EDITOR_MAX_WIDTH));
        setHeight(ViewSizeTokens.fluid(height, ViewSizeTokens.EDITOR_MAX_HEIGHT));
    }

    @Override
    public void show() {
        open();
    }
}
