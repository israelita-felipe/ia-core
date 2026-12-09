package com.ia.core.security.lgpd.service.spi;

import com.ia.core.security.model.lgpd.LgpdSubjectKey;

/**
 * Interface de ponto de extensão para armazenamento de chaves de criptografia
 * usadas em cripto-shredding conforme LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdSubjectKey
 * @see LgpdErasable.ErasableStrategy#CRYPTO_SHRED
 */
public interface SubjectKeyStore {

  /**
   * Salva uma chave de criptografia.
   *
   * @param key chave a ser salva
   */
  void save(LgpdSubjectKey key);

  /**
   * Busca uma chave por ID.
   *
   * @param id identificador da chave
   * @return chave encontrada, ou null se não existir
   */
  LgpdSubjectKey findById(Long id);

  /**
   * Busca chaves por titular de dados.
   *
   * @param dataSubjectId identificador do titular
   * @return lista de chaves
   */
  java.util.List<LgpdSubjectKey> findByDataSubjectId(String dataSubjectId);

  /**
   * Busca chaves não destruídas (dados ainda recuperáveis).
   *
   * @return lista de chaves ativas
   */
  java.util.List<LgpdSubjectKey> findByKeyDestroyed(boolean keyDestroyed);

  /**
   * Remove uma chave por ID.
   *
   * @param id identificador da chave
   */
  void deleteById(Long id);
}
