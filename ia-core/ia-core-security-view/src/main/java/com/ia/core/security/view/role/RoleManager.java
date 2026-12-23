package com.ia.core.security.view.role;

import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.service.model.role.RoleDTO;
import com.ia.core.security.service.model.role.RoleUseCase;
import com.ia.core.security.service.model.role.RoleTranslator;
import com.ia.core.security.service.model.user.UserRoleDTO;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseManager;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.manager.ListBaseManager;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;


/**
 * Serviço para {@link RoleDTO}
 *
 * @author Israel Araújo
 */

@Service
public class RoleManager
  extends DefaultSecuredViewBaseManager<RoleDTO> {

  /**
   * @param client               cliente de comunicação
   * @param authorizationManager gestor de autorizações
   */
  public RoleManager(RoleManagerConfig config) {
    super(config);
  }

  /**
   * Busca os elementos.
   *
   * @param request {@link SearchRequest}
   * @return Page do tipo {@link DTO}.
   * @see ListBaseManager#findAll(SearchRequestDTO)
   */

  public Page<UserRoleDTO> findAllUserRoles(SearchRequestDTO request) {
    if (request == null) {
      request = SearchRequestDTO.builder().build();
    }
    return getUseCase().findAllUserRoles(request);
  }

  @Override
  public RoleUseCase getUseCase() {
    return (RoleUseCase) super.getUseCase();
  }

  @Override
  public String getFunctionalityTypeName() {
    return RoleTranslator.ROLE;
  }
}
