package com.ia.core.security.view.privilege;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeUseCase;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.Collection;

/**
 * Adapter de entrada Feign para o {@link PrivilegeUseCase}.
 * <p>
 * Implementa a porta de conducao na camada de view delegando ao
 * {@link PrivilegeClient}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 * @see PrivilegeUseCase
 */
@Component
public class PrivilegeUseCaseFeignAdapter implements PrivilegeUseCase, ValidationUseCase<PrivilegeDTO> {

  private final PrivilegeClient client;

  /**
   * @param client cliente Feign
   */
  public PrivilegeUseCaseFeignAdapter(PrivilegeClient client) {
    this.client = client;
  }

  @Override
  public PrivilegeDTO save(PrivilegeDTO toSave) {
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
  public PrivilegeDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<PrivilegeDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Collection<FilterRequestDTO> getContextFilters(String contextName) {
    return client.getContextFilters(contextName);
  }

  @Override
  public Page<?> getContextValues(String contextName, SearchRequestDTO request) {
    return client.getContextValues(contextName, request);
  }

  @Override
  public Collection<String> validate(PrivilegeDTO dto) {
    return client.validate(dto);
  }
}
