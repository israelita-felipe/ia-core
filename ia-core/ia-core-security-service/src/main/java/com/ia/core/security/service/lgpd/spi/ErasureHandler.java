package com.ia.core.security.service.lgpd.spi;

/**
 * Interface de ponto de extensão para handlers de eliminação de dados pessoais.
 * <p>
 * Implementações deste SPI são responsáveis por executar a eliminação efetiva
 * de dados pessoais de uma entidade específica, seguindo a estratégia configurada
 * (DELETE, ANONYMIZE, BLOCK, CRYPTO_SHRED).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdErasable.ErasableStrategy
 */
public interface ErasureHandler {

  /**
   * Identificador único do handler.
   *
   * @return identificador do handler
   */
  String getHandlerId();

  /**
   * Verifica se este handler pode processar a entidade especificada.
   *
   * @param entityClass classe da entidade
   * @return true se o handler suporta esta entidade
   */
  boolean supports(Class<?> entityClass);

  /**
   * Executa a eliminação de dados pessoais para o titular especificado.
   *
   * @param dataSubjectId identificador do titular de dados
   * @return true se a eliminação foi executada com sucesso
   * @throws ErasureHandlerException se ocorrer erro durante a eliminação
   */
  boolean erase(String dataSubjectId) throws ErasureHandlerException;

  /**
   * Exceção lançada quando ocorre erro durante a eliminação de dados.
   */
  class ErasureHandlerException extends Exception {
    public ErasureHandlerException(String message) {
      super(message);
    }

    public ErasureHandlerException(String message, Throwable cause) {
      super(message, cause);
    }
  }
}
