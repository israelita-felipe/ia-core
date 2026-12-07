package com.ia.core.view.components.page.factory;

import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.page.viewModel.IPageViewModel;
import com.ia.core.view.utils.DataProviderFactory;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.provider.ConfigurableFilterDataProvider;
import com.vaadin.flow.data.provider.DataProvider;

import java.io.Serializable;
import java.util.function.Function;

/**
 * Handles layout creation for page views.
 * Extracted from PageView to follow Single Responsibility Principle.
 *
 * @param <T> Type of data
 * @author Israel Araújo
 * @since 1.0.0
 */
public abstract class PageLayout<T extends Serializable> {

    private final IPageViewModel<T> viewModel;
    private IListView<T> listView;

    /**
     * Creates a new PageLayout instance.
     *
     * @param viewModel the page view model
     */
    public PageLayout(IPageViewModel<T> viewModel) {
        this.viewModel = viewModel;
    }

    /**
     * Creates the main layout structure.
     *
     * @param tabSheetCreator the tab sheet creator function
     * @return the horizontal layout wrapper
     */
    public HorizontalLayout createLayout(Function<String, com.vaadin.flow.component.tabs.TabSheet> tabSheetCreator) {
        HorizontalLayout wrapper = new HorizontalLayout();
        createDataWrapper(wrapper, tabSheetCreator);
        wrapper.setPadding(false);
        wrapper.setMargin(false);
        wrapper.setSizeFull();
        return wrapper;
    }

    /**
     * Creates the data wrapper (vertical layout with toolbar and list).
     *
     * @param wrapper the horizontal layout wrapper
     * @param tabSheetCreator the tab sheet creator
     */
    private void createDataWrapper(HorizontalLayout wrapper, Function<String, com.vaadin.flow.component.tabs.TabSheet> tabSheetCreator) {
        VerticalLayout dataWrapper = new VerticalLayout();
        dataWrapper.setPadding(false);

        // Create toolbar using the view's HasTabSheetCreator
        com.vaadin.flow.component.tabs.TabSheet toolBar = tabSheetCreator.apply("toolBar");
        toolBar.setWidthFull();
        dataWrapper.add(toolBar);

        // Create list view
        createListView(dataWrapper, viewModel.getListViewModel());

        dataWrapper.setSizeFull();
        wrapper.add(dataWrapper);
    }

    /**
     * Creates the list view.
     *
     * @param dataWrapper the data wrapper vertical layout
     * @param listViewModel the list view model
     */
    private void createListView(VerticalLayout dataWrapper, IListViewModel<T> listViewModel) {
        listView = createListView(listViewModel);
        listView.addItemClickListener(click -> {
            viewModel.setSelected(click.getItem());
            // Button refresh will be handled by the page view
        });
        listView.setDataProvider(createDataProvider());
        dataWrapper.add(listView.cast(Component.class));
    }

    /**
     * Creates the list view from the list view model.
     *
     * @param listViewModel the list view model
     * @return the list view
     */
    protected abstract IListView<T> createListView(IListViewModel<T> listViewModel);

    /**
     * Creates the data provider for the list view.
     *
     * @return the data provider
     */
    protected ConfigurableFilterDataProvider<T, Void, SearchRequestDTO> createDataProvider() {
        DataProvider<T, SearchRequestDTO> dataProvider = DataProviderFactory
            .createDataProviderFromManager(viewModel.getService());
        ConfigurableFilterDataProvider<T, Void, SearchRequestDTO> configurableFilter = dataProvider
            .withConfigurableFilter();
        configurableFilter
            .setFilter(viewModel.getSearchRequestViewModel().getModel());
        return configurableFilter;
    }

    /**
     * Gets the list view.
     *
     * @return the list view
     */
    public IListView<T> getListView() {
        return listView;
    }

    /**
     * Sets the list view.
     *
     * @param listView the list view
     */
    public void setListView(IListView<T> listView) {
        this.listView = listView;
    }
}