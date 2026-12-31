package com.ia.core.security.service.lgpd.spi;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Interface de ponto de extensão para provedor de dados do titular.
 * <p>
 * Implementações deste SPI são responsáveis por coletar todos os dados pessoais
 * de um titular de uma entidade específica, para fins de acesso (Artigo 18, inciso II)
 * ou portabilidade (Artigo 18, inciso V) da LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAccessService
 */
public interface SubjectDataProvider {

  /**
   * Identificador único do provedor.
   *
   * @return identificador do provedor
   */
  String getProviderId();

  /**
   * Verifica se este provedor suporta a entidade especificada.
   *
   * @param entityClass classe da entidade
   * @return true se o provedor suporta esta entidade
   */
  boolean supports(Class<?> entityClass);

  /**
   * Coleta todos os dados pessoais de um titular de uma entidade específica.
   *
   * @param dataSubjectId identificador do titular de dados
   * @return dados pessoais do titular em formato de domínio
   * @throws SubjectDataProviderException se ocorrer erro durante a coleta
   */
  SubjectData getSubjectData(String dataSubjectId) throws SubjectDataProviderException;

  /**
   * Dados pessoais do titular coletados por um provedor.
   */
  @Getter
  @RequiredArgsConstructor
  class SubjectData {
    private final String dataSubjectId;
    private final String entityName;
    private final Object data;
  }

  /**
   * Exceção lançada quando ocorre erro durante a coleta de dados do titular.
   */
  class SubjectDataProviderException extends Exception {
    public SubjectDataProviderException(String message) {
      super(message);
    }

    public SubjectDataProviderException(String message, Throwable cause) {
      super(message, cause);
    }
  }
}
