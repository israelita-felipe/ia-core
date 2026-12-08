package com.ia.core.view.components.page.factory;

import com.ia.core.model.filter.FieldType;
import com.ia.core.service.dto.filter.FilterProperty;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.components.filter.ISearchRequestView;
import com.ia.core.view.components.filter.SearchRequestView;
import com.ia.core.view.components.filter.viewModel.ISearchRequestViewModel;
import com.ia.core.view.components.page.viewModel.IPageViewModel;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.data.converter.Converter;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

import java.io.Serializable;

/**
 * Handles search/filter creation and management for page views.
 * Extracted from PageView to follow Single Responsibility Principle.
 *
 * @param <T> Type of data
 * @author Israel Araújo
 * @since 1.0.0
 */
public class PageFilters<T extends Serializable> {

    private final IPageViewModel<T> viewModel;
    private ISearchRequestView search;

    /**
     * Creates a new PageFilters instance.
     *
     * @param viewModel the page view model
     */
    public PageFilters(IPageViewModel<T> viewModel) {
        this.viewModel = viewModel;
    }

    /**
     * Creates the filter component.
     *
     * @param wrapper the horizontal layout wrapper
     */
    public void createFilter(HorizontalLayout wrapper) {
        search = createFilter(viewModel.getSearchRequestViewModel());
        search.setVisible(false);
        wrapper.add((Component) search);
    }

    /**
     * Creates a filter view from the search request view model.
     *
     * @param searchViewModel the search request view model
     * @return the search request view
     */
    public ISearchRequestView createFilter(ISearchRequestViewModel searchViewModel) {
        return new SearchRequestView(searchViewModel) {
            private static final long serialVersionUID = 1279579319204324063L;

            @Override
            public void search() {
                try {
                    super.search();
                    // The list view refresh will be handled by the page view
                } catch (Exception e) {
                    handleError(e);
                }
            }

            @Override
            public HasValue<?, ?> createFilterRequestValorField(HasValue<?, ?> field,
                                                                FilterProperty key,
                                                                String label,
                                                                FieldType type) {
                return createFilterRequestValorField(field, key, label, type);
            }

            @Override
            protected Converter<?, ?> createFilterRequestValorFilterConverter(Converter<?, ?> valorFieldConverter,
                                                                              FilterProperty key) {
                return createFilterRequestValorFilterConverter(valorFieldConverter, key);
            }
        };
    }

    /**
     * Creates the converter for the filter value field.
     *
     * @param filterRequestValorFilterConverter the base converter
     * @param key                               the filter property key
     * @return the converter
     */
    public Converter<?, ?> createFilterRequestValorFilterConverter(Converter<?, ?> filterRequestValorFilterConverter,
                                                                   FilterProperty key) {
        return filterRequestValorFilterConverter;
    }

    /**
     * Creates the filter value field.
     *
     * @param field the base field
     * @param key   the filter property key
     * @param label the field label
     * @param type  the field type
     * @return the value field
     */
    public HasValue<?, ?> createFilterRequestValorField(HasValue<?, ?> field,
                                                        FilterProperty key,
                                                        String label,
                                                        FieldType type) {
        return field;
    }

    /**
     * Shows/hides the filter.
     */
    public void toggleFilter() {
        if (search != null) {
            search.setVisible(!search.isVisible());
        }
    }

    /**
     * Gets the search view.
     *
     * @return the search view
     */
    public ISearchRequestView getSearch() {
        return search;
    }

    /**
     * Sets the search view.
     *
     * @param search the search view
     */
    public void setSearch(ISearchRequestView search) {
        this.search = search;
    }
}