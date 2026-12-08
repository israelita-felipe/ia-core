package com.ia.core.security.lgpd.rest.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO para requisição de acesso aos dados do titular (Artigo 18, inciso II).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class AccessRequestDTO {

  @NotBlank(message = "O identificador do titular é obrigatório")
  private String dataSubjectId;

  public String getDataSubjectId() { return dataSubjectId; }
  public void setDataSubjectId(String dataSubjectId) { this.dataSubjectId = dataSubjectId; }
}
