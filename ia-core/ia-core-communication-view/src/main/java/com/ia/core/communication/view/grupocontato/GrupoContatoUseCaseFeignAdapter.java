package com.ia.core.communication.view.grupocontato;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.service.model.grupocontato.GrupoContatoUseCase;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link GrupoContatoUseCase}.
 * <p>
 * Implementa a porta de conducao na camada de view delegando ao
 * {@link GrupoContatoClient}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 * @see GrupoContatoUseCase
 */
@Component
public class GrupoContatoUseCaseFeignAdapter implements GrupoContatoUseCase, ValidationUseCase<GrupoContatoDTO> {

  private final GrupoContatoClient client;

  /**
   * @param client cliente Feign
   */
  public GrupoContatoUseCaseFeignAdapter(GrupoContatoClient client) {
    this.client = client;
  }

  @Override
  public GrupoContatoDTO save(GrupoContatoDTO toSave) {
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
  public GrupoContatoDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<GrupoContatoDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Collection<String> validate(GrupoContatoDTO dto) {
    return client.validate(dto);
  }
}
