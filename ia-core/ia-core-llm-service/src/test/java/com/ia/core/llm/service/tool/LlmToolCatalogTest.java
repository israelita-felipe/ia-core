package com.ia.core.llm.service.tool;

import com.ia.core.llm.service.model.tool.LlmToolDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class LlmToolCatalogTest {

    private LlmToolCatalog catalog;

    @BeforeEach
    void setUp() {
        catalog = new LlmToolCatalog();
    }

    private LlmToolDTO tool(String id, String tipo) {
        LlmToolDTO t = new LlmToolDTO();
        t.setId(id);
        t.setTipo(tipo);
        return t;
    }

    @Test
    @DisplayName("getAllTools retorna lista vazia inicialmente")
    void getAllTools_empty() {
        assertThat(catalog.getAllTools()).isEmpty();
    }

    @Test
    @DisplayName("registerTool adiciona ferramenta")
    void registerTool_adds() {
        catalog.registerTool(tool("t1", "function"));
        assertThat(catalog.getAllTools()).hasSize(1);
        assertThat(catalog.findById("t1")).isPresent();
    }

    @Test
    @DisplayName("registerTool com null é ignorado")
    void registerTool_nullIgnored() {
        catalog.registerTool(null);
        assertThat(catalog.getAllTools()).isEmpty();
    }

    @Test
    @DisplayName("registerTool com id nulo é ignorado")
    void registerTool_idNuloIgnorado() {
        catalog.registerTool(tool(null, "function"));
        assertThat(catalog.getAllTools()).isEmpty();
    }

    @Test
    @DisplayName("findById retorna empty para null")
    void findById_null() {
        assertThat(catalog.findById(null)).isEqualTo(Optional.empty());
    }

    @Test
    @DisplayName("findById retorna empty para id não existente")
    void findById_naoExistente() {
        assertThat(catalog.findById("inexistente")).isEqualTo(Optional.empty());
    }

    @Test
    @DisplayName("unregisterTool remove ferramenta")
    void unregisterTool_removes() {
        catalog.registerTool(tool("t1", "function"));
        catalog.unregisterTool("t1");
        assertThat(catalog.findById("t1")).isEmpty();
    }

    @Test
    @DisplayName("unregisterTool com null não falha")
    void unregisterTool_null() {
        catalog.unregisterTool(null);
        assertThat(catalog.getAllTools()).isEmpty();
    }

    @Test
    @DisplayName("findByType filtra por tipo")
    void findByType_filters() {
        catalog.registerTool(tool("a", "function"));
        catalog.registerTool(tool("b", "mcp"));
        List<LlmToolDTO> result = catalog.findByType("function");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo("a");
    }

    @Test
    @DisplayName("findByType com null retorna lista vazia")
    void findByType_null() {
        assertThat(catalog.findByType(null)).isEmpty();
    }

    @Test
    @DisplayName("registerTool substitui existente com mesmo id")
    void registerTool_replace() {
        catalog.registerTool(tool("t1", "function"));
        LlmToolDTO t2 = tool("t1", "mcp");
        catalog.registerTool(t2);
        assertThat(catalog.getAllTools()).hasSize(1);
        assertThat(catalog.findById("t1").get().getTipo()).isEqualTo("mcp");
    }

    @Test
    @DisplayName("registerTool múltiplas ferramentas")
    void registerTool_multiplas() {
        catalog.registerTool(tool("t1", "function"));
        catalog.registerTool(tool("t2", "mcp"));
        catalog.registerTool(tool("t3", "function"));
        assertThat(catalog.getAllTools()).hasSize(3);
        assertThat(catalog.findByType("function")).hasSize(2);
    }
}
