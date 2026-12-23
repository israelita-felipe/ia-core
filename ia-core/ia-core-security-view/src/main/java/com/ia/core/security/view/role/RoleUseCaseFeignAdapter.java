package com.ia.core.security.view.role;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.security.service.model.role.RoleDTO;
import com.ia.core.security.service.model.role.RoleUseCase;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link RoleUseCase}.
 * <p>
 * Implementa a porta de conducao na camada de view delegando ao
 * {@link RoleClient}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 * @see RoleUseCase
 */
@Component
public class RoleUseCaseFeignAdapter implements RoleUseCase, ValidationUseCase<RoleDTO> {

  private final RoleClient client;

  /**
   * @param client cliente Feign
   */
  public RoleUseCaseFeignAdapter(RoleClient client) {
    this.client = client;
  }

  @Override
  public RoleDTO save(RoleDTO toSave) {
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
  public RoleDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<RoleDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public org.springframework.data.domain.Page<com.ia.core.security.service.model.user.UserRoleDTO>
      findAllUserRoles(SearchRequestDTO request) {
    return client.findAllUserRoles(request);
  }

  @Override
  public Collection<String> validate(RoleDTO dto) {
    return client.validate(dto);
  }
}
