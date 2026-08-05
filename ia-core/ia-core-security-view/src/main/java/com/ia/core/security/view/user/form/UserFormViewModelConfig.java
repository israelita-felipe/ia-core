package com.ia.core.security.view.user.form;

import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.security.view.role.RoleManager;
import com.ia.core.security.view.user.UserRoleManager;
import com.ia.core.security.view.user.UserRoleManagerConfig;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import lombok.Getter;


/**
 * Classe de configuração para user form view model.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a UserFormViewModelConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public class UserFormViewModelConfig
    extends FormViewModelConfig<UserDTO> {
    /**
     * {@link PrivilegeManager}
     */
    @Getter
    private final PrivilegeManager privileService;
    /**
     * {@link RoleManager}
     */
    @Getter
    private final RoleManager roleService;


    /**
     * @param readOnly
     * @param privileService
     * @param roleService
     */
    public UserFormViewModelConfig(boolean readOnly,
                                   PrivilegeManager privileService,
                                   RoleManager roleService) {
        super(readOnly);
        this.privileService = privileService;
        this.roleService = roleService;
    }

    /**
     * @return {@link UserRoleManager}
     */
    public UserRoleManager getUserRoleManager() {
        return new UserRoleManager(new UserRoleManagerConfig(roleService));
    }
}
