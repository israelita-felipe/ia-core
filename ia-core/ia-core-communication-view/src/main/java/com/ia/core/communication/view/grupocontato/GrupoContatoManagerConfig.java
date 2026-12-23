package com.ia.core.communication.view.grupocontato;

import com.ia.core.communication.service.model.grupocontato.GrupoContatoUseCase;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseMangerConfig;
import org.springframework.stereotype.Component;

/**
 * Configuração do GrupoContatoManager.
 * <p>
 * Fornece as dependências necessárias para o manager, incluindo o caso de uso
 * e o gerenciador de autorizações.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see GrupoContatoManager
 */

@Component
public class GrupoContatoManagerConfig
  extends DefaultSecuredViewBaseMangerConfig<GrupoContatoDTO> {

  /**
   * Construtor com dependências.
   *
   * @param useCase              Caso de uso de GrupoContato
   * @param authorizationManager Gerenciador de autorizações de segurança
   */
  public GrupoContatoManagerConfig(GrupoContatoUseCase useCase,
                                   CoreSecurityAuthorizationManager authorizationManager) {
    super(useCase, authorizationManager);
  }
}
