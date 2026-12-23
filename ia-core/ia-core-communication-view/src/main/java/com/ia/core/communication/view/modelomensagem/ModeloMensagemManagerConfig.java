package com.ia.core.communication.view.modelomensagem;

import com.ia.core.communication.service.model.modelomensagem.ModeloMensagemUseCase;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemDTO;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseMangerConfig;
import org.springframework.stereotype.Component;

/**
 * Configuração do ModeloMensagemManager.
 * <p>
 * Fornece as dependências necessárias para o manager, incluindo o caso de uso
 * e o gerenciador de autorizações.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see ModeloMensagemManager
 */

@Component
public class ModeloMensagemManagerConfig
  extends DefaultSecuredViewBaseMangerConfig<ModeloMensagemDTO> {

  /**
   * Construtor com dependências.
   *
   * @param useCase              Caso de uso de ModeloMensagem
   * @param authorizationManager Gerenciador de autorizações de segurança
   */
  public ModeloMensagemManagerConfig(ModeloMensagemUseCase useCase,
                                     CoreSecurityAuthorizationManager authorizationManager) {
    super(useCase, authorizationManager);
  }
}
