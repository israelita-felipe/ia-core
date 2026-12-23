package com.ia.core.llm.view.validacao;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.llm.service.model.ontologia.ResultadoValidacaoDTO;
import com.ia.core.llm.service.model.ontologia.ValidacaoUseCase;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link ValidacaoUseCase}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see ValidacaoUseCase
 * @see ValidacaoClient
 */
@Component
public class ValidacaoUseCaseFeignAdapter implements ValidacaoUseCase, ValidationUseCase<ResultadoValidacaoDTO> {

  private final ValidacaoClient client;

  /**
   * @param client cliente Feign de validação
   */
  public ValidacaoUseCaseFeignAdapter(ValidacaoClient client) {
    this.client = client;
  }

  @Override
  public ResultadoValidacaoDTO save(ResultadoValidacaoDTO toSave) {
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
  public ResultadoValidacaoDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<ResultadoValidacaoDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Collection<String> validate(ResultadoValidacaoDTO dto) {
    return client.validate(dto);
  }
}
