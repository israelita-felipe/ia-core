package com.ia.core.llm.service.model.chat;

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
 * DTO para invocação de uma tool pelo agente LLM.
 * <p>
 * Contém o nome da tool a ser invocada e os argumentos passados para
 * sua execução.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmChatRequestDTO
 * @see LlmToolDTO
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ToolInvocationDTO implements DTO<Serializable> {

    /** Serial UID */
    private static final long serialVersionUID = 149201234567891237L;

    /**
     * Nome da tool a ser invocada.
     */
    @NotBlank(message = "llm.tool.validation.nome.required")
    @Size(min = 1, max = 100, message = "llm.tool.validation.nome.size")
    private String nome;

    /**
     * Argumentos de entrada para a invocação da tool.
     */
    private Map<String, Object> argumentos;

    /**
     * Cria uma cópia superficial (clone) deste DTO.
     *
     * @return nova instância com os mesmos valores
     */
    @Override
    public ToolInvocationDTO cloneObject() {
        return toBuilder().build();
    }

    /**
     * Retorna uma representação em string deste objeto.
     *
     * @return string contendo o nome da tool
     */
    @Override
    public String toString() {
        return String.format("ToolInvocationDTO{nome=%s}", nome);
    }

    /**
     * Constantes de nomes de campos para referência type-safe.
     */
    @SuppressWarnings("javadoc")
    public static class CAMPOS {
        public static final String NOME = "nome";
        public static final String ARGUMENTOS = "argumentos";

        /**
         * Retorna todos os nomes de campos deste DTO.
         *
         * @return conjunto imutável com os nomes dos campos
         */
        public static Set<String> values() {
            return Collections.unmodifiableSet(Set.of(NOME, ARGUMENTOS));
        }
    }
}
