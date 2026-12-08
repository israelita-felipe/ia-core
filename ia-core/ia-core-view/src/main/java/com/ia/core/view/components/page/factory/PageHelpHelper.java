package com.ia.core.view.components.page.factory;

import com.ia.core.service.translator.Translator;
import com.ia.core.view.components.page.viewModel.IPageViewModel;
import com.ia.core.view.components.page.factory.PageActionFactory;

import java.io.Serializable;

/**
 * Helper for generating help text for page views.
 * Extracts help text generation logic from PageView.
 *
 * @param <T> Type of data
 * @author Israel Araújo
 * @since 1.0.0
 */
public class PageHelpHelper<T extends Serializable> {

    private final IPageViewModel<T> viewModel;
    private final PageActionFactory<T> actionFactory;
    private final Translator translator;

    /**
     * Creates a new PageHelpHelper.
     *
     * @param viewModel     the page view model
     * @param actionFactory the page action factory
     * @param translator    the translator
     */
    public PageHelpHelper(IPageViewModel<T> viewModel, PageActionFactory<T> actionFactory, Translator translator) {
        this.viewModel = viewModel;
        this.actionFactory = actionFactory;
        this.translator = translator;
    }

    /**
     * Gets the help title.
     *
     * @return the help title
     */
    public String getHelpTitle() {
        return translator.getTranslation("core.view.page.listing", translator.getTranslation(viewModel.getType().getCanonicalName()));
    }

    /**
     * Gets the help description with available actions.
     *
     * @return the help description
     */
    public String getHelpDescription() {
        String typeName = translator.getTranslation(viewModel.getType().getCanonicalName());
        String actionsDescription = buildActionsDescription();
        return String.format(
            "Página de listagem de %s. %s",
            typeName,
            actionsDescription
        );
    }

    /**
     * Builds the description of available actions.
     *
     * @return the actions description
     */
    private String buildActionsDescription() {
        StringBuilder sb = new StringBuilder("Operações disponíveis: ");
        if (actionFactory.isNewButtonVisible()) {
            sb.append("Novo, ");
        }
        if (actionFactory.isEditButtonVisible()) {
            sb.append("Editar, ");
        }
        if (actionFactory.isCopyButtonVisible()) {
            sb.append("Copiar, ");
        }
        if (actionFactory.isViewButtonVisible()) {
            sb.append("Visualizar, ");
        }
        if (actionFactory.isDeleteButtonVisible()) {
            sb.append("Excluir, ");
        }
        if (actionFactory.isPrintButtonVisible()) {
            sb.append("Imprimir, ");
        }
        if (actionFactory.isFilterButtonVisible()) {
            sb.append("Filtrar, ");
        }
        if (sb.length() > 2) {
            sb.setLength(sb.length() - 2);
        }
        sb.append(".");
        return sb.toString();
    }
}