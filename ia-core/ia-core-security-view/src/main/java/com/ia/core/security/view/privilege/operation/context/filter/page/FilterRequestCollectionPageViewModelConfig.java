package com.ia.core.security.view.privilege.operation.context.filter.page;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.security.view.privilege.operation.context.filter.form.FilterRequestCollectionFormViewModelConfig;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.ia.core.view.components.page.viewModel.CollectionPageViewModelConfig;
import com.ia.core.view.manager.collection.DefaultCollectionBaseManager;
import lombok.Getter;

import java.util.function.Supplier;

/**
 * Classe de configuração para o view model da página de coleção de filtros de requisição.
 *
 * <p>Responsável por gerenciar as configurações do
 * {@link FilterRequestCollectionPageViewModel}, incluindo
 * o privilégio atual, o gerenciador de privilégios e
 * a configuração do view model do formulário.</p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see FilterRequestCollectionPageViewModel
 * @see FilterRequestCollectionFormViewModelConfig
 */
public class FilterRequestCollectionPageViewModelConfig
    extends CollectionPageViewModelConfig<FilterRequestDTO> {

    @Getter
    private final Supplier<PrivilegeDTO> privilege;

    @Getter
    private final PrivilegeManager privilegeManager;

    /**
     * Constrói uma nova instância da configuração do view model da página de coleção de filtros de requisição.
     *
     * @param service        o gerenciador de coleção (não pode ser null)
     * @param privilege      fornecedor do privilégio atual (não pode ser null)
     * @param privilegeManager o gerenciador de privilégios (não pode ser null)
     */
    public FilterRequestCollectionPageViewModelConfig(DefaultCollectionBaseManager<FilterRequestDTO> service,
                                                             Supplier<PrivilegeDTO> privilege,
                                                             PrivilegeManager privilegeManager) {
        super(service);
        this.privilege = privilege;
        this.privilegeManager = privilegeManager;
    }

    /**
     * Cria a configuração do view model do formulário para esta página de coleção.
     *
     * @param readOnly indica se o formulário deve ser somente leitura
     * @return a configuração do view model do formulário
     */
    @Override
    protected FormViewModelConfig<FilterRequestDTO> createFormViewModelConfig(boolean readOnly) {
        return new FilterRequestCollectionFormViewModelConfig(readOnly, privilege, privilegeManager, null);
    }
}
