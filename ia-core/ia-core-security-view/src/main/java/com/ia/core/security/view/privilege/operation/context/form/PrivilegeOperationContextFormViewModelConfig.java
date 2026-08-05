package com.ia.core.security.view.privilege.operation.context.form;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeOperationContextDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import lombok.Getter;

import java.util.function.Supplier;

/**
 * Classe de configuração para o view model do formulário de contexto de operação de privilégio.
 *
 * <p>Responsável por gerenciar as configurações do
 * {@link PrivilegeOperationContextFormViewModel}, incluindo
 * o privilégio atual e o gerenciador de privilégios.</p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see PrivilegeOperationContextFormViewModel
 */
public class PrivilegeOperationContextFormViewModelConfig
    extends FormViewModelConfig<PrivilegeOperationContextDTO> {

    @Getter
    private final Supplier<PrivilegeDTO> privilege;

    @Getter
    private final PrivilegeManager privilegeManager;

    /**
     * Constrói uma nova instância da configuração do view model do formulário de contexto de operação de privilégio.
     *
     * @param readOnly       indica se o formulário está em modo somente leitura
     * @param privilege      fornecedor do privilégio atual (não pode ser null)
     * @param privilegeManager o gerenciador de privilégios (não pode ser null)
     */
    public PrivilegeOperationContextFormViewModelConfig(boolean readOnly,
                                                         Supplier<PrivilegeDTO> privilege,
                                                         PrivilegeManager privilegeManager) {
        super(readOnly);
        this.privilege = privilege;
        this.privilegeManager = privilegeManager;
    }

}
