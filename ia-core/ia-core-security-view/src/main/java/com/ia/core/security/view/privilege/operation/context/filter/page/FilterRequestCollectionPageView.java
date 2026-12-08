package com.ia.core.security.view.privilege.operation.context.filter.page;

import com.ia.core.security.view.privilege.operation.context.filter.form.FilterRequestCollectionFormView;
import com.ia.core.security.view.privilege.operation.context.filter.list.FilterRequestCollectionListView;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.page.CollectionPageView;
import com.ia.core.view.components.page.viewModel.ICollectionPageViewModel;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.ReportUtils;
import com.ia.core.view.components.dialog.factory.ViewFactory;

/**
 * View de página de coleção para filtros de requisição de contexto de operação de privilégio.
 *
 * <p>Implementa o padrão MVVM para gerenciamento de uma coleção
 * de {@link FilterRequestDTO}, incluindo um formulário para adição
 * e edição de filtros e uma lista para exibição dos mesmos.</p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see FilterRequestCollectionPageViewModel
 * @see FilterRequestCollectionFormView
 * @see FilterRequestCollectionListView
 */
public class FilterRequestCollectionPageView
    extends CollectionPageView<FilterRequestDTO> {

    private static final long serialVersionUID = 1L;

    /**
     * Constrói uma nova instância da view de página de coleção de filtros de requisição.
     *
     * @param viewModel o view model da página de coleção (não pode ser null)
     */
    public FilterRequestCollectionPageView(ICollectionPageViewModel<FilterRequestDTO> viewModel,
        ViewFactory viewFactory) {
        super(viewModel, viewFactory);
    }

    /**
     * Cria a view de formulário para edição de um filtro de requisição.
     *
     * @param formViewModel o view model do formulário (não pode ser null)
     * @return a view de formulário criada
     */
    @Override
    public FilterRequestCollectionFormView createFormView(com.ia.core.view.components.form.viewModel.IFormViewModel<FilterRequestDTO> formViewModel) {
        return new FilterRequestCollectionFormView(formViewModel, viewFactory);
    }

    /**
     * Cria a view de lista para exibição dos filtros de requisição.
     *
     * @param listViewModel o view model da lista (não pode ser null)
     * @return a view de lista criada
     */
    @Override
    public FilterRequestCollectionListView createListView(com.ia.core.view.components.list.viewModel.IListViewModel<FilterRequestDTO> listViewModel) {
        return new FilterRequestCollectionListView(listViewModel);
    }

    /**
     * Define a chave de contexto para filtrar os filtros disponíveis na página de coleção.
     *
     * @param contextKey a chave de contexto do filtro selecionado
     */
    public void setContextKey(String contextKey) {
        if (getViewModel() instanceof FilterRequestCollectionPageViewModel vm) {
            vm.setContextKey(contextKey);
        }
    }
}
