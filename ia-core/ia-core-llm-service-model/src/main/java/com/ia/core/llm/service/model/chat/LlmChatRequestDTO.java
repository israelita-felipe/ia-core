package com.ia.core.llm.service.model.chat;

import com.ia.core.llm.service.model.tool.LlmToolDTO;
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
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * DTO de requisição de chat LLM.
 * <p>
 * Contém a mensagem do usuário, identificadores de sessão e agente,
 * template opcional, parâmetros, sobrescrita de system prompt e
 * listas de ferramentas e skills para invocação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmChatResponseDTO
 * @see LlmToolDTO
 * @see ToolInvocationDTO
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class LlmChatRequestDTO implements DTO<Serializable> {

    /** Serial UID */
    private static final long serialVersionUID = 849201234567891235L;

    /**
     * Texto da mensagem do usuário.
     */
    @NotBlank(message = "llm.chat.validation.texto.required")
    @Size(min = 1, max = 10000, message = "llm.chat.validation.texto.size")
    private String texto;

    /**
     * Identificador da sessão à qual a mensagem pertence.
     */
    @Size(max = 100, message = "llm.chat.validation.sessionId.size")
    private String sessionId;

    /**
     * Identificador do agente responsável pelo atendimento.
     */
    private Long agenteId;

    /**
     * Identificador do template de prompt a ser usado.
     */
    @Size(max = 100, message = "llm.chat.validation.templateId.size")
    private String templateId;

    /**
     * Parâmetros adicionais para geração (temperatura, topP, etc.).
     */
    private Map<String, Object> parametros;

    /**
     * Sobrescrita do system prompt para esta requisição.
     */
    private String systemPromptOverride;

    /**
     * Lista de tools disponíveis para o agente nesta requisição.
     */
    private List<LlmToolDTO> skills;

    /**
     * Lista de invocações de tool solicitadas.
     */
    private List<ToolInvocationDTO> tools;

    /**
     * Cria uma cópia superficial (clone) deste DTO.
     *
     * @return nova instância com os mesmos valores
     */
    @Override
    public LlmChatRequestDTO cloneObject() {
        return toBuilder().build();
    }

    /**
     * Retorna uma representação em string deste objeto.
     *
     * @return string contendo o texto e sessionId
     */
    @Override
    public String toString() {
        return String.format("LlmChatRequestDTO{texto='%s', sessionId=%s, agenteId=%s}",
            texto, sessionId, agenteId);
    }

    /**
     * Constantes de nomes de campos para referência type-safe.
     */
    @SuppressWarnings("javadoc")
    public static class CAMPOS {
        public static final String TEXTO = "texto";
        public static final String SESSION_ID = "sessionId";
        public static final String AGENTE_ID = "agenteId";
        public static final String TEMPLATE_ID = "templateId";
        public static final String PARAMETROS = "parametros";
        public static final String SYSTEM_PROMPT_OVERRIDE = "systemPromptOverride";
        public static final String SKILLS = "skills";
        public static final String TOOLS = "tools";

        /**
         * Retorna todos os nomes de campos deste DTO.
         *
         * @return conjunto imutável com os nomes dos campos
         */
        public static Set<String> values() {
            return Collections.unmodifiableSet(Set.of(
                TEXTO, SESSION_ID, AGENTE_ID, TEMPLATE_ID, PARAMETROS,
                SYSTEM_PROMPT_OVERRIDE, SKILLS, TOOLS
            ));
        }
    }
}
