package com.ia.core.security.view.privilege.operation.context.page;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeOperationContextDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.security.view.privilege.operation.context.form.PrivilegeOperationContextFormViewModelConfig;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.ia.core.view.components.page.viewModel.CollectionPageViewModelConfig;
import com.ia.core.view.manager.collection.DefaultCollectionBaseManager;
import lombok.Getter;

import java.util.function.Supplier;


/**
 * Classe de configuração para privilege operation context page view model.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a PrivilegeOperationContextPageViewModelConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public class PrivilegeOperationContextPageViewModelConfig
    extends CollectionPageViewModelConfig<PrivilegeOperationContextDTO> {

    @Getter
    private final Supplier<PrivilegeDTO> privilege;

    @Getter
    private final PrivilegeManager privilegeManager;

    /**
     * @param service
     * @param privilege
     * @param privilegeManager
     */
    public PrivilegeOperationContextPageViewModelConfig(DefaultCollectionBaseManager<PrivilegeOperationContextDTO> service,
                                                        Supplier<PrivilegeDTO> privilege,
                                                        PrivilegeManager privilegeManager) {
        super(service);
        this.privilege = privilege;
        this.privilegeManager = privilegeManager;
    }

    @Override
    protected FormViewModelConfig<PrivilegeOperationContextDTO> createFormViewModelConfig(boolean readOnly) {
        return new PrivilegeOperationContextFormViewModelConfig(readOnly,
            privilege,
            privilegeManager);
    }
}
