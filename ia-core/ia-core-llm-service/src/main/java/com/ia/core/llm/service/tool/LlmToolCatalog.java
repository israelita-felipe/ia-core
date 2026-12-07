package com.ia.core.llm.service.tool;

import com.ia.core.llm.service.model.tool.LlmToolDTO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Catálogo unificado de ferramentas (tools) LLM.
 * <p>
 * Mantém um registro em memória (thread-safe) de todas as ferramentas
 * disponíveis, permitindo busca, registro e remoção dinâmica.
 * <p>
 * Implementa CDU007 (Listar ferramentas disponíveis) e TC008
 * (Listar ferramentas registradas).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Service
public class LlmToolCatalog {

  private static final Logger log = LoggerFactory.getLogger(LlmToolCatalog.class);

  /** Mapa interno de ferramentas registradas, indexado por id. */
  private final Map<String, LlmToolDTO> tools = new ConcurrentHashMap<>();

  /**
   * Retorna todas as ferramentas registradas.
   *
   * @return lista com todas as ferramentas (cópia defensiva)
   */
  public List<LlmToolDTO> getAllTools() {
    return new ArrayList<>(tools.values());
  }

  /**
   * Busca uma ferramenta pelo seu identificador.
   *
   * @param id identificador da ferramenta
   * @return {@link Optional} com a ferramenta, se encontrada
   */
  public Optional<LlmToolDTO> findById(String id) {
    if (id == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(tools.get(id));
  }

  /**
   * Registra uma nova ferramenta no catálogo.
   * <p>
   * Se já existir uma ferramenta com o mesmo id, ela será substituída.
   *
   * @param tool ferramenta a registrar
   */
  public void registerTool(LlmToolDTO tool) {
    if (tool == null || tool.getId() == null) {
      log.warn("Tentativa de registrar ferramenta nula ou sem id");
      return;
    }
    tools.put(tool.getId(), tool);
    log.debug("Ferramenta registrada: {}", tool.getId());
  }

  /**
   * Remove uma ferramenta do catálogo pelo seu identificador.
   *
   * @param id identificador da ferramenta a remover
   */
  public void unregisterTool(String id) {
    if (id == null) {
      return;
    }
    LlmToolDTO removed = tools.remove(id);
    if (removed != null) {
      log.debug("Ferramenta removida: {}", id);
    }
  }

  /**
   * Busca ferramentas pelo seu tipo.
   *
   * @param tipo tipo da ferramenta (ex: "function", "mcp", "builtin", "skill")
   * @return lista de ferramentas do tipo informado
   */
  public List<LlmToolDTO> findByType(String tipo) {
    if (tipo == null) {
      return new ArrayList<>();
    }
    List<LlmToolDTO> result = new ArrayList<>();
    for (LlmToolDTO tool : tools.values()) {
      if (tipo.equals(tool.getTipo())) {
        result.add(tool);
      }
    }
    return result;
  }
}
