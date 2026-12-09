package com.ia.core.security.lgpd.service;

import com.ia.core.security.lgpd.service.rule.LgpdAutomatedDecisionRule;
import com.ia.core.security.lgpd.service.rule.LgpdConsentValidationRule;
import com.ia.core.security.lgpd.service.rule.LgpdDataMinimizationRule;
import com.ia.core.security.lgpd.service.rule.LgpdInternationalTransferRule;
import com.ia.core.security.lgpd.service.rule.LgpdMinorConsentRule;
import com.ia.core.security.lgpd.service.rule.LgpdRetentionComplianceRule;
import com.ia.core.security.lgpd.service.rule.LgpdSpecialCategoryRule;
import com.ia.core.security.lgpd.service.validator.DynamicValidatorRegistry;
import com.ia.core.security.lgpd.service.validator.ServiceValidator;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * Service Validator para validações dinâmicas de conformidade LGPD (ADR-019).
 * <p>
 * Registra validadores dinamicamente no ServiceValidator para permitir
 * validação contextual de regras de negócio LGPD em tempo de execução.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see com.ia.core.service.validator.ServiceValidator
 * @see com.ia.core.service.validator.dynamic.DynamicValidatorRegistry
 */
@Component
public class LgpdServiceValidator {

  private final DynamicValidatorRegistry validatorRegistry;
  private final LgpdConsentValidationRule consentRule;
  private final LgpdDataMinimizationRule minimizationRule;
  private final LgpdSpecialCategoryRule specialCategoryRule;
  private final LgpdMinorConsentRule minorConsentRule;
  private final LgpdRetentionComplianceRule retentionRule;
  private final LgpdAutomatedDecisionRule automatedDecisionRule;
  private final LgpdInternationalTransferRule transferRule;

  public LgpdServiceValidator(DynamicValidatorRegistry validatorRegistry,
                              LgpdConsentValidationRule consentRule,
                              LgpdDataMinimizationRule minimizationRule,
                              LgpdSpecialCategoryRule specialCategoryRule,
                              LgpdMinorConsentRule minorConsentRule,
                              LgpdRetentionComplianceRule retentionRule,
                              LgpdAutomatedDecisionRule automatedDecisionRule,
                              LgpdInternationalTransferRule transferRule) {
    this.validatorRegistry = validatorRegistry;
    this.consentRule = consentRule;
    this.minimizationRule = minimizationRule;
    this.specialCategoryRule = specialCategoryRule;
    this.minorConsentRule = minorConsentRule;
    this.retentionRule = retentionRule;
    this.automatedDecisionRule = automatedDecisionRule;
    this.transferRule = transferRule;
  }

  /**
   * Registra todos os validadores LGPD no ServiceValidator.
   * Chamado após a injeção de dependências.
   */
  @PostConstruct
  public void registerValidators() {
    validatorRegistry.register("LGPD_CONSENT_001", (ServiceValidator<com.ia.core.security.model.lgpd.LgpdConsent>) consent ->
        consentRule.validate(consent).isValid() ?
            ServiceValidator.ValidationResult.valid() :
            ServiceValidator.ValidationResult.invalid(
                String.join("; ", consentRule.validate(consent).getViolations())));
    validatorRegistry.register("LGPD_MINIM_001", (ServiceValidator<java.util.List<String>>) dataFields ->
        minimizationRule.validate(dataFields, "").isValid() ?
            ServiceValidator.ValidationResult.valid() :
            ServiceValidator.ValidationResult.invalid(
                String.join("; ", minimizationRule.validate(dataFields, "").getViolations())));
    validatorRegistry.register("LGPD_SENS_001", (ServiceValidator<Boolean>) isSpecial ->
        specialCategoryRule.validate(isSpecial, "").isValid() ?
            ServiceValidator.ValidationResult.valid() :
            ServiceValidator.ValidationResult.invalid(
                String.join("; ", specialCategoryRule.validate(isSpecial, "").getViolations())));
    validatorRegistry.register("LGPD_MINOR_001", (ServiceValidator<Boolean>) isMinor ->
        minorConsentRule.validate(isMinor, false).isValid() ?
            ServiceValidator.ValidationResult.valid() :
            ServiceValidator.ValidationResult.invalid(
                String.join("; ", minorConsentRule.validate(isMinor, false).getViolations())));
    validatorRegistry.register("LGPD_RET_001", (ServiceValidator<Boolean>) hasLegal ->
        retentionRule.validate(hasLegal, 0).isValid() ?
            ServiceValidator.ValidationResult.valid() :
            ServiceValidator.ValidationResult.invalid(
                String.join("; ", retentionRule.validate(hasLegal, 0).getViolations())));
    validatorRegistry.register("LGPD_AUTO_001", (ServiceValidator<Boolean>) affects ->
        automatedDecisionRule.validate(affects, true, true).isValid() ?
            ServiceValidator.ValidationResult.valid() :
            ServiceValidator.ValidationResult.invalid(
                String.join("; ", automatedDecisionRule.validate(affects, true, true).getViolations())));
    validatorRegistry.register("LGPD_XFER_001", (ServiceValidator<Boolean>) adequacy ->
        transferRule.validate(adequacy, true, false).isValid() ?
            ServiceValidator.ValidationResult.valid() :
            ServiceValidator.ValidationResult.invalid(
                String.join("; ", transferRule.validate(adequacy, true, false).getViolations())));
  }

  /**
   * Valida consentimento usando a regra LGPD_CONSENT_001.
   *
   * @param consent consentimento a ser validado
   * @return resultado da validação
   */
  public LgpdConsentValidationRule.ValidationResult validateConsent(
      com.ia.core.security.model.lgpd.LgpdConsent consent) {
    return consentRule.validate(consent);
  }

  /**
   * Valida minimização de dados usando a regra LGPD_MINIM_001.
   *
   * @param dataFields campos de dados
   * @param purpose    finalidade do tratamento
   * @return resultado da validação
   */
  public LgpdDataMinimizationRule.ValidationResult validateMinimization(
      java.util.List<String> dataFields, String purpose) {
    return minimizationRule.validate(dataFields, purpose);
  }

  /**
   * Valida dados sensíveis usando a regra LGPD_SENS_001.
   *
   * @param isSpecialCategory se o dado é sensível
   * @param legalBasis        base legal para dados sensíveis
   * @return resultado da validação
   */
  public LgpdSpecialCategoryRule.ValidationResult validateSpecialCategory(
      boolean isSpecialCategory, String legalBasis) {
    return specialCategoryRule.validate(isSpecialCategory, legalBasis);
  }

  /**
   * Valida consentimento de menor usando a regra LGPD_MINOR_001.
   *
   * @param isMinor         se o titular é menor de idade
   * @param parentalConsent se há consentimento dos pais
   * @return resultado da validação
   */
  public LgpdMinorConsentRule.ValidationResult validateMinorConsent(
      boolean isMinor, boolean parentalConsent) {
    return minorConsentRule.validate(isMinor, parentalConsent);
  }

  /**
   * Valida retenção usando a regra LGPD_RET_001.
   *
   * @param hasLegalObligation se há obrigação legal de retenção
   * @param retentionPeriod    período de retenção em dias
   * @return resultado da validação
   */
  public LgpdRetentionComplianceRule.ValidationResult validateRetention(
      boolean hasLegalObligation, int retentionPeriod) {
    return retentionRule.validate(hasLegalObligation, retentionPeriod);
  }

  /**
   * Valida decisão automatizada usando a regra LGPD_AUTO_001.
   *
   * @param affectsInterests se a decisão afeta interesses
   * @param hasHumanReview   se há revisão humana
   * @param hasCriteria      se os critérios são explicados
   * @return resultado da validação
   */
  public LgpdAutomatedDecisionRule.ValidationResult validateAutomatedDecision(
      boolean affectsInterests, boolean hasHumanReview, boolean hasCriteria) {
    return automatedDecisionRule.validate(affectsInterests, hasHumanReview, hasCriteria);
  }

  /**
   * Valida transferência internacional usando a regra LGPD_XFER_001.
   *
   * @param hasAdequacy      se o país tem nível de proteção adequado
   * @param hasSafeguards    se há garantias contratuais
   * @param hasExplicitConsent se há consentimento específico
   * @return resultado da validação
   */
  public LgpdInternationalTransferRule.ValidationResult validateTransfer(
      boolean hasAdequacy, boolean hasSafeguards, boolean hasExplicitConsent) {
    return transferRule.validate(hasAdequacy, hasSafeguards, hasExplicitConsent);
  }
}
