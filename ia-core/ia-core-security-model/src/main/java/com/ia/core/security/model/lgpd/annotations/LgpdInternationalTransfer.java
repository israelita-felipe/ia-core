package com.ia.core.security.model.lgpd.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca transferência internacional de dados pessoais conforme Artigo 33 da LGPD.
 * <p>
 * A transferência internacional só é permitida em hipóteses específicas do
 * Artigo 33, incluindo país com nível de proteção adequado, garantias
 * contratuais, regras corporativas vinculantes, selos, certificações,
 * autorização da ANPD, acordo internacional, política pública ou consentimento
 * específico do titular.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdLegalBasis
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE, ElementType.METHOD})
public @interface LgpdInternationalTransfer {

  /**
   * País de destino da transferência internacional.
   *
   * @return país de destino
   */
  String destinationCountry();

  /**
   * Hipótese legal do Artigo 33 para a transferência.
   *
   * @return hipótese aplicável
   */
  InternationalTransferHypothesis hypothesis();

  /**
   * Garantias oferecidas para a transferência internacional.
   *
   * @return garantias contratuais
   */
  Safeguard[] safeguards() default {};

  /**
   * Hipóteses de transferência internacional conforme Artigo 33 da LGPD.
   */
  enum InternationalTransferHypothesis {
    ADEQUACY,                    // País com nível de proteção adequado
    CONTRACTUAL_CLAUSES,         // Cláusulas contratuais padrão
    BCR,                         // Regras corporativas vinculantes
    SEALS_CERTIFICATES,          // Selos e certificações
    ANPD_AUTHORIZATION,          // Autorização da ANPD
    INTERNATIONAL_AGREEMENT,     // Acordo internacional de cooperação
    PUBLIC_POLICY,               // Política pública
    EXPLICIT_CONSENT,            // Consentimento específico do titular
    LEGAL_BASIS_ART7             // Base legal do Artigo 7º
  }

  /**
   * Garantias para transferência internacional de dados.
   */
  enum Safeguard {
    STANDARD_CONTRACTUAL_CLAUSES, // Cláusulas contratuais padrão
    BINDING_CORPORATE_RULES,      // Regras corporativas vinculantes
    CERTIFICATION_SEAL,           // Selo de certificação
    CODE_OF_CONDUCT,              // Código de conduta
    LEGAL_INSTRUMENT,             // Instrumento legal vinculante
    OTHER                         // Outra garantia
  }
}
