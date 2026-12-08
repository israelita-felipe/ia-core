package com.ia.core.security.lgpd.rest.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO para requisição de eliminação de dados pessoais.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ErasureRequestDTO {

  @NotBlank(message = "O identificador do titular é obrigatório")
  private String dataSubjectId;

  private String strategy = "ANONYMIZE";

  private String legalReason = "Término do tratamento";

  public String getDataSubjectId() { return dataSubjectId; }
  public void setDataSubjectId(String dataSubjectId) { this.dataSubjectId = dataSubjectId; }
  public String getStrategy() { return strategy; }
  public void setStrategy(String strategy) { this.strategy = strategy; }
  public String getLegalReason() { return legalReason; }
  public void setLegalReason(String legalReason) { this.legalReason = legalReason; }
}
