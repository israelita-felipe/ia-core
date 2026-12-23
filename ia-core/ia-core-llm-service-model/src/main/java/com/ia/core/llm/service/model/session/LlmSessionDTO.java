package com.ia.core.llm.service.model.session;

import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.service.dto.DTO;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.ia.core.service.dto.TextLimits;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Set;

/**
 * DTO para transferência de dados de sessão LLM.
 * <p>
 * Representa uma sessão de conversação entre um usuário e um agente LLM,
 * contendo metadados de rastreamento, contexto e timestamps de ciclo de vida.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmChatRequestDTO
 * @see LlmChatResponseDTO
 * @see LlmSession
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class LlmSessionDTO implements DTO<LlmSession> {

    /** Serial UID */
    private static final long serialVersionUID = 749201234567891234L;

    /**
     * Identificador único da sessão no banco de dados.
     */
    private Long id;

    /**
     * Identificador externo da sessão (TSID ou UUID), usado para rastreamento público.
     */
    @NotBlank(message = "llm.session.validation.sessionId.required")
    @Size(min = 1, max = 100, message = "llm.session.validation.sessionId.size")
    private String sessionId;

    /**
     * Tipo da sessão (ex: "chat", "pesquisa", "orientacao", "estudo").
     */
    @Size(max = 50, message = "llm.session.validation.tipoSessao.size")
    private String tipoSessao;

    /**
     * Status atual da sessão (ex: "ativa", "encerrada", "pausada", "arquivada").
     */
    @Size(max = 50, message = "llm.session.validation.status.size")
    private String status;

    /**
     * Identificador do usuário proprietário da sessão.
     */
    @Size(max = 100, message = "llm.session.validation.usuarioId.size")
    @LgpdPersonalData(description = "Identificador do usuario", category = LgpdPersonalData.Category.IDENTIFICATION)
    private String usuarioId;

    /**
     * Identificador do agente associado à sessão.
     */
    private Long agenteId;

    /**
     * Contexto inicial fornecido no início da sessão.
     */
    @Size(max = TextLimits.ONTOLOGY_CONTENT)
    @LgpdPersonalData(description = "Contexto inicial da sessão (pode conter dados pessoais).", category = LgpdPersonalData.Category.UNCATEGORISED)
    private String contextoInicial;

    /**
     * Contexto de ontologia associado à sessão para raciocínio simbólico.
     */
    @Size(max = TextLimits.ONTOLOGY_CONTENT)
    @LgpdPersonalData(description = "Ontologia de contexto mantida na sessão.", category = LgpdPersonalData.Category.UNCATEGORISED)
    private String contextoOntologia;

    /**
     * Ontologia de entendimento da conversa (contexto interno, não é produto).
     */
    @Size(max = TextLimits.ONTOLOGY_CONTENT)
    @LgpdPersonalData(description = "Ontologia de entendimento da conversa.", category = LgpdPersonalData.Category.UNCATEGORISED)
    private String contextoEntendimento;

    /**
     * Domínio temático da sessão (ex: "biblia", "teologia", "pastoral").
     */
    @Size(max = 100, message = "llm.session.validation.dominio.size")
    private String dominio;

    /**
     * Histórico serializado da conversação da sessão.
     */
    @Size(max = TextLimits.SESSION_HISTORY)
    @LgpdPersonalData(description = "Histórico da conversa da sessão.", category = LgpdPersonalData.Category.UNCATEGORISED)
    private String historico;

    /**
     * Data e hora de início da sessão.
     */
    private OffsetDateTime dataInicio;

    /**
     * Data e hora de encerramento da sessão.
     */
    private OffsetDateTime dataFim;

    /**
     * Data e hora da última atividade registrada na sessão.
     */
    private OffsetDateTime ultimaAtividade;

    /**
     * Número total de axiomas extraídos até o momento (para sessões de ontologia).
     */
    private Integer totalAxiomasExtraidos;

    /**
     * Indica se a ontologia atual está consistente (para sessões de ontologia).
     */
    private Boolean ontologiaConsistente;

    /**
     * Número de inconsistências corrigidas durante a conversa (para sessões de ontologia).
     */
    private Integer inconsistenciasCorrigidas;

    /**
     * Cria uma cópia superficial (clone) deste DTO.
     *
     * @return nova instância com os mesmos valores
     */
    @Override
    public LlmSessionDTO cloneObject() {
        return toBuilder().build();
    }

    /**
     * Retorna uma representação em string deste objeto.
     *
     * @return string contendo o sessionId e status
     */
    @Override
    public String toString() {
        return String.format("LlmSessionDTO{sessionId=%s, status=%s, agenteId=%s}",
            sessionId, status, agenteId);
    }

    /**
     * Constantes de nomes de campos para referência type-safe.
     */
    @SuppressWarnings("javadoc")
    public static class CAMPOS {
        public static final String ID = "id";
        public static final String SESSION_ID = "sessionId";
        public static final String TIPO_SESSAO = "tipoSessao";
        public static final String STATUS = "status";
        public static final String USUARIO_ID = "usuarioId";
        public static final String AGENTE_ID = "agenteId";
        public static final String CONTEXTO_INICIAL = "contextoInicial";
        public static final String CONTEXTO_ONTOLOGIA = "contextoOntologia";
        public static final String CONTEXTO_ENTENDIMENTO = "contextoEntendimento";
        public static final String DOMINIO = "dominio";
        public static final String HISTORICO = "historico";
        public static final String DATA_INICIO = "dataInicio";
        public static final String DATA_FIM = "dataFim";
        public static final String ULTIMA_ATIVIDADE = "ultimaAtividade";
        public static final String TOTAL_AXIOMAS_EXTRAIDOS = "totalAxiomasExtraidos";
        public static final String ONTOLOGIA_CONSISTENTE = "ontologiaConsistente";
        public static final String INCONSISTENCIAS_CORRIGIDAS = "inconsistenciasCorrigidas";

        /**
         * Retorna todos os nomes de campos deste DTO.
         *
         * @return conjunto imutável com os nomes dos campos
         */
        public static Set<String> values() {
            return Collections.unmodifiableSet(Set.of(
                ID, SESSION_ID, TIPO_SESSAO, STATUS, USUARIO_ID, AGENTE_ID,
                CONTEXTO_INICIAL, CONTEXTO_ONTOLOGIA, CONTEXTO_ENTENDIMENTO, DOMINIO, HISTORICO,
                DATA_INICIO, DATA_FIM, ULTIMA_ATIVIDADE,
                TOTAL_AXIOMAS_EXTRAIDOS, ONTOLOGIA_CONSISTENTE, INCONSISTENCIAS_CORRIGIDAS
            ));
        }
    }
}
