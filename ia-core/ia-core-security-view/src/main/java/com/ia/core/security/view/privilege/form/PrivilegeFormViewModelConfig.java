package com.ia.core.security.view.privilege.form;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;


/**
 * Classe de configuração para privilege form view model.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a PrivilegeFormViewModelConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public class PrivilegeFormViewModelConfig
    extends FormViewModelConfig<PrivilegeDTO> {


    public PrivilegeFormViewModelConfig(boolean readOnly) {
        super(readOnly);
    }
}
