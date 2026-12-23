package com.ia.core.communication.view.mensagem;

import com.ia.core.communication.service.model.mensagem.MensagemUseCase;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseMangerConfig;
import org.springframework.stereotype.Component;

/**
 * Configuração do MensagemManager.
 * <p>
 * Fornece as dependências necessárias para o manager, incluindo o caso de uso
 * e o gerenciador de autorizações.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */

@Component
public class MensagemManagerConfig
  extends DefaultSecuredViewBaseMangerConfig<MensagemDTO> {

  /**
   * @param useCase              caso de uso de mensagens
   * @param authorizationManager gerenciador de autorização
   */
  public MensagemManagerConfig(MensagemUseCase useCase,
                               CoreSecurityAuthorizationManager authorizationManager) {
    super(useCase, authorizationManager);
  }
}
