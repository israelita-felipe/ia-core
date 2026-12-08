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
import java.util.Set;

/**
 * DTO de resposta de chat LLM.
 * <p>
 * Contém a resposta gerada pelo modelo, identificador da sessão,
 * identificador do agente, tokens consumidos e tempo de execução.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmChatRequestDTO
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class LlmChatResponseDTO implements DTO<Serializable> {

    /** Serial UID */
    private static final long serialVersionUID = 949201234567891236L;

    /**
     * Texto da resposta gerada pelo modelo LLM.
     */
    @NotBlank(message = "llm.chat.validation.resposta.required")
    @Size(min = 1, max = 50000, message = "llm.chat.validation.resposta.size")
    private String resposta;

    /**
     * Identificador da sessão à qual a resposta pertence.
     */
    @NotBlank(message = "llm.chat.validation.sessionId.required")
    @Size(min = 1, max = 100, message = "llm.chat.validation.sessionId.size")
    private String sessionId;

    /**
     * Identificador do agente que gerou a resposta.
     */
    private Long agenteId;

    /**
     * Quantidade de tokens utilizados na geração da resposta.
     */
    private Integer tokensUsados;

    /**
     * Tempo de execução da requisição em milissegundos.
     */
    private Long tempoExecucao;

    /**
     * Cria uma cópia superficial (clone) deste DTO.
     *
     * @return nova instância com os mesmos valores
     */
    @Override
    public LlmChatResponseDTO cloneObject() {
        return toBuilder().build();
    }

    /**
     * Retorna uma representação em string deste objeto.
     *
     * @return string contendo o sessionId e tokensUsados
     */
    @Override
    public String toString() {
        return String.format("LlmChatResponseDTO{sessionId=%s, tokensUsados=%s}",
            sessionId, tokensUsados);
    }

    /**
     * Constantes de nomes de campos para referência type-safe.
     */
    @SuppressWarnings("javadoc")
    public static class CAMPOS {
        public static final String RESPOSTA = "resposta";
        public static final String SESSION_ID = "sessionId";
        public static final String AGENTE_ID = "agenteId";
        public static final String TOKENS_USADOS = "tokensUsados";
        public static final String TEMPO_EXECUCAO = "tempoExecucao";

        /**
         * Retorna todos os nomes de campos deste DTO.
         *
         * @return conjunto imutável com os nomes dos campos
         */
        public static Set<String> values() {
            return Collections.unmodifiableSet(Set.of(
                RESPOSTA, SESSION_ID, AGENTE_ID, TOKENS_USADOS, TEMPO_EXECUCAO
            ));
        }
    }
}
