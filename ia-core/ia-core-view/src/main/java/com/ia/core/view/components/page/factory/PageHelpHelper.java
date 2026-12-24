package com.ia.core.view.components.page.factory;

import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.service.translator.Translator;
import com.ia.core.view.components.page.viewModel.IPageViewModel;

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
        return translator.getTranslation(CoreApplicationTranslator.VIEW.PAGE_LISTING,
            translator.getTranslation(viewModel.getType().getCanonicalName()));
    }

    /**
     * Gets the help description with available actions.
     *
     * @return the help description
     */
    public String getHelpDescription() {
        String typeName = translator.getTranslation(viewModel.getType().getCanonicalName());
        return translator.getTranslation(CoreApplicationTranslator.VIEW.PAGE_LISTING_DESCRIPTION,
            typeName, buildActionsDescription());
    }

    /**
     * Builds the description of available actions.
     *
     * @return the actions description
     */
    private String buildActionsDescription() {
        StringBuilder sb = new StringBuilder(
            translator.getTranslation(CoreApplicationTranslator.HELP.PAGE_AVAILABLE_ACTIONS)).append(": ");
        if (actionFactory.isNewButtonVisible()) {
            sb.append(translator.getTranslation(CoreApplicationTranslator.ACTION.NEW)).append(", ");
        }
        if (actionFactory.isEditButtonVisible()) {
            sb.append(translator.getTranslation(CoreApplicationTranslator.ACTION.EDIT)).append(", ");
        }
        if (actionFactory.isCopyButtonVisible()) {
            sb.append(translator.getTranslation(CoreApplicationTranslator.ACTION.COPY)).append(", ");
        }
        if (actionFactory.isViewButtonVisible()) {
            sb.append(translator.getTranslation(CoreApplicationTranslator.ACTION.VIEW)).append(", ");
        }
        if (actionFactory.isDeleteButtonVisible()) {
            sb.append(translator.getTranslation(CoreApplicationTranslator.ACTION.DELETE)).append(", ");
        }
        if (actionFactory.isPrintButtonVisible()) {
            sb.append(translator.getTranslation(CoreApplicationTranslator.ACTION.PRINT)).append(", ");
        }
        if (actionFactory.isFilterButtonVisible()) {
            sb.append(translator.getTranslation(CoreApplicationTranslator.ACTION.FILTER)).append(", ");
        }
        if (sb.length() > 2) {
            sb.setLength(sb.length() - 2);
        }
        sb.append(".");
        return sb.toString();
    }
}
