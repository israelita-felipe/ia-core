package com.ia.core.security.lgpd.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO para requisição de registro de consentimento.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ConsentRequestDTO {

  @NotBlank(message = "lgpd.consent.required")
  private String dataSubjectId;

  @NotBlank(message = "O controlador de dados é obrigatório")
  private String dataController;

  @NotBlank(message = "A finalidade do consentimento é obrigatória")
  @Size(max = 500)
  private String purpose;

  @NotBlank(message = "lgpd.consent.no.legal.basis")
  private String legalBasis;

  private String indicationMethod = "EXPLICIT_CONSENT";

  public String getDataSubjectId() {
    return dataSubjectId;
  }

  public void setDataSubjectId(String dataSubjectId) {
    this.dataSubjectId = dataSubjectId;
  }

  public String getDataController() {
    return dataController;
  }

  public void setDataController(String dataController) {
    this.dataController = dataController;
  }

  public String getPurpose() {
    return purpose;
  }

  public void setPurpose(String purpose) {
    this.purpose = purpose;
  }

  public String getLegalBasis() {
    return legalBasis;
  }

  public void setLegalBasis(String legalBasis) {
    this.legalBasis = legalBasis;
  }

  public String getIndicationMethod() {
    return indicationMethod;
  }

  public void setIndicationMethod(String indicationMethod) {
    this.indicationMethod = indicationMethod;
  }
}
