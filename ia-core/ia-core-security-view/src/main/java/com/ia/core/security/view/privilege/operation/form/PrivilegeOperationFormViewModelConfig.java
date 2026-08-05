package com.ia.core.security.view.privilege.operation.form;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeOperationDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import lombok.Getter;

import java.util.function.Supplier;


/**
 * Classe de configuração para privilege operation form view model.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a PrivilegeOperationFormViewModelConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public class PrivilegeOperationFormViewModelConfig
    extends FormViewModelConfig<PrivilegeOperationDTO> {

    @Getter
    private final Supplier<PrivilegeDTO> privilege;

    @Getter
    private final PrivilegeManager privilegeManager;

    /**
     * @param readOnly
     * @param privilege
     * @param privilegeManager
     */
    public PrivilegeOperationFormViewModelConfig(boolean readOnly,
                                                 Supplier<PrivilegeDTO> privilege,
                                                 PrivilegeManager privilegeManager) {
        super(readOnly);
        this.privilege = privilege;
        this.privilegeManager = privilegeManager;
    }

}
