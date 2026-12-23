package com.ia.core.communication.view.contatomensagem;

import com.ia.core.communication.service.model.contatomensagem.ContatoMensagemUseCase;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseMangerConfig;
import org.springframework.stereotype.Component;

/**
 * Configuração do ContatoMensagemManager.
 * <p>
 * Fornece as dependências necessárias para o manager, incluindo o caso de uso
 * e o gerenciador de autorizações.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see ContatoMensagemManager
 */

@Component
public class ContatoMensagemManagerConfig
  extends DefaultSecuredViewBaseMangerConfig<ContatoMensagemDTO> {

  /**
   * Construtor com dependências.
   *
   * @param useCase              Caso de uso de ContatoMensagem
   * @param authorizationManager Gerenciador de autorizações de segurança
   */
  public ContatoMensagemManagerConfig(ContatoMensagemUseCase useCase,
                                      CoreSecurityAuthorizationManager authorizationManager) {
    super(useCase, authorizationManager);
  }
}
