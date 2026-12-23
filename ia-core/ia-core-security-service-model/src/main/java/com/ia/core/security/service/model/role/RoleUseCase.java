package com.ia.core.security.service.model.role;

import com.ia.core.security.model.role.Role;
import com.ia.core.security.service.model.user.UserRoleDTO;
import com.ia.core.service.usecase.CrudUseCase;

/**
 * Interface de Use Case para Role.
 *
 * @author Israel Araújo
 */
public interface RoleUseCase
  extends CrudUseCase<RoleDTO> {


  /**
   * Lista usuários e suas roles.
   *
   * @param request busca
   * @return página de vínculos
   */
  org.springframework.data.domain.Page<UserRoleDTO> findAllUserRoles(
      com.ia.core.service.dto.request.SearchRequestDTO request);
}
