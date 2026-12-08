package com.ia.core.llm.service.model.tool;

import com.ia.core.service.dto.DTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * DTO para transferência de dados de uma ferramenta (tool) LLM.
 * <p>
 * Representa uma tool executável que pode ser disponibilizada a um agente
 * LLM, contendo identificador, nome, descrição, tipo e parâmetros.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmAgentDTO
 * @see ToolInvocationDTO
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class LlmToolDTO implements DTO<Serializable> {

    /** Serial UID */
    private static final long serialVersionUID = 349201234567891239L;

    /**
     * Identificador único da tool.
     */
    @NotBlank(message = "llm.tool.validation.id.required")
    @Size(min = 1, max = 100, message = "llm.tool.validation.id.size")
    private String id;

    /**
     * Nome apresentável da tool.
     */
    @NotBlank(message = "llm.tool.validation.nome.required")
    @Size(min = 1, max = 200, message = "llm.tool.validation.nome.size")
    private String nome;

    /**
     * Descrição do propósito e comportamento da tool.
     */
    @Size(max = 1000, message = "llm.tool.validation.descricao.size")
    private String descricao;

    /**
     * Tipo da tool (ex: "function", "mcp", "builtin", "skill").
     */
    @NotBlank(message = "llm.tool.validation.tipo.required")
    @Size(min = 1, max = 50, message = "llm.tool.validation.tipo.size")
    private String tipo;

    /**
     * Parâmetros de configuração ou entrada da tool.
     */
    private Map<String, Object> parametros;

    /**
     * Cria uma cópia superficial (clone) deste DTO.
     *
     * @return nova instância com os mesmos valores
     */
    @Override
    public LlmToolDTO cloneObject() {
        return toBuilder().build();
    }

    /**
     * Retorna uma representação em string deste objeto.
     *
     * @return string contendo o id e nome da tool
     */
    @Override
    public String toString() {
        return String.format("LlmToolDTO{id=%s, nome=%s, tipo=%s}", id, nome, tipo);
    }

    /**
     * Constantes de nomes de campos para referência type-safe.
     */
    @SuppressWarnings("javadoc")
    public static class CAMPOS {
        public static final String ID = "id";
        public static final String NOME = "nome";
        public static final String DESCRICAO = "descricao";
        public static final String TIPO = "tipo";
        public static final String PARAMETROS = "parametros";

        /**
         * Retorna todos os nomes de campos deste DTO.
         *
         * @return conjunto imutável com os nomes dos campos
         */
        public static Set<String> values() {
            return Collections.unmodifiableSet(Set.of(ID, NOME, DESCRICAO, TIPO, PARAMETROS));
        }
    }
}
