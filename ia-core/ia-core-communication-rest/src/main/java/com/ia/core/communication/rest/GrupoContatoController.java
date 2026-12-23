package com.ia.core.communication.rest;

import com.ia.core.communication.model.contato.GrupoContato;

import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.rest.control.DefaultBaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ia.core.communication.service.model.grupocontato.GrupoContatoUseCase;

/**
 * REST Controller para operações de grupos de contatos.
 *
 * @author Israel Araújo
 */
@Tag(name = "GrupoContato",
     description = "Gerenciamento de grupos de contatos")
@RestController
@RequestMapping("/api/${api.version}/grupo/contato")
public class GrupoContatoController
  extends DefaultBaseController<GrupoContato, GrupoContatoDTO> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(GrupoContatoController.class);


  public GrupoContatoController(GrupoContatoUseCase grupoContatoService) {
    super(grupoContatoService);
  }
}
