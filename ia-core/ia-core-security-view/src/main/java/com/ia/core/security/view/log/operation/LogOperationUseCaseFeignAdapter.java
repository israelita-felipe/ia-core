package com.ia.core.security.view.log.operation;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.security.service.model.log.operation.LogOperationUseCase;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link LogOperationUseCase}.
 * <p>
 * Implementa a porta de condução na camada de view delegando ao
 * {@link LogOperationClient}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LogOperationUseCase
 * @see LogOperationClient
 */
@Component
public class LogOperationUseCaseFeignAdapter implements LogOperationUseCase, ValidationUseCase<LogOperationDTO> {

  private final LogOperationClient client;

  /**
   * @param client cliente Feign de logs de operação
   */
  public LogOperationUseCaseFeignAdapter(LogOperationClient client) {
    this.client = client;
  }

  @Override
  public LogOperationDTO save(LogOperationDTO toSave) {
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
  public LogOperationDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<LogOperationDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Collection<String> validate(LogOperationDTO dto) {
    return client.validate(dto);
  }
}
