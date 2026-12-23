package com.ia.core.llm.view.ontologia;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.ontologia.OntologiaUseCase;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link OntologiaUseCase}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see OntologiaUseCase
 * @see OntologiaClient
 */
@Component
public class OntologiaUseCaseFeignAdapter implements OntologiaUseCase, ValidationUseCase<OntologiaDTO> {

  private final OntologiaClient client;

  /**
   * @param client cliente Feign de ontologias
   */
  public OntologiaUseCaseFeignAdapter(OntologiaClient client) {
    this.client = client;
  }

  @Override
  public OntologiaDTO save(OntologiaDTO toSave) {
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
  public OntologiaDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<OntologiaDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Collection<String> validate(OntologiaDTO dto) {
    return client.validate(dto);
  }
}
