package com.ia.core.communication.service.grupocontato;

import com.ia.core.communication.model.contato.GrupoContato;
import com.ia.core.communication.service.model.grupocontato.GrupoContatoUseCase;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoTranslator;
import com.ia.core.security.service.CrudSecuredBaseService;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

/**
 * Serviço para gerenciamento de grupos de contatos.
 *
 * @author Israel Araújo
 */
@Service
@Slf4j
public class GrupoContatoService
  extends CrudSecuredBaseService<GrupoContato, GrupoContatoDTO>
  implements GrupoContatoUseCase {


  public GrupoContatoService(GrupoContatoServiceConfig config) {
    super(config);
  }

  @Override
  public String getFunctionalityTypeName() {
    return GrupoContatoTranslator.GRUPO_CONTATO;
  }
}
