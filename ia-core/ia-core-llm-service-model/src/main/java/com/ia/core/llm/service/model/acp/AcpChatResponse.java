package com.ia.core.llm.service.model.acp;

import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * DTO para resposta de chat no protocolo ACP (Agent Communication Protocol).
 * <p>
 * Representa a resposta gerada por um agente via ACP, contendo o texto da resposta,
 * identificador da sessão, modelo utilizado e tempo de execução.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AcpChatResponse
    extends AbstractBaseEntityDTO<AcpChatResponse> {

    /** Serial UID */
    private static final long serialVersionUID = -876543210987654321L;

    /**
     * Texto da resposta gerada pelo agente.
     * <p>
     * Campo obrigatório. Contém a resposta completa do modelo LLM.
     */
    @NotBlank(message = "{acp.chat.response.resposta.required}")
    @Size(min = 1, max = 50000, message = "{acp.chat.response.resposta.size}")
    private String resposta;

    /**
     * Identificador único da sessão de chat.
     * <p>
     * Campo obrigatório. Corresponde ao sessionId da requisição original.
     */
    @NotBlank(message = "{acp.chat.response.sessionId.required}")
    @Size(min = 1, max = 100, message = "{acp.chat.response.sessionId.size}")
    private String sessionId;

    /**
     * Modelo LLM utilizado para gerar a resposta.
     * <p>
     * Campo obrigatório. Indica qual modelo foi efetivamente utilizado.
     */
    @NotBlank(message = "{acp.chat.response.modelo.required}")
    @Size(min = 1, max = 100, message = "{acp.chat.response.modelo.size}")
    private String modelo;

    /**
     * Tempo de execução da requisição em milissegundos.
     * <p>
     * Campo obrigatório. Permite monitorar a performance do agente.
     */
    @NotNull(message = "{acp.chat.response.tempoExecucao.required}")
    @PositiveOrZero(message = "{acp.chat.response.tempoExecucao.positive}")
    private Long tempoExecucao;

    @Override
    public AcpChatResponse cloneObject() {
        return toBuilder().build();
    }

    @Override
    public AcpChatResponse copyObject() {
        AcpChatResponse copy = (AcpChatResponse) super.copyObject();
        copy.setId(null);
        copy.setVersion(com.ia.core.model.HasVersion.DEFAULT_VERSION);
        return copy;
    }

    /**
     * Retorna uma representação em string deste objeto.
     * <p>
     * Não expõe dados sensíveis. Apenas inclui sessionId, modelo e tempo de execução.
     *
     * @return string contendo sessionId, modelo e tempoExecucao
     */
    @Override
    public String toString() {
        return String.format("AcpChatResponse{sessionId=%s, modelo=%s, tempoExecucao=%dms}",
            sessionId, modelo, tempoExecucao);
    }

    /**
     * Constantes de campos para referência type-safe.
     */
    @SuppressWarnings("javadoc")
    public static class CAMPOS
        extends AbstractBaseEntityDTO.CAMPOS {
        public static final String RESPOSTA = "resposta";
        public static final String SESSION_ID = "sessionId";
        public static final String MODELO = "modelo";
        public static final String TEMPO_EXECUCAO = "tempoExecucao";
        public static final String PROPERTY_CHANGE_SUPPORT = "propertyChangeSupport";

        /**
         * Retorna todos os nomes de campos deste DTO incluindo os da superclasse.
         *
         * @return conjunto imutável de strings com os nomes dos campos
         */
        public static Set<String> values() {
            var baseValues = AbstractBaseEntityDTO.CAMPOS.values();
            var currentValues = Set.of(RESPOSTA, SESSION_ID, MODELO, TEMPO_EXECUCAO);
            var allValues = new HashSet<String>();
            allValues.addAll(baseValues);
            allValues.addAll(currentValues);
            return Collections.unmodifiableSet(allValues);
        }
    }
}