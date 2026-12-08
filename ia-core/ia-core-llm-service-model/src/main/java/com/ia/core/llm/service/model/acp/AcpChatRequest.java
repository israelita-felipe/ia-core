package com.ia.core.llm.service.model.acp;

import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder.Default;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DTO para requisição de chat no protocolo ACP (Agent Communication Protocol).
 * <p>
 * Representa uma requisição de chat enviada a um agente via ACP, contendo o texto
 * da mensagem, identificador da sessão e parâmetros opcionais de configuração do modelo.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AcpChatRequest
    extends AbstractBaseEntityDTO<AcpChatRequest> {

    /** Serial UID */
    private static final long serialVersionUID = -123456789012345678L;

    /**
     * Texto da mensagem do usuário.
     * <p>
     * Campo obrigatório. Deve conter entre 1 e 10000 caracteres.
     */
    @NotBlank(message = "{acp.chat.request.texto.required}")
    @Size(min = 1, max = 10000, message = "{acp.chat.request.texto.size}")
    private String texto;

    /**
     * Identificador único da sessão de chat.
     * <p>
     * Campo obrigatório. Permite manter o contexto da conversa entre requisições.
     */
    @NotBlank(message = "{acp.chat.request.sessionId.required}")
    @Size(min = 1, max = 100, message = "{acp.chat.request.sessionId.size}")
    private String sessionId;

    /**
     * Modelo LLM a ser utilizado (ex: "gpt-4", "llama3", "claude-3").
     * <p>
     * Campo opcional. Se não informado, será usado o modelo padrão do agente.
     */
    @Size(max = 100, message = "{acp.chat.request.modelo.size}")
    private String modelo;

    /**
     * Temperatura para geração de texto (0.0 a 2.0).
     * <p>
     * Campo opcional. Controla a aleatoriedade da resposta.
     * Valores mais altos tornam a saída mais criativa, valores mais baixos mais determinísticos.
     */
    @PositiveOrZero(message = "{acp.chat.request.temperatura.positive}")
    private Double temperatura;

    /**
     * Número máximo de tokens na resposta.
     * <p>
     * Campo opcional. Limita o tamanho da resposta gerada.
     */
    @PositiveOrZero(message = "{acp.chat.request.maxTokens.positive}")
    private Integer maxTokens;

    /**
     * Lista de skills (habilidades) a serem ativadas para esta requisição.
     * <p>
     * Campo opcional. Permite selecionar skills específicas do agente para esta interação.
     */
    @Default
    private List<String> skills = Collections.emptyList();

    /**
     * Lista de ferramentas (tools) a serem disponibilizadas para esta requisição.
     * <p>
     * Campo opcional. Permite selecionar ferramentas específicas do agente para esta interação.
     */
    @Default
    private List<String> tools = Collections.emptyList();

    @Override
    public AcpChatRequest cloneObject() {
        return toBuilder()
            .skills(new java.util.ArrayList<>(skills))
            .tools(new java.util.ArrayList<>(tools))
            .build();
    }

    @Override
    public AcpChatRequest copyObject() {
        AcpChatRequest copy = (AcpChatRequest) super.copyObject();
        copy.setId(null);
        copy.setVersion(com.ia.core.model.HasVersion.DEFAULT_VERSION);
        return copy;
    }

    /**
     * Retorna uma representação em string deste objeto.
     * <p>
     * Não expõe dados sensíveis. Apenas inclui sessionId e modelo para depuração.
     *
     * @return string contendo sessionId e modelo
     */
    @Override
    public String toString() {
        return String.format("AcpChatRequest{sessionId=%s, modelo=%s}", sessionId, modelo);
    }

    /**
     * Constantes de campos para referência type-safe.
     */
    @SuppressWarnings("javadoc")
    public static class CAMPOS
        extends AbstractBaseEntityDTO.CAMPOS {
        public static final String TEXTO = "texto";
        public static final String SESSION_ID = "sessionId";
        public static final String MODELO = "modelo";
        public static final String TEMPERATURA = "temperatura";
        public static final String MAX_TOKENS = "maxTokens";
        public static final String SKILLS = "skills";
        public static final String TOOLS = "tools";
        public static final String PROPERTY_CHANGE_SUPPORT = "propertyChangeSupport";

        /**
         * Retorna todos os nomes de campos deste DTO incluindo os da superclasse.
         *
         * @return conjunto imutável de strings com os nomes dos campos
         */
        public static Set<String> values() {
            var baseValues = AbstractBaseEntityDTO.CAMPOS.values();
            var currentValues = Set.of(TEXTO, SESSION_ID, MODELO, TEMPERATURA, MAX_TOKENS, SKILLS, TOOLS);
            var allValues = new HashSet<String>();
            allValues.addAll(baseValues);
            allValues.addAll(currentValues);
            return Collections.unmodifiableSet(allValues);
        }
    }
}