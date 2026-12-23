package com.ia.core.security.service.model.privilege;

import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.usecase.CrudUseCase;
import org.springframework.data.domain.Page;

import java.util.Collection;

/**
 * Interface de Use Case para Privilege.
 *
 * @author Israel Araújo
 */
public interface PrivilegeUseCase
  extends CrudUseCase<PrivilegeDTO> {

  /**
   * @param contextName nome do contexto
   * @return filtros do contexto
   */
  Collection<FilterRequestDTO> getContextFilters(String contextName);

  /**
   * @param contextName nome do contexto
   * @param request     requisição de busca
   * @return página de valores do contexto
   */
  Page<?> getContextValues(String contextName, SearchRequestDTO request);
}
