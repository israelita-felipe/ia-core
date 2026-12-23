package com.ia.core.llm.view.dialogo;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.llm.service.model.dialogo.DialogoRequestDTO;
import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.llm.service.model.dialogo.DialogoUseCase;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link DialogoUseCase}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see DialogoUseCase
 * @see DialogoClient
 */
@Component
public class DialogoUseCaseFeignAdapter implements DialogoUseCase, ValidationUseCase<DialogoResponseDTO> {

  private final DialogoClient client;

  /**
   * @param client cliente Feign de diálogo
   */
  public DialogoUseCaseFeignAdapter(DialogoClient client) {
    this.client = client;
  }

  @Override
  public DialogoResponseDTO dialogar(DialogoRequestDTO request) {
    return client.dialogar(request);
  }

  @Override
  public DialogoResponseDTO save(DialogoResponseDTO toSave) {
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
  public DialogoResponseDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<DialogoResponseDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Collection<String> validate(DialogoResponseDTO dto) {
    return client.validate(dto);
  }
}
