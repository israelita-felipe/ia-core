package com.ia.core.security.view.privilege;

import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.client.DefaultBaseClient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Collection;

/**
 * Cliente para {@link PrivilegeDTO}
 *
 * @author Israel Araújo
 */

@FeignClient(name = PrivilegeClient.NOME, url = PrivilegeClient.URL)
public interface PrivilegeClient
  extends DefaultBaseClient<PrivilegeDTO> {

  /**
   * Nome do cliente.
   */
  public static final String NOME = "privilege";
  /**
   * URL do cliente.
   */
  public static final String URL = "${feign.host}/api/${api.version}/${feign.url.privilege}";

  @GetMapping("/context/{contextName}/filters")
  Collection<FilterRequestDTO> getContextFilters(@PathVariable String contextName);

  @PostMapping("/context/{contextName}/values")
  Page<?> getContextValues(@PathVariable String contextName, @RequestBody SearchRequestDTO request);

}
