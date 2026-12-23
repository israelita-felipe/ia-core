package com.ia.core.communication.service.model.grupocontato;

import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.service.usecase.CrudUseCase;
import com.ia.core.communication.model.contato.GrupoContato;

/**
 * Interface de Use Case para GrupoContato.
 * <p>
 * Define as operações específicas do domínio de grupos de contatos conforme
 * definido no caso de uso Manter-GrupoContato.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface GrupoContatoUseCase
  extends CrudUseCase<GrupoContatoDTO> {

}
