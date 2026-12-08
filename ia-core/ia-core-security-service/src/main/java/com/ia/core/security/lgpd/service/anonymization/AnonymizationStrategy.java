package com.ia.core.security.lgpd.service.anonymization;

/**
 * Interface para estratégias de anonimização de dados pessoais conforme
 * LGPD e pesquisas acadêmicas (arXiv:2507.18360).
 * <p>
 * A mera remoção de campos pessoais não garante anonimização. Técnicas
 * formais como k-anonimato, generalização e perturbação são essenciais
 * para evitar reidentificação, especialmente quando dados são compartilhados
 * com terceiros.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface AnonymizationStrategy {

  /**
   * Identificador único da estratégia.
   *
   * @return identificador da estratégia
   */
  String getStrategyId();

  /**
   * Verifica se esta estratégia pode ser aplicada ao tipo de dado especificado.
   *
   * @param dataType tipo do dado
   * @return true se a estratégia suporta este tipo de dado
   */
  boolean supports(String dataType);

  /**
   * Anonimiza um valor de dado pessoal.
   *
   * @param value valor do dado pessoal
   * @return valor anonimizado
   */
  Object anonymize(Object value);

  /**
   * Verifica se o valor anonimizado ainda permite reidentificação.
   *
   * @param original valor original
   * @param anonymized valor anonimizado
   * @return true se há risco de reidentificação
   */
  boolean hasReidentificationRisk(Object original, Object anonymized);

  /**
   * Estratégias de anonimização disponíveis.
   */
  enum StrategyType {
    K_ANONYMITY,     // k-anonimato: agrupa dados para impedir reidentificação
    GENERALIZATION,  // Generalização: substitui valores específicos por categorias
    PERTURBATION,    // Perturbação: adiciona ruído estatístico controlado
    CRYPTO_SHRED     // Cripto-shredding: destrói chave de criptografia
  }
}
