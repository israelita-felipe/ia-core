package com.ia.core.llm.view.dialogo;

import com.ia.core.llm.service.model.dialogo.DialogoRequestDTO;
import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.view.client.DefaultBaseClient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Cliente Feign do fluxo de diálogo LLM.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see DialogoManager
 */
@FeignClient(name = DialogoClient.NOME, url = DialogoClient.URL)
public interface DialogoClient extends DefaultBaseClient<DialogoResponseDTO> {

  /**
   * Nome do cliente Feign.
   */
  String NOME = "dialogo";

  /**
   * URL base da API de diálogo.
   */
  String URL = "${feign.host}/api/${api.version}";

  /**
   * Executa um turno de diálogo.
   *
   * @param request requisição do diálogo
   * @return resposta do diálogo
   */
  @PostMapping("/llm/dialogo")
  DialogoResponseDTO dialogar(@RequestBody DialogoRequestDTO request);
}
