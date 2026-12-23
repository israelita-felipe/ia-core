package com.ia.core.security.service.lgpd;

import com.ia.core.security.service.lgpd.spi.SubjectDataProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import com.ia.core.security.service.lgpd.port.LgpdForgettablePayloadRepositoryPort;

/**
 * Serviço para atendimento de solicitações de acesso do titular (Artigo 18, inciso II)
 * e portabilidade de dados (Artigo 18, inciso V) da LGPD.
 * <p>
 * Coleta dados pessoais de um titular através dos SubjectDataProviders registrados
 * e monta um dossiê para entrega ao titular.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see SubjectDataProvider
 */
@Service
public class LgpdAccessService {

  private final List<SubjectDataProvider> subjectDataProviders;
  private final LgpdForgettablePayloadRepositoryPort payloadRepository;

  public LgpdAccessService(List<SubjectDataProvider> subjectDataProviders,
                           LgpdForgettablePayloadRepositoryPort payloadRepository) {
    this.subjectDataProviders = subjectDataProviders;
    this.payloadRepository = payloadRepository;
  }

  /**
   * Solicita acesso aos dados pessoais do titular (Artigo 18, inciso II).
   *
   * @param dataSubjectId identificador do titular
   * @return dossiê de dados pessoais do titular
   */
  @Transactional(readOnly = true)
  public SubjectDataDossier requestAccess(String dataSubjectId) {
    SubjectDataDossier dossier = new SubjectDataDossier(dataSubjectId);

    for (SubjectDataProvider provider : subjectDataProviders) {
      try {
        SubjectDataProvider.SubjectData data = provider.getSubjectData(dataSubjectId);
        if (data != null) {
          dossier.addEntityData(data.getEntityName(), data.getData());
        }
      } catch (Exception e) {
        // Logar erro e continuar com outros provedores
      }
    }

    return dossier;
  }

  /**
   * Solicita portabilidade de dados (Artigo 18, inciso V).
   *
   * @param dataSubjectId identificador do titular
   * @return dados em formato portável
   */
  @Transactional(readOnly = true)
  public String requestPortability(String dataSubjectId) {
    SubjectDataDossier dossier = requestAccess(dataSubjectId);
    return dossier.toJson();
  }

  /**
   * Dossiê de dados pessoais do titular.
   */
  public static class SubjectDataDossier {
    private final String dataSubjectId;
    private final java.util.Map<String, Object> entityData = new java.util.LinkedHashMap<>();
    private final LocalDateTime generatedAt;

    public SubjectDataDossier(String dataSubjectId) {
      this.dataSubjectId = dataSubjectId;
      this.generatedAt = LocalDateTime.now();
    }

    /**
     * Adiciona os dados de uma entidade ao dossiê do titular.
     *
     * @param entityName nome da entidade de origem
     * @param data       dados coletados
     */
    public void addEntityData(String entityName, Object data) {
      entityData.put(entityName, data);
    }

    /**
     * @return identificador do titular
     */
    public String getDataSubjectId() {
      return dataSubjectId;
    }

    /**
     * @return dados coletados por entidade
     */
    public java.util.Map<String, Object> getEntityData() {
      return entityData;
    }

    /**
     * @return instante de geração do dossiê
     */
    public LocalDateTime getGeneratedAt() {
      return generatedAt;
    }

    /**
     * @return dossiê serializado em JSON
     */
    public String toJson() {
      StringBuilder sb = new StringBuilder();
      sb.append("{");
      sb.append("\"dataSubjectId\":\"").append(dataSubjectId).append("\",");
      sb.append("\"generatedAt\":\"").append(generatedAt).append("\",");
      sb.append("\"entities\":{");
      boolean first = true;
      for (java.util.Map.Entry<String, Object> entry : entityData.entrySet()) {
        if (!first) sb.append(",");
        first = false;
        sb.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
      }
      sb.append("}");
      sb.append("}");
      return sb.toString();
    }
  }
}
