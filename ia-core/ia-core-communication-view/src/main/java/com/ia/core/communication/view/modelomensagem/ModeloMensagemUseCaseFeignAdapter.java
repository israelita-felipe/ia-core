package com.ia.core.communication.view.modelomensagem;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.communication.service.model.modelomensagem.ModeloMensagemUseCase;
import java.util.Collection;
import org.springframework.stereotype.Component;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.springframework.data.domain.Page;
import java.util.Map;

/**
 * Adapter de entrada Feign para o {@link ModeloMensagemUseCase}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 * @see ModeloMensagemUseCase
 */
@Component
public class ModeloMensagemUseCaseFeignAdapter implements ModeloMensagemUseCase, ValidationUseCase<ModeloMensagemDTO> {

  private final ModeloMensagemClient client;

  /**
   * @param client cliente Feign
   */
  public ModeloMensagemUseCaseFeignAdapter(ModeloMensagemClient client) {
    this.client = client;
  }

  @Override
  public ModeloMensagemDTO save(ModeloMensagemDTO toSave) {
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
  public ModeloMensagemDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<ModeloMensagemDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public String aplicarTemplate(Long id,Map<String,String>parametros) {
    return client.aplicarTemplate(id, parametros);
  }

  @Override
  public void enviarParaGrupo(Long modeloId,Long grupoId) {
    client.enviarParaGrupo(modeloId, grupoId);
  }

  @Override
  public void enviarParaContato(Long modeloId,Long contatoId) {
    client.enviarParaContato(modeloId, contatoId);
  }

  @Override
  public Collection<String> validate(ModeloMensagemDTO dto) {
    return client.validate(dto);
  }
}
