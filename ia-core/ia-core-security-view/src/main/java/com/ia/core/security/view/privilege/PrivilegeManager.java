package com.ia.core.security.view.privilege;

import com.ia.core.model.filter.FieldType;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeUseCase;
import com.ia.core.security.service.model.privilege.PrivilegeTranslator;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseManager;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
 * Serviço para {@link PrivilegeDTO}
 *
 * @author Israel Araújo
 */

@Service
public class PrivilegeManager
  extends DefaultSecuredViewBaseManager<PrivilegeDTO> {

  /**
   * @param client               cliente de comunicação
   * @param authorizationManager gerente de autorização
   */
  public PrivilegeManager(PrivilegeManagerConfig config) {
    super(config);
  }

  /**
   * @param name Nome do privilégio
   * @return <code>true</code> se o mesmo existir
   */
  public boolean existsByName(String name) {
    SearchRequestDTO searchRequest = PrivilegeDTO.getSearchRequest();
    searchRequest.getFilters()
        .add(FilterRequestDTO.builder().fieldType(FieldType.STRING)
            .key("name").operator(OperatorDTO.EQUAL).value(name).build());
    return count(searchRequest) > 0;
  }

  /**
   * @param contextName nome do contexto
   * @return filtros do contexto
   */
  public Collection<FilterRequestDTO> getContextFilters(String contextName) {
    return getUseCase().getContextFilters(contextName);
  }

  /**
   * @param contextName nome do contexto
   * @param request     requisição de busca
   * @return página de valores do contexto
   */
  public Page<?> getContextValues(String contextName, SearchRequestDTO request) {
    return getUseCase().getContextValues(contextName, request);
  }

  @Override
  public String getFunctionalityTypeName() {
    return PrivilegeTranslator.PRIVILEGE;
  }

  /**
   * @return caso de uso de privilégios
   */
  @Override
  public PrivilegeUseCase getUseCase() {
    return (PrivilegeUseCase) super.getUseCase();
  }

}
