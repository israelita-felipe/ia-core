package com.ia.core.security.view.user;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserUseCase;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import com.ia.core.security.service.model.user.UserPasswordChangeDTO;
import com.ia.core.security.service.model.user.UserPasswordResetDTO;

/**
 * Adapter de entrada Feign para o {@link UserUseCase}.
 * <p>
 * Implementa a porta de condução na camada de view delegando ao
 * {@link UserClient}, para que os managers dependam do contrato de caso de uso.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see UserUseCase
 * @see UserClient
 */
@Component
public class UserUseCaseFeignAdapter implements UserUseCase, ValidationUseCase<UserDTO> {

  private final UserClient client;

  /**
   * @param client cliente Feign de usuários
   */
  public UserUseCaseFeignAdapter(UserClient client) {
    this.client = client;
  }

  @Override
  public UserDTO save(UserDTO toSave) {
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
  public UserDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<UserDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public void changePassword(UserPasswordChangeDTO change) {
    client.changePassword(change);
  }

  @Override
  public void resetPassword(UserPasswordResetDTO reset) {
    client.resetPassword(reset);
  }

  @Override
  public Collection<String> validate(UserDTO dto) {
    return client.validate(dto);
  }
}
