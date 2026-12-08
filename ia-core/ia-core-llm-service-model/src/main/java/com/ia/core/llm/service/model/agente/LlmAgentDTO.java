package com.ia.core.llm.service.model.agente;

import com.ia.core.llm.service.model.skill.SkillDTO;
import com.ia.core.llm.service.model.tool.LlmToolDTO;
import com.ia.core.service.dto.DTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * DTO para transferência de dados de Agente LLM simplificado.
 * <p>
 * Representa um agente para orquestração de ferramentas e skills,
 * contendo identificador, nome, instruções, modelo e status de ativação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see SkillDTO
 * @see LlmToolDTO
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class LlmAgentDTO implements DTO<Serializable> {

    /** Serial UID */
    private static final long serialVersionUID = 249201234567891238L;

    /**
     * Identificador único do agente no banco de dados.
     */
    private Long id;

    /**
     * Nome apresentável do agente na UI.
     */
    @NotBlank(message = "llm.agent.validation.nome.required")
    @Size(min = 2, max = 200, message = "llm.agent.validation.nome.size")
    private String nome;

    /**
     * Instruções do sistema (prompt system) para o agente.
     */
    @NotBlank(message = "llm.agent.validation.instrucoes.required")
    private String instrucoes;

    /**
     * Modelo LLM preferido para este agente.
     */
    @NotBlank(message = "llm.agent.validation.modelo.required")
    @Size(min = 1, max = 100, message = "llm.agent.validation.modelo.size")
    private String modelo;

    /**
     * Indica se o agente está ativo e disponível para uso.
     */
    @NotNull(message = "llm.agent.validation.ativo.required")
    private Boolean ativo;

    /**
     * Lista de ferramentas que o agente pode usar.
     */
    private List<LlmToolDTO> ferramentas;

    /**
     * Lista de skills especializadas que o agente pode ter.
     */
    private List<SkillDTO> skills;

    /**
     * Cria uma cópia superficial (clone) deste DTO.
     *
     * @return nova instância com os mesmos valores
     */
    @Override
    public LlmAgentDTO cloneObject() {
        return toBuilder().build();
    }

    /**
     * Retorna uma representação em string deste objeto.
     *
     * @return string contendo o nome e modelo do agente
     */
    @Override
    public String toString() {
        return String.format("LlmAgentDTO{nome=%s, modelo=%s, ativo=%s}",
            nome, modelo, ativo);
    }

    /**
     * Constantes de nomes de campos para referência type-safe.
     */
    @SuppressWarnings("javadoc")
    public static class CAMPOS {
        public static final String ID = "id";
        public static final String NOME = "nome";
        public static final String INSTRUCOES = "instrucoes";
        public static final String MODELO = "modelo";
        public static final String ATIVO = "ativo";
        public static final String FERRAMENTAS = "ferramentas";
        public static final String SKILLS = "skills";

        /**
         * Retorna todos os nomes de campos deste DTO.
         *
         * @return conjunto imutável com os nomes dos campos
         */
        public static Set<String> values() {
            return Collections.unmodifiableSet(Set.of(
                ID, NOME, INSTRUCOES, MODELO, ATIVO, FERRAMENTAS, SKILLS
            ));
        }
    }
}
