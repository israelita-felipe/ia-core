package com.ia.core.view.components.page.factory;

import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.editor.formEditor.FormEditorView;
import com.ia.core.view.components.editor.formEditor.IFormEditorView;
import com.ia.core.view.components.editor.formEditor.viewModel.IFormEditorViewModel;
import com.ia.core.view.components.editor.viewModel.IEditorViewModel;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.page.viewModel.IPageViewModel;
import com.ia.core.view.utils.Size;
import com.ia.core.view.utils.ViewSizeTokens;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Handles editor view creation and management for page views.
 * Extracted from PageView to follow Single Responsibility Principle.
 *
 * @param <T> Type of data
 * @author Israel Araújo
 * @since 1.0.0
 */
public class PageEditor<T extends Serializable> {

    private final IPageViewModel<T> viewModel;
    private final ViewFactory viewFactory;
    private IFormEditorView<T> editorView;

    /**
     * Creates a new PageEditor instance.
     *
     * @param viewModel the page view model
     * @param viewFactory fábrica genérica de diálogos
     */
    public PageEditor(IPageViewModel<T> viewModel,
                      ViewFactory viewFactory) {
        this.viewModel = viewModel;
        this.viewFactory = viewFactory;
    }

    /**
     * Creates the editor view for a new/create action.
     *
     * @return the new object or null if error
     */
    public T createAction() {
        try {
            IFormEditorViewModel<T> editorViewModel = viewModel.create();
            T newObject = editorViewModel.getModel();
            this.editorView = createEditorView(editorViewModel);
            this.editorView.setHeaderTitle(viewModel.getTranslator().getTranslation(newObject.getClass().getCanonicalName()));
            this.editorView.setSize(getEditorWidth(), getEditorHeight());
            return newObject;
        } catch (Exception e) {
            handleError(e);
            return null;
        }
    }

    /**
     * Creates the editor view for a copy action.
     *
     * @param object the object to copy
     */
    public void copyAction(T object) {
        try {
            IFormEditorViewModel<T> editorViewModel = viewModel.copy(object);
            T newObject = editorViewModel.getModel();
            this.editorView = createEditorView(editorViewModel);
            this.editorView.setHeaderTitle(viewModel.getTranslator().getTranslation(newObject.getClass().getCanonicalName()));
            this.editorView.setSize(getEditorWidth(), getEditorHeight());
        } catch (Exception e) {
            handleError(e);
        }
    }

    /**
     * Creates the editor view for an edit action.
     *
     * @param object the object to edit
     */
    public void editAction(T object) {
        try {
            IFormEditorViewModel<T> editorViewModel = viewModel.edit(object);
            this.editorView = createEditorView(editorViewModel);
            this.editorView.setHeaderTitle(viewModel.getTranslator().getTranslation(object.getClass().getCanonicalName()));
            this.editorView.setSize(getEditorWidth(), getEditorHeight());
        } catch (Exception e) {
            handleError(e);
        }
    }

    /**
     * Creates the editor view for a view action.
     *
     * @param object the object to view
     */
    public void viewAction(T object) {
        try {
            IFormEditorViewModel<T> editorViewModel = viewModel.view(object);
            this.editorView = createEditorView(editorViewModel);
            this.editorView.setHeaderTitle(viewModel.getTranslator().getTranslation(object.getClass().getCanonicalName()));
            this.editorView.setSize(getEditorWidth(), getEditorHeight());
        } catch (Exception e) {
            handleError(e);
        }
    }

    /**
     * Creates the editor view from the editor view model.
     *
     * @param editorViewModel the editor view model
     * @return the form editor view
     */
    public IFormEditorView<T> createEditorView(IFormEditorViewModel<T> editorViewModel) {
        FormEditorView<T> editorView = new FormEditorView<>(editorViewModel, viewFactory) {
            private static final long serialVersionUID = 1L;

            @Override
            public IFormView<T> createContentView(com.ia.core.view.components.IViewModel<T> viewModel) {
                return createFormView((IFormViewModel<T>) viewModel);
            }

            @Override
            public Collection<IEditorViewModel.EditorAction<T>> createDefaultEditorActions() {
                Collection<IEditorViewModel.EditorAction<T>> actions = new ArrayList<>(PageEditor.this.createDefaultEditorActions());
                actions.addAll(super.createDefaultEditorActions());
                return actions;
            }
        };
        editorView.addClosedListener(onClose -> {
            refreshAll();
        });
        editorView.show();
        return editorView;
    }

    /**
     * Saves the object in the editor.
     *
     * @param object the object to save
     */
    public void saveAction(T object) {
        try {
            T saved = null;
            T selected = viewModel.getSelected();
            if (selected == null) {
                saved = viewModel.save(object);
            } else {
                saved = viewModel.update(selected, object);
            }
            if (editorView != null) {
                editorView.close();
            }
            showSucessMessage(viewModel.getTranslator().getTranslation("core.message.save.success"));
        } catch (Exception e) {
            handleError(e);
        } finally {
            refreshAll();
        }
    }

    /**
     * Creates the default editor actions (save).
     *
     * @return collection of editor actions
     */
    public Collection<IEditorViewModel.EditorAction<T>> createDefaultEditorActions() {
        return new ArrayList<>(List.of(createSaveAction()));
    }

    /**
     * Creates the save editor action.
     *
     * @return the save action
     */
    public IEditorViewModel.EditorAction<T> createSaveAction() {
        return IEditorViewModel.EditorAction.<T>builder().icon(com.vaadin.flow.component.icon.VaadinIcon.CHECK)
            .label(viewModel.getTranslator().getTranslation("core.action.save"))
            .enableFunction(this::canSave).action(this::saveAction)
            .build();
    }

    /**
     * Checks if the object can be saved.
     *
     * @param object the object
     * @return true if can save
     */
    protected boolean canSave(T object) {
        return viewModel.canSave(object);
    }

    /**
     * Gets the editor width.
     *
     * @return tamanho do token {@code --ia-size-editor-width}
     */
    protected Size getEditorWidth() {
        return ViewSizeTokens.editorWidth();
    }

    /**
     * Gets the editor height.
     *
     * @return tamanho do token {@code --ia-size-editor-height}
     */
    protected Size getEditorHeight() {
        return ViewSizeTokens.editorHeight();
    }

    /**
     * Creates a form view from the form view model.
     * To be overridden by concrete page implementations.
     *
     * @param formViewModel the form view model
     * @return the form view
     */
    protected IFormView<T> createFormView(IFormViewModel<T> formViewModel) {
        throw new UnsupportedOperationException("createFormView must be implemented by concrete PageView");
    }

    /**
     * Refreshes all data after editor operations.
     * To be overridden by concrete page implementations.
     */
    protected void refreshAll() {
        throw new UnsupportedOperationException("refreshAll must be implemented by concrete PageView");
    }

    /**
     * Shows a success message.
     * To be overridden by concrete page implementations.
     *
     * @param message the message
     */
    protected void showSucessMessage(String message) {
        throw new UnsupportedOperationException("showSucessMessage must be implemented by concrete PageView");
    }

    /**
     * Handles an error.
     * To be overridden by concrete page implementations.
     *
     * @param ex the exception
     */
    protected void handleError(Exception ex) {
        throw new UnsupportedOperationException("handleError must be implemented by concrete PageView");
    }

    /**
     * Gets the current editor view.
     *
     * @return the editor view
     */
    public IFormEditorView<T> getEditorView() {
        return editorView;
    }

    /**
     * Sets the editor view.
     *
     * @param editorView the editor view
     */
    public void setEditorView(IFormEditorView<T> editorView) {
        this.editorView = editorView;
    }
}
