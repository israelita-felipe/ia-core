package com.ia.core.llm.view.ontologia.page;

import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.view.ontologia.OntologiaManager;
import com.ia.core.llm.view.ontologia.form.OntologiaFormViewModelConfig;
import com.ia.core.security.view.log.operation.LogOperationManager;
import com.ia.core.security.view.log.operation.page.EntityPageViewModelConfig;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.vaadin.flow.spring.annotation.UIScope;
import org.springframework.stereotype.Component;

/**
 * Configuração do {@link OntologiaPageViewModel}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@UIScope
@Component
public class OntologiaPageViewModelConfig extends EntityPageViewModelConfig<OntologiaDTO> {

  public OntologiaPageViewModelConfig(OntologiaManager service, LogOperationManager logOperationService) {
    super(service, logOperationService);
  }

  @Override
  protected FormViewModelConfig<OntologiaDTO> createFormViewModelConfig(boolean readOnly) {
    return new OntologiaFormViewModelConfig(readOnly, (OntologiaManager) getService());
  }
}
