package com.ia.core.security.service.lgpd.spi;

import com.ia.core.security.model.lgpd.LgpdForgettablePayload;

/**
 * Interface de ponto de extensão para armazenamento de payloads esquecíveis.
 * <p>
 * Implementações são responsáveis por persistir e recuperar dados pessoais
 * que aguardam eliminação conforme Artigo 18, inciso IV da LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdForgettablePayload
 */
public interface ForgettablePayloadStore {

  /**
   * Salva um payload esquecível.
   *
   * @param payload payload a ser salvo
   */
  void save(LgpdForgettablePayload payload);

  /**
   * Busca um payload esquecível por ID.
   *
   * @param id identificador do payload
   * @return payload encontrado, ou null se não existir
   */
  LgpdForgettablePayload findById(Long id);

  /**
   * Busca payloads esquecíveis por titular de dados.
   *
   * @param dataSubjectId identificador do titular
   * @return lista de payloads
   */
  java.util.List<LgpdForgettablePayload> findByDataSubjectId(String dataSubjectId);

  /**
   * Remove um payload esquecível por ID.
   *
   * @param id identificador do payload
   */
  void deleteById(Long id);
}
