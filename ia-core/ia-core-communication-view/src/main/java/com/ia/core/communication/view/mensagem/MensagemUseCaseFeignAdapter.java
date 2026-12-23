package com.ia.core.communication.view.mensagem;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.communication.service.model.enviomensagem.dto.EnvioMensagemRequestDTO;
import com.ia.core.communication.service.model.enviomensagem.dto.EnvioMensagemResponseDTO;
import com.ia.core.communication.service.model.mensagem.MensagemUseCase;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link MensagemUseCase}.
 * <p>
 * Implementa a porta de condução na camada de view delegando ao
 * {@link MensagemClient}. Permite que os managers da view dependam do contrato
 * de caso de uso, e não do cliente Feign diretamente.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see MensagemUseCase
 * @see MensagemClient
 */
@Component
public class MensagemUseCaseFeignAdapter implements MensagemUseCase, ValidationUseCase<MensagemDTO> {

  private final MensagemClient client;

  /**
   * @param client cliente Feign de mensagens
   */
  public MensagemUseCaseFeignAdapter(MensagemClient client) {
    this.client = client;
  }

  @Override
  public MensagemDTO save(MensagemDTO toSave) {
    return client.save(toSave);
  }

  @Override
  public void delete(Long id) {
    client.delete(id);
  }

  @Override
  public int count(SearchRequestDTO requestDTO) {
    return client.count(requestDTO);
  }

  @Override
  public MensagemDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<MensagemDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public MensagemDTO enviar(MensagemDTO dto) {
    return client.enviar(dto);
  }

  @Override
  public EnvioMensagemResponseDTO enviarEmMassa(EnvioMensagemRequestDTO request) {
    return client.enviarEmMassa(request);
  }

  @Override
  public String enviarBatch(Long modeloId, Long grupoId) {
    return client.enviarBatch(modeloId, grupoId);
  }

  @Override
  public Collection<String> validate(MensagemDTO dto) {
    return client.validate(dto);
  }
}
