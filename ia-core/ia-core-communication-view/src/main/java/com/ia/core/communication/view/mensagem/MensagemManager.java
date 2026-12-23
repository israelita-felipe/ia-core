package com.ia.core.communication.view.mensagem;

import com.ia.core.communication.service.model.enviomensagem.dto.EnvioMensagemRequestDTO;
import com.ia.core.communication.service.model.enviomensagem.dto.EnvioMensagemResponseDTO;
import com.ia.core.communication.service.model.mensagem.MensagemUseCase;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.mensagem.dto.MensagemTranslator;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseManager;
import org.springframework.stereotype.Service;

/**
 * Manager para operações de Mensagens.
 * <p>
 * Implementa o caso de uso para gerenciamento de mensagens na camada de
 * visualização. Atua como proxy para as operações do serviço, delegando
 * chamadas ao cliente Feign.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */

@Service
public class MensagemManager
  extends DefaultSecuredViewBaseManager<MensagemDTO> {

  /**
   * Construtor com configuração.
   *
   * @param config configuração do manager
   */
  public MensagemManager(MensagemManagerConfig config) {
    super(config);
  }

  @Override
  public MensagemManagerConfig getConfig() {
    return (MensagemManagerConfig) super.getConfig();
  }

  @Override
  public MensagemUseCase getUseCase() {
    return (MensagemUseCase) super.getUseCase();
  }

  @Override
  public String getFunctionalityTypeName() {
    return MensagemTranslator.MENSAGEM;
  }

  public MensagemDTO enviar(MensagemDTO dto) {
    return getUseCase().enviar(dto);
  }

  public EnvioMensagemResponseDTO enviarEmMassa(EnvioMensagemRequestDTO request) {
    return getUseCase().enviarEmMassa(request);
  }

  public String enviarBatch(Long modeloId, Long grupoId) {
    return getUseCase().enviarBatch(modeloId, grupoId);
  }

}
