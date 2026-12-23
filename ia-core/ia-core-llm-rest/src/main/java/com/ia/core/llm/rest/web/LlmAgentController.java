package com.ia.core.llm.rest.web;

import com.ia.core.llm.service.agente.LlmAgentService;
import com.ia.core.llm.service.model.agente.LlmAgentDTO;
import com.ia.core.llm.service.model.tool.LlmToolDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.skill.SkillDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller REST unificado de agentes LLM.
 * <p>
 * Expõe endpoints consolidados para criação, listagem, execução,
 * confirmação de execução pendente e listagem de ferramentas de agentes.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/llm/agentes")
@Tag(name = "LlmAgent", description = "Gerenciamento unificado de agentes LLM")
@RequiredArgsConstructor
public class LlmAgentController {

    private final LlmAgentService llmAgentService;

    /**
     * Cria um novo agente LLM.
     *
     * @param dto dados do agente a ser criado
     * @return agente persistido
     */
    @PostMapping
    public ResponseEntity<LlmAgentDTO> criar(@RequestBody LlmAgentDTO dto) {
        List<Long> skillIds = dto.getSkills() == null ? null
            : dto.getSkills().stream()
                .map(SkillDTO::getId)
                .collect(Collectors.toList());

        LlmAgentDTO created = llmAgentService.createAgente(
            dto.getNome(),
            dto.getInstrucoes(),
            dto.getModelo(),
            dto.getAtivo(),
            skillIds);

        return ResponseEntity.ok(created);
    }

    /**
     * Lista todos os agentes ativos.
     *
     * @return lista de agentes ativos
     */
    @GetMapping
    public ResponseEntity<List<LlmAgentDTO>> listarAtivos() {
        return ResponseEntity.ok(llmAgentService.listAtivos());
    }

    /**
     * Executa um agente sobre uma mensagem de usuário.
     *
     * @param id       identificador do agente
     * @param body     mapa contendo {@code mensagem} e opcionalmente {@code sessionId}
     * @return resposta do agente
     */
    @PostMapping("/{id}/executar")
    public ResponseEntity<LlmChatResponseDTO> executar(
        @PathVariable Long id,
        @RequestBody(required = false) Map<String, String> body) {

        String mensagem = body != null ? body.get("mensagem") : null;
        String sessionId = body != null ? body.get("sessionId") : null;

        LlmChatResponseDTO response = llmAgentService.run(id, mensagem, sessionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Confirma (ou cancela) uma execução pendente de operação crítica.
     *
     * @param id       identificador do agente
     * @param body     mapa contendo {@code sessionId} e {@code confirmado}
     * @return resposta do agente
     */
    @PostMapping("/{id}/confirmar")
    public ResponseEntity<LlmChatResponseDTO> confirmar(
        @PathVariable Long id,
        @RequestBody Map<String, Object> body) {

        String sessionId = body.get("sessionId") != null
            ? body.get("sessionId").toString() : null;
        Boolean confirmado = body.get("confirmado") instanceof Boolean
            ? (Boolean) body.get("confirmado")
            : Boolean.valueOf(String.valueOf(body.get("confirmado")));

        LlmChatResponseDTO response = llmAgentService.confirm(id, sessionId, confirmado);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista as ferramentas associadas a um agente.
     *
     * @param id identificador do agente
     * @return lista de ferramentas do agente
     */
    @GetMapping("/{id}/ferramentas")
    public ResponseEntity<List<LlmToolDTO>> listarFerramentas(@PathVariable Long id) {
        return llmAgentService.findById(id)
            .map(dto -> ResponseEntity.ok(
                dto.getFerramentas() == null ? List.<LlmToolDTO>of() : dto.getFerramentas()))
            .orElse(ResponseEntity.notFound().build());
    }
}
