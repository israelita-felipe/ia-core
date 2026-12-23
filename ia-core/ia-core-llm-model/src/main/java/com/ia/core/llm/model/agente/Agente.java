package com.ia.core.llm.model.agente;

import com.ia.core.llm.model.LLMModel;
import com.ia.core.llm.model.skill.Skill;
import com.ia.core.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.Builder.Default;
import lombok.experimental.SuperBuilder;
import java.util.HashSet;
import java.util.Set;

/**
 * Agente para orquestração de ferramentas e skills.
 * <p>
 * Representa um agente que encapsula capacidades de processamento de linguagem natural
 * e orquestração de ferramentas. É a unidade fundamental de execução no sistema LLM.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Entity
@Table(name = Agente.TABLE_NAME, schema = Agente.SCHEMA_NAME)
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = false)
public class Agente
  extends BaseEntity {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(Agente.class);


  private static final long serialVersionUID = 1234567890123456789L;

  public static final String TABLE_NAME = LLMModel.TABLE_PREFIX + "AGENTE";
  public static final String SCHEMA_NAME = LLMModel.SCHEMA;

  /**
   * Identificador único do agente (ex: llm.core).
   */
  @Column(name = "identificador", unique = true, nullable = false, length = 100)
  private String identificador;

  /**
   * Nome apresentável do agente na UI.
   */
  @Column(name = "titulo", nullable = false, length = 200)
  private String titulo;

  /**
   * Descrição do propósito do agente.
   */
  @Column(name = "descricao", length = 1000)
  private String descricao;

  /**
   * Instruções do sistema (prompt system).
   * Contém as instruções que o agente deve seguir ao processar solicitações.
   */
  @Lob
  @Column(name = "instrucoes", columnDefinition = "CLOB")
  private String instrucoes;

  /**
   * Modelo LLM preferido para este agente.
   */
  @Column(name = "modelo", length = 100)
  private String modelo;

  /**
   * Modelo ACP (Agent Communication Protocol) para este agente.
   */
  @Column(name = "acp_model", length = 100)
  private String acpModel;

  /**
   * Modo de sessão ACP (ex: "streaming", "request-response").
   */
  @Column(name = "acp_session_mode", length = 50)
  private String acpSessionMode;

  /**
   * Provedor ACP (ex: "openai", "main").
   */
  @Column(name = "acp_provider", length = 100)
  private String acpProvider;

  /**
   * Tipo de API ACP (ex: "openai", "anthropic", "azure", "vertex", "bedrock", "other").
   */
  @Column(name = "acp_api_type", length = 50)
  private String acpApiType;

  /**
   * URL base do endpoint ACP (formato URI).
   */
  @Column(name = "acp_base_url", length = 500)
  private String acpBaseUrl;

  /**
   * Chave de API ACP (dado sensível - não logar nem expôr, cifrada em repouso).
   */
  @Convert(converter = ApiKeyEncryptionConverter.class)
  @Column(name = "acp_api_key", length = 1000)
  private String acpApiKey;

  @Override
  public String toString() {
    return String.format("Agente{identificador=%s, titulo=%s}", identificador, titulo);
  }

  /**
   * Indica se o agente está disponível para uso.
   */
  @Default
  @Column(name = "ativo")
  private Boolean ativo = true;

  /**
   * Módulo ou pacote fonte.
   * Usado para identificar a origem do agente.
   */
  @Column(name = "modulo_origem", length = 200)
  private String moduloOrigem;

  /**
   * Temperatura para geração de texto.
   */
  @Default
  @Column(name = "temperature")
  private Double temperature = 0.7;

  /**
   * Número máximo de tokens para geração.
   */
  @Default
  @Column(name = "max_tokens")
  private Integer maxTokens = 2048;

  /**
   * Conjunto de habilidades especializadas que o agente pode ter.
   */
  @Default
  @JoinTable(
      name = Agente.SKILL_JOIN_TABLE,
      schema = SCHEMA_NAME,
      joinColumns = @JoinColumn(name = "agente_id"),
      inverseJoinColumns = @JoinColumn(name = "skill_id"))
  private Set<Skill> skills = new HashSet<>();

  public static final String FERRAMENTA_JOIN_TABLE = LLMModel.TABLE_PREFIX + "AGENTE_FERRAMENTA";
  public static final String SKILL_JOIN_TABLE = LLMModel.TABLE_PREFIX + "AGENTE_SKILL";

  /**
   * Executa on create.
   */
  @PrePersist
  protected void onCreate() {
    super.generateIdIfAbsent();
  }



  /**
   * Adiciona uma skill ao conjunto de habilidades.
   *
   * @param skill skill a ser adicionada
   */
  public void adicionarSkill(Skill skill) {
    log.debug("Adicionando skill {} ao agente {}", skill.getIdentificador(), this.identificador);
    this.skills.add(skill);
  }

  /**
   * Remove uma skill do conjunto de habilidades.
   *
   * @param skill skill a ser removida
   */
  public void removerSkill(Skill skill) {
    log.debug("Removendo skill {} do agente {}", skill.getIdentificador(), this.identificador);
    this.skills.remove(skill);
  }
}
