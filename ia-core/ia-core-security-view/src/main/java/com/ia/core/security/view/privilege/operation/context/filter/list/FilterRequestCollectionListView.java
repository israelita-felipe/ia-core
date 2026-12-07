package com.ia.core.security.view.privilege.operation.context.filter.list;

import com.ia.core.security.service.model.privilege.PrivilegeOperationContextTranslator;
import com.ia.core.security.view.privilege.operation.context.filter.page.FilterRequestCollectionPageView;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.view.components.list.ListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.dialog.factory.ViewFactory;

/**
 * View de lista para filtros de requisição de contexto de operação de privilégio.
 *
 * <p>Implementa a exibição em grade dos filtros de requisição,
 * mostrando a chave, o operador, o estado de negação e o valor.</p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see FilterRequestCollectionPageView
 */
public class FilterRequestCollectionListView
    extends ListView<FilterRequestDTO> {

    private static final long serialVersionUID = 1L;

    /**
     * Constrói uma nova instância da view de lista de filtros de requisição.
     *
     * @param viewModel o view model da lista (não pode ser null)
     */
    public FilterRequestCollectionListView(IListViewModel<FilterRequestDTO> viewModel) {
        super(viewModel);
    }

    /**
     * Cria as colunas da grade para exibição dos filtros de requisição.
     *
     * <p>As colunas exibem: chave do filtro, operador,
     * estado de negação e valor.</p>
     */
    @Override
    protected void createColumns() {
        super.createColumns();
        addColumn("key").setHeader(PrivilegeOperationContextTranslator.CONTEXT_KEY);
        addColumn("operator").setHeader("Operador");
        addColumn("negate").setHeader("Negado");
        addColumn("value").setHeader(PrivilegeOperationContextTranslator.VALUES);
    }
}
