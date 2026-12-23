package com.ia.core.communication.view.contatomensagem;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.contatomensagem.ContatoMensagemUseCase;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link ContatoMensagemUseCase}.
 * <p>
 * Implementa a porta de conducao na camada de view delegando ao
 * {@link ContatoMensagemClient}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 * @see ContatoMensagemUseCase
 */
@Component
public class ContatoMensagemUseCaseFeignAdapter implements ContatoMensagemUseCase, ValidationUseCase<ContatoMensagemDTO> {

  private final ContatoMensagemClient client;

  /**
   * @param client cliente Feign
   */
  public ContatoMensagemUseCaseFeignAdapter(ContatoMensagemClient client) {
    this.client = client;
  }

  @Override
  public ContatoMensagemDTO save(ContatoMensagemDTO toSave) {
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
  public ContatoMensagemDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<ContatoMensagemDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Collection<String> validate(ContatoMensagemDTO dto) {
    return client.validate(dto);
  }
}
