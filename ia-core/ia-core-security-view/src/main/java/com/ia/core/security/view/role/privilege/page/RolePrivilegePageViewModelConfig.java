package com.ia.core.security.view.role.privilege.page;

import com.ia.core.security.service.model.role.RolePrivilegeDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.security.view.role.privilege.form.RolePrivilegeFormViewModelConfig;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.ia.core.view.components.page.viewModel.CollectionPageViewModelConfig;
import com.ia.core.view.manager.collection.DefaultCollectionBaseManager;
import lombok.Getter;


/**
 * Classe de configuração para role privilege page view model.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a RolePrivilegePageViewModelConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public class RolePrivilegePageViewModelConfig
    extends CollectionPageViewModelConfig<RolePrivilegeDTO> {

    @Getter
    private final PrivilegeManager privilegeManager;

    /**
     * @param service
     */
    public RolePrivilegePageViewModelConfig(DefaultCollectionBaseManager<RolePrivilegeDTO> service,
                                            PrivilegeManager privilegeManager) {
        super(service);
        this.privilegeManager = privilegeManager;
    }

    @Override
    protected FormViewModelConfig<RolePrivilegeDTO> createFormViewModelConfig(boolean readOnly) {
        return new RolePrivilegeFormViewModelConfig(readOnly, privilegeManager);
    }
}
