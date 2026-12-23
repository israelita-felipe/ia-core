package com.ia.core.llm.service.model.agente;

import com.ia.core.llm.model.agente.Agente;
import com.ia.core.llm.model.agente.TipoAgente;
import com.ia.core.llm.service.model.skill.SkillDTO;
import com.ia.core.model.HasVersion;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.ia.core.service.dto.TextLimits;
import lombok.AllArgsConstructor;
import lombok.Builder.Default;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * DTO para transferência de dados de Agente.
 * <p>
 * Representa um agente para orquestração de ferramentas e skills.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AgenteDTO
  extends AbstractBaseEntityDTO<Agente> {

  /** Serial UID */
  private static final long serialVersionUID = -828374920123456789L;

  /**
   * @return requisição de busca padrão
   */
  public static SearchRequestDTO getSearchRequest() {
    return new AgenteSearchRequest();
  }

  /**
   * @return propriedades disponíveis para filtro
   */
  public static Set<String> propertyFilters() {
    return getSearchRequest().propertyFilters();
  }

  /**
   * Identificador único do agente (ex: llm.core).
   */
  @NotBlank(message = AgenteTranslator.VALIDATION.IDENTIFICADOR_REQUIRED)
  @Size(min = 2, max = 100, message = AgenteTranslator.VALIDATION.IDENTIFICADOR_SIZE)
  private String identificador;

  /**
   * Nome apresentável do agente na UI.
   */
  @NotNull(message = AgenteTranslator.VALIDATION.TITULO_REQUIRED)
  @Size(min = 2, max = 200, message = AgenteTranslator.VALIDATION.TITULO_SIZE)
  private String titulo;

  /**
   * Descrição do propósito do agente.
   */
  @Size(max = 1000, message = AgenteTranslator.VALIDATION.DESCRICAO_SIZE)
  private String descricao;

  /**
   * Instruções do sistema (prompt system).
   */
  @Size(max = TextLimits.INSTRUCTIONS)
  private String instrucoes;

  /**
   * Modelo LLM preferido para este agente.
   */
  @Size(max = 100, message = AgenteTranslator.VALIDATION.MODELO_SIZE)
  private String modelo;

  /**
   * Modelo ACP (Agent Communication Protocol) para este agente.
   */
  @Size(max = 100, message = AgenteTranslator.VALIDATION.ACP_MODEL_SIZE)
  private String acpModel;

  /**
   * Modo de sessão ACP (ex: "streaming", "request-response").
   */
  @Size(max = 50, message = AgenteTranslator.VALIDATION.ACP_SESSION_MODE_SIZE)
  private String acpSessionMode;

  /**
   * Provedor ACP (ex: "openai", "main").
   */
  @Size(max = 100, message = AgenteTranslator.VALIDATION.ACP_PROVIDER_SIZE)
  private String acpProvider;

  /**
   * Tipo de API ACP (ex: "openai", "anthropic", "azure", "vertex", "bedrock", "other").
   */
  @Size(max = 50, message = AgenteTranslator.VALIDATION.ACP_API_TYPE_SIZE)
  private String acpApiType;

  /**
   * URL base do endpoint ACP (formato URI).
   */
  @Size(max = 500, message = AgenteTranslator.VALIDATION.ACP_BASE_URL_SIZE)
  private String acpBaseUrl;

  /**
   * Chave de API ACP (dado sensível - não logar nem expôr).
   */
  @Size(max = 1000, message = AgenteTranslator.VALIDATION.ACP_API_KEY_SIZE)
  private String acpApiKey;

  /**
   * Tipo do agente, que determina o fluxo de diálogo aplicado.
   */
  private TipoAgente tipoAgente;

  /**
   * Indica se o agente está disponível para uso.
   */
  @Default
  private Boolean ativo = true;

  /**
   * Módulo ou pacote fonte.
   */
  @Size(max = 200, message = AgenteTranslator.VALIDATION.MODULO_ORIGEM_SIZE)
  private String moduloOrigem;

  /**
   * Temperatura para geração de texto.
   */
  @Default
  private Double temperature = 0.7;

  /**
   * Número máximo de tokens para geração.
   */
  @Default
  private Integer maxTokens = 2048;

  /**
   * Conjunto de ferramentas que o agente pode usar.
   */

  /**
   * Conjunto de habilidades especializadas que o agente pode ter.
   */
  @Default
  private Set<SkillDTO> skills = new HashSet<>();

  @Override
  public AgenteDTO cloneObject() {
    return toBuilder()
        .skills(new HashSet<>(skills))
        .build();
  }

  @Override
  public AgenteDTO copyObject() {
    AgenteDTO copy = (AgenteDTO) super.copyObject();
    copy.setId(null);
    copy.setVersion(HasVersion.DEFAULT_VERSION);
    return copy;
  }

  /**
   * Retorna uma representação em string deste objeto.
   *
   * @return string contendo o identificador e título do agente
   */
  @Override
  public String toString() {
    return String.format("AgenteDTO{identificador=%s, titulo=%s}", identificador, titulo);
  }

  /**
   * Constantes de campos para referência type-safe.
   */
  @SuppressWarnings("javadoc")
  public static class CAMPOS extends AbstractBaseEntityDTO.CAMPOS {
    public static final String IDENTIFICADOR = "identificador";
    public static final String TITULO = "titulo";
    public static final String DESCRICAO = "descricao";
    public static final String INSTRUCOES = "instrucoes";
    public static final String MODELO = "modelo";
    public static final String ACP_MODEL = "acpModel";
    public static final String ACP_SESSION_MODE = "acpSessionMode";
    public static final String ACP_PROVIDER = "acpProvider";
    public static final String ACP_API_TYPE = "acpApiType";
    public static final String ACP_BASE_URL = "acpBaseUrl";
    public static final String ACP_API_KEY = "acpApiKey";
    public static final String TIPO_AGENTE = "tipoAgente";
    public static final String ATIVO = "ativo";
    public static final String MODULO_ORIGEM = "moduloOrigem";
    public static final String TEMPERATURE = "temperature";
    public static final String MAX_TOKENS = "maxTokens";
    public static final String SKILLS = "skills";
    public static final String PROPERTY_CHANGE_SUPPORT = "propertyChangeSupport";

    /**
     * @return todos os nomes de campos deste DTO
     */
    public static Set<String> values() {
      var baseValues = AbstractBaseEntityDTO.CAMPOS.values();
      var currentValues = Set.of(IDENTIFICADOR, TITULO, DESCRICAO, INSTRUCOES, MODELO,
          ACP_MODEL, ACP_SESSION_MODE, ACP_PROVIDER, ACP_API_TYPE, ACP_BASE_URL, ACP_API_KEY, TIPO_AGENTE,
          ATIVO, MODULO_ORIGEM, TEMPERATURE, MAX_TOKENS, SKILLS);
      var allValues = new HashSet<String>();
      allValues.addAll(baseValues);
      allValues.addAll(currentValues);
      return Collections.unmodifiableSet(allValues);
    }
  }
}
