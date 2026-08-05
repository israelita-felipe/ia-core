package com.ia.core.security.view.privilege.operation.context.form;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeOperationContextDTO;
import com.ia.core.security.view.privilege.operation.context.filter.page.FilterRequestCollectionPageViewModel;
import com.ia.core.security.view.privilege.operation.context.filter.page.FilterRequestCollectionPageViewModelConfig;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.view.components.form.viewModel.FormViewModel;
import com.ia.core.view.manager.collection.DefaultCollectionBaseManager;
import com.ia.core.view.utils.ManagerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

/**
 * View Model do formulário de contexto de operação de privilégio.
 *
 * <p>Gerencia o estado do formulário de contexto de operação de privilégio,
 * incluindo a chave de contexto selecionada, os filtros disponíveis e
 * o view model da página de coleção de filtros de requisição.</p>
 *
 * <p>Principais responsabilidades:
 * <ul>
 *   <li>Fornecer a lista de filtros de contexto disponíveis</li>
 *   <li>Propagar o modelo e o estado somente leitura para o view model da página de coleção</li>
 *   <li>Expor o view model da página de coleção de filtros de requisição</li>
 * </ul></p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see PrivilegeOperationContextFormView
 * @see FilterRequestCollectionPageViewModel
 */
public class PrivilegeOperationContextFormViewModel
        extends FormViewModel<PrivilegeOperationContextDTO> {

    private final FilterRequestCollectionPageViewModel filterRequestCollectionPageViewModel;

    /**
     * Constrói uma nova instância do view model do formulário de contexto de operação de privilégio.
     *
     * @param config a configuração do view model (não pode ser null)
     */
    public PrivilegeOperationContextFormViewModel(PrivilegeOperationContextFormViewModelConfig config) {
        super(config);
        DefaultCollectionBaseManager<FilterRequestDTO> service =
                ManagerFactory.createManagerFromCollection(ArrayList::new, item -> UUID.randomUUID().getMostSignificantBits());
        this.filterRequestCollectionPageViewModel = new FilterRequestCollectionPageViewModel(
                new FilterRequestCollectionPageViewModelConfig(service, config.getPrivilege(), config.getPrivilegeManager()));
    }

    /**
     * Retorna a configuração deste view model, tipada como {@link PrivilegeOperationContextFormViewModelConfig}.
     *
     * @return a configuração do view model
     */
    @Override
    public PrivilegeOperationContextFormViewModelConfig getConfig() {
        return (PrivilegeOperationContextFormViewModelConfig) super.getConfig();
    }

    /**
     * Define o modelo do formulário e propaga a chave de contexto para o view model da página de coleção.
     *
     * @param model o modelo do formulário de contexto de operação de privilégio
     */
    @Override
    public void setModel(PrivilegeOperationContextDTO model) {
        super.setModel(model);
        if (this.filterRequestCollectionPageViewModel != null) {
            this.filterRequestCollectionPageViewModel.setContextKey(model.getContextKey());
        }
    }

    /**
     * Define o estado somente leitura do formulário e propaga para o view model da página de coleção.
     *
     * @param readOnly {@code true} para tornar o formulário somente leitura, {@code false} caso contrário
     */
    @Override
    public void setReadOnly(boolean readOnly) {
        super.setReadOnly(readOnly);
        if (this.filterRequestCollectionPageViewModel != null) {
            this.filterRequestCollectionPageViewModel.setReadOnly(readOnly);
        }
    }

    /**
     * Retorna a coleção de filtros de contexto disponíveis para o privilégio atual.
     *
     * @return a coleção de filtros de contexto, ou uma coleção vazia se o privilégio não estiver disponível
     */
    public Collection<FilterRequestDTO> getContextFilters() {
        PrivilegeDTO privilege = getConfig().getPrivilege().get();
        if (privilege == null) {
            return Collections.emptyList();
        }
        return getConfig().getPrivilegeManager().getContextFilters(privilege.getName());
    }

    /**
     * Retorna o nome do privilégio atual.
     *
     * @return o nome do privilégio, ou {@code null} se o privilégio não estiver disponível
     */
    public String getPrivilegeName() {
        PrivilegeDTO privilege = getConfig().getPrivilege().get();
        if (privilege == null) {
            return null;
        }
        return privilege.getName();
    }

    /**
     * Retorna o view model da página de coleção de filtros de requisição.
     *
     * @return o view model da página de coleção de filtros de requisição
     */
    public FilterRequestCollectionPageViewModel getFilterRequestCollectionPageViewModel() {
        return filterRequestCollectionPageViewModel;
    }

}
