package com.ia.core.llm.model.session;

import com.ia.core.llm.model.LLMModel;
import com.ia.core.llm.model.agente.Agente;
import com.ia.core.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.Builder.Default;
import lombok.experimental.SuperBuilder;

import java.time.OffsetDateTime;

/**
 * Entidade unificada de sessão do LLM.
 * <p>
 * Consolida em uma única entidade o estado de conversação, independentemente
 * do tipo de sessão (chat simples, orquestração de agente ou conversa guiada
 * por ontologia).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Entity
@Table(name = LlmSession.TABLE_NAME, schema = LlmSession.SCHEMA_NAME)
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = false)
public class LlmSession
    extends BaseEntity {

    private static final long serialVersionUID = 1L;

    public static final String TABLE_NAME = LLMModel.TABLE_PREFIX + "SESSION";
    public static final String SCHEMA_NAME = LLMModel.SCHEMA;

    /**
     * ID da sessão utilizado na URL/API.
     */
    @Column(name = "session_id", unique = true, nullable = false, length = 100)
    private String sessionId;

    /**
     * Tipo da sessão.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_sessao", nullable = false, length = 30)
    private SessionType tipoSessao;

    /**
     * Status da sessão.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Default
    private LlmSessionStatus status = LlmSessionStatus.ATIVA;

    /**
     * ID do usuário proprietário.
     */
    @Column(name = "usuario_id", nullable = false, length = 100)
    private String usuarioId;

    /**
     * Agente associado à sessão.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agente_id")
    private Agente agente;

    /**
     * Contexto inicial da conversa.
     */
    @Lob
    @Column(name = "contexto_inicial")
    private String contextoInicial;

    /**
     * Ontologia de contexto isolada por sessão.
     */
    @Lob
    @Column(name = "contexto_ontologia")
    private String contextoOntologia;

    /**
     * Ontologia de entendimento da conversa (contexto interno).
     * <p>
     * Nunca é devolvida como produto do diálogo; serve apenas para
     * contextualizar os próximos turnos.
     */
    @Lob
    @Column(name = "contexto_entendimento")
    private String contextoEntendimento;

    /**
     * Domínio temático da sessão (ex: biologia, teologia, biblioteca).
     */
    @Column(name = "dominio", length = 200)
    private String dominio;

    /**
     * Histórico de conversa serializado.
     */
    @Lob
    @Column(name = "historico")
    private String historico;

    /**
     * Data e hora de início.
     */
    @Column(name = "data_inicio", nullable = false)
    private OffsetDateTime dataInicio;

    /**
     * Data e hora de encerramento.
     */
    @Column(name = "data_fim")
    private OffsetDateTime dataFim;

    /**
     * Última atividade registrada.
     */
    @Column(name = "ultima_atividade")
    private OffsetDateTime ultimaAtividade;

    /**
     * Número total de axiomas extraídos até o momento (para sessões de ontologia).
     */
    @Column(name = "total_axiomas_extraidos")
    @Default
    private Integer totalAxiomasExtraidos = 0;

    /**
     * Indica se a ontologia atual está consistente (para sessões de ontologia).
     */
    @Column(name = "ontologia_consistente")
    @Default
    private Boolean ontologiaConsistente = true;

    /**
     * Número de inconsistências corrigidas durante a conversa (para sessões de ontologia).
     */
    @Column(name = "inconsistencias_corrigidas")
    @Default
    private Integer inconsistenciasCorrigidas = 0;

}
