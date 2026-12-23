package com.ia.core.security.service.lgpd.spi;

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
  class SubjectData {
    private final String dataSubjectId;
    private final String entityName;
    private final Object data;

    public SubjectData(String dataSubjectId, String entityName, Object data) {
      this.dataSubjectId = dataSubjectId;
      this.entityName = entityName;
      this.data = data;
    }

    /**
     * @return identificador do titular
     */
    public String getDataSubjectId() {
      return dataSubjectId;
    }

    /**
     * @return nome da entidade de origem dos dados
     */
    public String getEntityName() {
      return entityName;
    }

    /**
     * @return dados pessoais coletados
     */
    public Object getData() {
      return data;
    }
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
