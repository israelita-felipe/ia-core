package com.ia.core.security.view.user.privilege.form;

import com.ia.core.security.service.model.user.UserPrivilegeDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import lombok.Getter;


/**
 * Classe de configuração para user privilege form view model.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a UserPrivilegeFormViewModelConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public class UserPrivilegeFormViewModelConfig
    extends FormViewModelConfig<UserPrivilegeDTO> {
    /**
     * {@link PrivilegeManager}
     */
    @Getter
    private final PrivilegeManager privileManager;


    /**
     * @param readOnly
     * @param privileManager
     */
    public UserPrivilegeFormViewModelConfig(boolean readOnly,
                                            PrivilegeManager privileManager) {
        super(readOnly);
        this.privileManager = privileManager;
    }

    /**
     * @return gerenciador de privilégios
     */
    public PrivilegeManager getPrivilegeManager() {
        return privileManager;
    }
}
