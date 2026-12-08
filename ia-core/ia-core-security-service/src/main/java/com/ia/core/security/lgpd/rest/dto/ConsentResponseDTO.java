package com.ia.core.security.lgpd.rest.dto;

import java.time.LocalDateTime;

/**
 * DTO para resposta de consentimento.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ConsentResponseDTO {

  private Long id;
  private String dataSubjectId;
  private String dataController;
  private String purpose;
  private String legalBasis;
  private String consentStatus;
  private String indicationMethod;
  private LocalDateTime indicationAtTime;
  private String termsVersion;

  public ConsentResponseDTO() {}

  public ConsentResponseDTO(Long id, String dataSubjectId, String dataController,
                            String purpose, String legalBasis, String consentStatus,
                            String indicationMethod, LocalDateTime indicationAtTime,
                            String termsVersion) {
    this.id = id;
    this.dataSubjectId = dataSubjectId;
    this.dataController = dataController;
    this.purpose = purpose;
    this.legalBasis = legalBasis;
    this.consentStatus = consentStatus;
    this.indicationMethod = indicationMethod;
    this.indicationAtTime = indicationAtTime;
    this.termsVersion = termsVersion;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getDataSubjectId() { return dataSubjectId; }
  public void setDataSubjectId(String dataSubjectId) { this.dataSubjectId = dataSubjectId; }
  public String getDataController() { return dataController; }
  public void setDataController(String dataController) { this.dataController = dataController; }
  public String getPurpose() { return purpose; }
  public void setPurpose(String purpose) { this.purpose = purpose; }
  public String getLegalBasis() { return legalBasis; }
  public void setLegalBasis(String legalBasis) { this.legalBasis = legalBasis; }
  public String getConsentStatus() { return consentStatus; }
  public void setConsentStatus(String consentStatus) { this.consentStatus = consentStatus; }
  public String getIndicationMethod() { return indicationMethod; }
  public void setIndicationMethod(String indicationMethod) { this.indicationMethod = indicationMethod; }
  public LocalDateTime getIndicationAtTime() { return indicationAtTime; }
  public void setIndicationAtTime(LocalDateTime indicationAtTime) { this.indicationAtTime = indicationAtTime; }
  public String getTermsVersion() { return termsVersion; }
  public void setTermsVersion(String termsVersion) { this.termsVersion = termsVersion; }
}
