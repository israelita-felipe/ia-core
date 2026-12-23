package com.ia.core.llm.view.agente.session;

import com.ia.core.llm.service.model.session.AgentConfirmationDTO;
import com.ia.core.llm.service.model.session.AgentSessionRequestDTO;
import com.ia.core.llm.service.model.session.AgentSessionResponseDTO;
import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * Cliente Feign da API de sessões do agente.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@FeignClient(name = AgentSessionClient.NOME, url = AgentSessionClient.URL)
public interface AgentSessionClient {

  String NOME = "agent-session";
  String URL = "${feign.host}/api/${api.version}/${feign.url.agent-session}";

  @PostMapping("/run")
  @Resilient(ResilienceProfile.LLM_SERVICE)
  AgentSessionResponseDTO run(@RequestBody @Valid AgentSessionRequestDTO request);

  @PostMapping("/confirm")
  @Resilient(ResilienceProfile.LLM_SERVICE)
  AgentSessionResponseDTO confirm(@RequestBody @Valid AgentConfirmationDTO confirmation);
}
