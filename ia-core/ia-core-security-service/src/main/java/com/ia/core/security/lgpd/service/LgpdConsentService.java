package com.ia.core.security.lgpd.service;

import com.ia.core.security.model.lgpd.LgpdConsent;
import com.ia.core.security.model.lgpd.LgpdConsent.ConsentStatus;
import com.ia.core.security.lgpd.repository.LgpdConsentRepository;
import com.ia.core.security.lgpd.service.spi.SubjectDataProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Serviço para gerenciamento de consentimento do titular de dados pessoais
 * conforme Artigo 7º, inciso I da LGPD.
 * <p>
 * Fornece operações para registrar, consultar e revogar consentimentos,
 * seguindo o padrão ISO/IEC TS 27560:2023 para Consent Records.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdConsent
 * @see LgpdConsentRepository
 */
@Service
public class LgpdConsentService {

  private final LgpdConsentRepository consentRepository;
  private final List<SubjectDataProvider> subjectDataProviders;

  public LgpdConsentService(LgpdConsentRepository consentRepository,
                            List<SubjectDataProvider> subjectDataProviders) {
    this.consentRepository = consentRepository;
    this.subjectDataProviders = subjectDataProviders;
  }

  /**
   * Registra um novo consentimento do titular.
   *
   * @param dataSubjectId  identificador do titular
   * @param dataController identificador do controlador
   * @param purpose          propósito do consentimento
   * @param legalBasis       base legal para o tratamento
   * @param indicationMethod método de manifestação
   * @return consentimento registrado
   */
  @Transactional
  public LgpdConsent registerConsent(String dataSubjectId, String dataController,
                                     String purpose, String legalBasis,
                                     com.ia.core.security.model.lgpd.LgpdConsent.IndicationMethod indicationMethod) {
    LgpdConsent consent = LgpdConsent.builder()
        .dataSubjectId(dataSubjectId)
        .dataController(dataController)
        .purpose(purpose)
        .legalBasis(com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis.LawfulBasis.valueOf(legalBasis))
        .indicationMethod(indicationMethod)
        .indicationAtTime(LocalDateTime.now())
        .consentStatus(ConsentStatus.GRANTED)
        .build();
    return consentRepository.save(consent);
  }

  /**
   * Consulta o consentimento ativo de um titular.
   *
   * @param dataSubjectId identificador do titular
   * @return consentimento ativo, ou vazio se não existir
   */
  @Transactional(readOnly = true)
  public Optional<LgpdConsent> getActiveConsent(String dataSubjectId) {
    return consentRepository.findByDataSubjectIdAndConsentStatus(
        dataSubjectId, ConsentStatus.GRANTED);
  }

  /**
   * Revoga o consentimento do titular.
   *
   * @param dataSubjectId identificador do titular
   * @return consentimento revogado, ou vazio se não existir consentimento ativo
   */
  @Transactional
  public Optional<LgpdConsent> revokeConsent(String dataSubjectId) {
    return consentRepository.findByDataSubjectIdAndConsentStatus(
            dataSubjectId, ConsentStatus.GRANTED)
        .map(consent -> {
          consent.revoke();
          return consentRepository.save(consent);
        });
  }

  /**
   * Lista todos os consentimentos de um titular.
   *
   * @param dataSubjectId identificador do titular
   * @return lista de consentimentos
   */
  @Transactional(readOnly = true)
  public List<LgpdConsent> listConsents(String dataSubjectId) {
    return consentRepository.findByDataSubjectId(dataSubjectId);
  }

  /**
   * Gera um comprovante de consentimento (Consent Receipt) conforme ISO/IEC TS 27560:2023.
   *
   * @param consentId identificador do consentimento
   * @return comprovante de consentimento em formato JSON
   */
  @Transactional(readOnly = true)
  public String generateConsentReceipt(Long consentId) {
    return consentRepository.findById(consentId)
        .map(consent -> String.format(
            "{\"consentId\":%d,\"dataSubjectId\":\"%s\",\"dataController\":\"%s\",\"purpose\":\"%s\",\"legalBasis\":\"%s\",\"consentStatus\":\"%s\",\"indicationAtTime\":\"%s\",\"termsVersion\":\"%s\"}",
            consent.getId(), consent.getDataSubjectId(), consent.getDataController(),
            consent.getPurpose(), consent.getLegalBasis(), consent.getConsentStatus(),
            consent.getIndicationAtTime(), consent.getTermsVersion()))
        .orElse("{\"error\":\"Consentimento não encontrado\"}");
  }

  /**
   * Registra um provedor de dados do titular.
   *
   * @param provider provedor a ser registrado
   */
  public void registerSubjectDataProvider(SubjectDataProvider provider) {
    subjectDataProviders.add(provider);
  }
}
