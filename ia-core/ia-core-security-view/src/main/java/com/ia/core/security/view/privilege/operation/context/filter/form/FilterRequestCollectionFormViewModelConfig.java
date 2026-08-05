package com.ia.core.security.view.privilege.operation.context.filter.form;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import lombok.Getter;

import java.util.function.Supplier;

/**
 * Classe de configuração para o view model do formulário de filtros de requisição.
 *
 * <p>Responsável por gerenciar as configurações do
 * {@link FilterRequestCollectionFormViewModel}, incluindo
 * o privilégio atual, o gerenciador de privilégios,
 * a chave de contexto e o modo somente leitura.</p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see FilterRequestCollectionFormViewModel
 */
public class FilterRequestCollectionFormViewModelConfig
    extends FormViewModelConfig<FilterRequestDTO> {

    @Getter
    private final Supplier<PrivilegeDTO> privilege;

    @Getter
    private final PrivilegeManager privilegeManager;

    @Getter
    private String contextKey;

    /**
     * Define a chave de contexto para filtrar os filtros disponíveis.
     *
     * @param contextKey a chave de contexto do filtro selecionado
     */
    public void setContextKey(String contextKey) {
        this.contextKey = contextKey;
    }

    /**
     * Constrói uma nova instância da configuração do view model do formulário de filtros de requisição.
     *
     * @param readOnly       indica se o formulário está em modo somente leitura
     * @param privilege      fornecedor do privilégio atual (não pode ser null)
     * @param privilegeManager o gerenciador de privilégios (não pode ser null)
     * @param contextKey     a chave de contexto para filtragem (pode ser null)
     */
    public FilterRequestCollectionFormViewModelConfig(boolean readOnly,
                                                     Supplier<PrivilegeDTO> privilege,
                                                     PrivilegeManager privilegeManager,
                                                     String contextKey) {
        super(readOnly);
        this.privilege = privilege;
        this.privilegeManager = privilegeManager;
        this.contextKey = contextKey;
    }

}
