package com.ia.core.security.service.model.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder.Default;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * DTO (Data Transfer Object) para representar auditoria de acesso LGPD no sistema.
 * <p>
 * Esta classe é utilizada para transferir dados de auditoria LGPD entre as camadas
 * de apresentação e serviço, contendo informações sobre usuário, operação, base legal,
 * contexto de execução e timestamp.
 *
 * @author Israel Araújo
 * @see LgpdAuditAccess
 * @see AbstractBaseEntityDTO
 * @since 1.0.0
 */
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class LgpdAuditAccessDTO
  extends AbstractBaseEntityDTO<LgpdAuditAccess> {

  /**
   * Retorna uma requisição de busca padrão para auditoria LGPD.
   *
   * @return instância de {@link SearchRequestDTO} configurada para busca de auditoria LGPD
   */
  public static SearchRequestDTO getSearchRequest() {
    return new LgpdAuditAccessSearchRequestDTO();
  }

  /**
   * Retorna o conjunto de propriedades disponíveis para filtragem.
   *
   * @return conjunto de strings representando as propriedades que podem ser usadas como filtros
   */
  public static Set<String> propertyFilters() {
    return getSearchRequest().propertyFilters();
  }

  /**
   * Identificador do usuário que realizou a operação (domínio LGPD).
   * <p>
   * Não pode ser nulo.
   */
  @NotNull(message = LgpdAuditAccessTranslator.VALIDATION.USER_ID_REQUIRED)
  @LgpdPersonalData(description = "Identificador do usuario", category = LgpdPersonalData.Category.IDENTIFICATION)
  private String userId;

  /**
   * Tipo de operação de tratamento de dados pessoais.
   * <p>
   * Não pode ser nulo.
   */
  @NotNull(message = LgpdAuditAccessTranslator.VALIDATION.OPERATION_REQUIRED)
  private LgpdAuditAccess.OperationType operacao;

  /**
   * Dados pessoais afetados pela operação (campos ou entidades).
   */
  @Size(max = 2000, message = LgpdAuditAccessTranslator.VALIDATION.DATA_AFFECTED_MAX_SIZE)
  private String dataAffected;

  /**
   * Base legal para a operação conforme Artigo 7º da LGPD.
   * <p>
   * Não pode ser nulo.
   */
  @NotNull(message = LgpdAuditAccessTranslator.VALIDATION.LEGAL_BASIS_REQUIRED)
  private String legalBasis;

  /**
   * Contexto de execução da operação (módulo, funcionalidade, etc.).
   */
  @Size(max = 500, message = LgpdAuditAccessTranslator.VALIDATION.EXECUTION_CONTEXT_MAX_SIZE)
  private String executionContext;

  /**
   * Endereço IP de origem da operação.
   */
  @Size(max = 45, message = LgpdAuditAccessTranslator.VALIDATION.SOURCE_IP_MAX_SIZE)
  @LgpdPersonalData(description = "Endereco IP de origem", category = LgpdPersonalData.Category.ONLINE)
  private String sourceIp;

  /**
   * Timestamp da operação.
   * <p>
   * Padrão é {@link LocalDateTime#now()} e não pode ser nulo.
   */
  @Default
  @NotNull(message = LgpdAuditAccessTranslator.VALIDATION.OPERATION_TIMESTAMP_REQUIRED)
  private LocalDateTime operationTimestamp = LocalDateTime.now();

  /**
   * Correlação fraca opcional com o log técnico genérico (LogOperation).
   * Nullable: nem todo tratamento LGPD nasce de um CRUD logado
   * (ex.: exportação avulsa). A retenção LGPD não deve apagar a trilha técnica.
   */
  private Long logOperationId;

  /**
   * Cria uma cópia superficial (clone) deste objeto DTO.
   *
   * @return novo objeto {@link LgpdAuditAccessDTO} com os mesmos valores de atributos
   */
  @Override
  public LgpdAuditAccessDTO cloneObject() {
    return toBuilder().build();
  }

  /**
   * Retorna uma representação em string deste objeto.
   *
   * @return string contendo informações da auditoria LGPD
   */
  @Override
  public String toString() {
    return String.format("%s - %s (%s)", userId, operacao, operationTimestamp);
  }

  @SuppressWarnings("javadoc")
  public static class CAMPOS extends AbstractBaseEntityDTO.CAMPOS {
    public static final String USER_ID = "userId";
    public static final String OPERACAO = "operacao";
    public static final String DATA_AFFECTED = "dataAffected";
    public static final String LEGAL_BASIS = "legalBasis";
    public static final String EXECUTION_CONTEXT = "executionContext";
    public static final String SOURCE_IP = "sourceIp";
    public static final String OPERATION_TIMESTAMP = "operationTimestamp";
    public static final String LOG_OPERATION_ID = "logOperationId";

    /**
     * Retorna todos os nomes de campos deste DTO incluindo os da superclasse.
     *
     * @return conjunto de strings com os nomes dos campos
     */
    public static Set<String> values() {
      var baseValues = AbstractBaseEntityDTO.CAMPOS.values();
      var currentValues = Set.of(USER_ID, OPERACAO, DATA_AFFECTED, LEGAL_BASIS, EXECUTION_CONTEXT, SOURCE_IP, OPERATION_TIMESTAMP, LOG_OPERATION_ID);
      var allValues = new java.util.HashSet<String>();
      allValues.addAll(baseValues);
      allValues.addAll(currentValues);
      return java.util.Collections.unmodifiableSet(allValues);
    }
  }
}