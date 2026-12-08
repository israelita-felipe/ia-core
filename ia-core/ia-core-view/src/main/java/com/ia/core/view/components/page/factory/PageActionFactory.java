package com.ia.core.view.components.page.factory;

import com.ia.core.service.translator.Translator;
import com.ia.core.view.components.editor.viewModel.IEditorViewModel;
import com.ia.core.view.components.page.viewModel.IPageViewModel;
import com.ia.core.view.components.page.viewModel.IPageViewModel.PageAction;
import com.ia.core.view.utils.Size;
import com.vaadin.flow.component.icon.VaadinIcon;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Factory for creating standard {@link PageAction} instances.
 * Extracts action creation logic from PageView to improve testability and reusability.
 *
 * @param <T> Type of data
 * @author Israel Araújo
 * @since 1.0.0
 */
public class PageActionFactory<T extends Serializable> {

    private final IPageViewModel<T> viewModel;
    private final Translator translator;

    /**
     * Creates a new PageActionFactory.
     *
     * @param viewModel the page view model
     * @param translator the translator for i18n
     */
    public PageActionFactory(IPageViewModel<T> viewModel, Translator translator) {
        this.viewModel = viewModel;
        this.translator = translator;
    }

    /**
     * Creates the default page actions (new, edit, copy, delete, view, print, filter).
     *
     * @return collection of default actions
     */
    public Collection<PageAction<T>> createDefaultPageActions() {
        Collection<PageAction<T>> actions = new ArrayList<>();
        if (isNewButtonVisible()) {
            actions.add(createNewAction());
        }
        if (isEditButtonVisible()) {
            actions.add(createEditAction());
        }
        if (isCopyButtonVisible()) {
            actions.add(createCopyAction());
        }
        if (isViewButtonVisible()) {
            actions.add(createViewAction());
        }
        if (isDeleteButtonVisible()) {
            actions.add(createDeleteAction());
        }
        if (isPrintButtonVisible()) {
            actions.add(createPrintAction());
        }
        if (isFilterButtonVisible()) {
            actions.add(createFilterAction());
        }
        return actions;
    }

    /**
     * Creates the new/create action.
     *
     * @return the new action
     */
    public PageAction<T> createNewAction() {
        return PageAction.<T>builder().icon(VaadinIcon.PLUS_CIRCLE)
            .enableFunction(object -> canInsert()).action(this::executeCreateAction)
            .helpDescription(translator.getTranslation(
                "core.help.page.new", translator.getTranslation(viewModel.getType().getCanonicalName())))
            .build();
    }

    /**
     * Creates the edit action.
     *
     * @return the edit action
     */
    public PageAction<T> createEditAction() {
        return PageAction.<T>builder().icon(VaadinIcon.PENCIL)
            .enableFunction(this::canEdit).action(this::executeEditAction)
            .helpDescription(translator.getTranslation(
                "core.help.page.edit", translator.getTranslation(viewModel.getType().getCanonicalName())))
            .build();
    }

    /**
     * Creates the copy action.
     *
     * @return the copy action
     */
    public PageAction<T> createCopyAction() {
        return PageAction.<T>builder().icon(VaadinIcon.COPY)
            .enableFunction(this::canCopy).action(this::executeCopyAction)
            .helpDescription(translator.getTranslation(
                "core.help.page.copy", translator.getTranslation(viewModel.getType().getCanonicalName())))
            .build();
    }

    /**
     * Creates the delete action.
     *
     * @return the delete action
     */
    public PageAction<T> createDeleteAction() {
        return PageAction.<T>builder().icon(VaadinIcon.TRASH)
            .enableFunction(this::canDelete).action(this::executeDeleteAction)
            .helpDescription(translator.getTranslation(
                "core.help.page.delete", translator.getTranslation(viewModel.getType().getCanonicalName())))
            .build();
    }

    /**
     * Creates the view action.
     *
     * @return the view action
     */
    public PageAction<T> createViewAction() {
        return PageAction.<T>builder().icon(VaadinIcon.EYE)
            .enableFunction(this::canView).action(this::executeViewAction)
            .helpDescription(translator.getTranslation(
                "core.help.page.view", translator.getTranslation(viewModel.getType().getCanonicalName())))
            .build();
    }

    /**
     * Creates the print action.
     *
     * @return the print action
     */
    public PageAction<T> createPrintAction() {
        return PageAction.<T>builder().icon(VaadinIcon.PRINT)
            .group(translator.getTranslation("core.reports"))
            .enableFunction(object -> canPrint()).action(this::executePrintAction)
            .helpDescription(translator.getTranslation(
                "core.help.page.print", translator.getTranslation(viewModel.getType().getCanonicalName())))
            .build();
    }

    /**
     * Creates the filter action.
     *
     * @return the filter action
     */
    public PageAction<T> createFilterAction() {
        return PageAction.<T>builder().icon(VaadinIcon.FILTER)
            .enableFunction(object -> true)
            .group(translator.getTranslation("core.filter")).action(this::executeFilterAction)
            .helpDescription(translator.getTranslation("core.help.page.filter"))
            .build();
    }

    /**
     * Creates the save editor action.
     *
     * @return the save action
     */
    public IEditorViewModel.EditorAction<T> createSaveAction() {
        return IEditorViewModel.EditorAction.<T>builder().icon(VaadinIcon.CHECK)
            .label(translator.getTranslation("core.action.save"))
            .enableFunction(this::canSave).action(this::executeSaveAction)
            .build();
    }

    /**
     * Creates the default editor actions (save).
     *
     * @return collection of editor actions
     */
    public Collection<IEditorViewModel.EditorAction<T>> createDefaultEditorActions() {
        return List.of(createSaveAction());
    }

    /**
     * Gets the editor width.
     *
     * @return the width
     */
    public Size getEditorWidth() {
        return Size.builder().size(800).unit(com.vaadin.flow.component.Unit.PIXELS).build();
    }

    /**
     * Gets the editor height.
     *
     * @return the height
     */
    public Size getEditorHeight() {
        return Size.builder().size(600).unit(com.vaadin.flow.component.Unit.PIXELS).build();
    }

    // --- Visibility checks (delegated to viewModel) ---

    public boolean isNewButtonVisible() {
        return !viewModel.isReadOnly();
    }

    public boolean isEditButtonVisible() {
        return !viewModel.isReadOnly();
    }

    public boolean isCopyButtonVisible() {
        return !viewModel.isReadOnly();
    }

    public boolean isDeleteButtonVisible() {
        return !viewModel.isReadOnly();
    }

    public boolean isViewButtonVisible() {
        return true;
    }

    public boolean isPrintButtonVisible() {
        return true;
    }

    public boolean isFilterButtonVisible() {
        return true;
    }

    // --- Permission checks (delegated to viewModel) ---

    protected boolean canDelete(T object) {
        return viewModel.canDelete(object);
    }

    protected boolean canCopy(T object) {
        return viewModel.canCopy(object);
    }

    protected boolean canEdit(T object) {
        return viewModel.canEdit(object);
    }

    protected boolean canInsert() {
        return viewModel.canInsert();
    }

    protected boolean canSave(T object) {
        return viewModel.canSave(object);
    }

    protected boolean canView(T object) {
        return viewModel.canView(object);
    }

    protected boolean canPrint() {
        return viewModel.canPrint();
    }

    // --- Action executors (to be implemented by PageView) ---

    protected void executeCreateAction() {
        throw new UnsupportedOperationException("executeCreateAction must be implemented by PageView");
    }

    protected void executeEditAction() {
        throw new UnsupportedOperationException("executeEditAction must be implemented by PageView");
    }

    protected void executeCopyAction() {
        throw new UnsupportedOperationException("executeCopyAction must be implemented by PageView");
    }

    protected void executeDeleteAction() {
        throw new UnsupportedOperationException("executeDeleteAction must be implemented by PageView");
    }

    protected void executeViewAction() {
        throw new UnsupportedOperationException("executeViewAction must be implemented by PageView");
    }

    protected void executePrintAction() {
        throw new UnsupportedOperationException("executePrintAction must be implemented by PageView");
    }

    protected void executeFilterAction() {
        throw new UnsupportedOperationException("executeFilterAction must be implemented by PageView");
    }

    protected void executeSaveAction(T object) {
        throw new UnsupportedOperationException("executeSaveAction must be implemented by PageView");
    }
}