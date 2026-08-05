package com.ia.core.security.view.privilege.operation.page;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeOperationDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.security.view.privilege.operation.form.PrivilegeOperationFormViewModelConfig;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.ia.core.view.components.page.viewModel.CollectionPageViewModelConfig;
import com.ia.core.view.manager.collection.DefaultCollectionBaseManager;
import lombok.Getter;

import java.util.function.Supplier;


/**
 * Classe de configuração para privilege operation page view model.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a PrivilegeOperationPageViewModelConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public class PrivilegeOperationPageViewModelConfig
    extends CollectionPageViewModelConfig<PrivilegeOperationDTO> {

    @Getter
    private final Supplier<PrivilegeDTO> privilege;

    @Getter
    private final PrivilegeManager privilegeManager;

    /**
     * @param service
     * @param privilege
     * @param privilegeManager
     */
    public PrivilegeOperationPageViewModelConfig(DefaultCollectionBaseManager<PrivilegeOperationDTO> service,
                                                 Supplier<PrivilegeDTO> privilege,
                                                 PrivilegeManager privilegeManager) {
        super(service);
        this.privilege = privilege;
        this.privilegeManager = privilegeManager;
    }

    @Override
    protected FormViewModelConfig<PrivilegeOperationDTO> createFormViewModelConfig(boolean readOnly) {
        return new PrivilegeOperationFormViewModelConfig(readOnly, privilege, privilegeManager);
    }
}
