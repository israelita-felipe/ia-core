package com.ia.core.security.lgpd.rest.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO para requisição de transferência internacional de dados (Artigo 33).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class TransferRequestDTO {

  @NotBlank(message = "O país de destino é obrigatório")
  private String destinationCountry;

  private String hypothesis = "CONTRACTUAL_CLAUSES";

  private boolean hasSafeguards = false;

  @NotBlank(message = "O identificador do titular é obrigatório")
  private String dataSubjectId;

  public String getDestinationCountry() { return destinationCountry; }
  public void setDestinationCountry(String destinationCountry) { this.destinationCountry = destinationCountry; }
  public String getHypothesis() { return hypothesis; }
  public void setHypothesis(String hypothesis) { this.hypothesis = hypothesis; }
  public boolean isHasSafeguards() { return hasSafeguards; }
  public void setHasSafeguards(boolean hasSafeguards) { this.hasSafeguards = hasSafeguards; }
  public String getDataSubjectId() { return dataSubjectId; }
  public void setDataSubjectId(String dataSubjectId) { this.dataSubjectId = dataSubjectId; }
}
