package com.ia.core.security.lgpd.model;

import com.ia.core.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Entidade que armazena chaves de criptografia para cripto-shredding conforme
 * LGPD.
 * <p>
 * Quando a estratégia de eliminação é cripto-shredding, os dados são
 * criptografados e a chave é destruída, tornando os dados irreversivelmente
 * inacessíveis. Esta entidade registra as chaves para auditoria.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdErasable.ErasableStrategy#CRYPTO_SHRED
 * @see BaseEntity
 */
@Entity
@Table(name = "lgpd_subject_key")
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class LgpdSubjectKey extends BaseEntity {

  /**
   * Identificador do titular de dados.
   */
  @Column(name = "data_subject_id", nullable = false, length = 255)
  private String dataSubjectId;

  /**
   * Identificador da entidade de origem dos dados criptografados.
   */
  @Column(name = "source_entity", nullable = false, length = 255)
  private String sourceEntity;

  /**
   * ID do registro de origem dos dados criptografados.
   */
  @Column(name = "source_entity_id", nullable = false)
  private Long sourceEntityId;

  /**
   * Algoritmo de criptografia utilizado.
   */
  @Column(name = "encryption_algorithm", nullable = false, length = 50)
  private String encryptionAlgorithm;

  /**
   * Identificador da chave de criptografia (não o valor da chave).
   */
  @Column(name = "key_id", nullable = false, length = 255)
  private String keyId;

  /**
   * Indica se a chave foi destruída (cripto-shredding executado).
   */
  @Column(name = "key_destroyed", nullable = false)
  private boolean keyDestroyed = false;

  /**
   * Timestamp da destruição da chave, se aplicável.
   */
  @Column(name = "key_destroyed_at")
  private java.time.LocalDateTime keyDestroyedAt;

  /**
   * Marca a chave como destruída (executa cripto-shredding).
   */
  public void destroyKey() {
    this.keyDestroyed = true;
    this.keyDestroyedAt = java.time.LocalDateTime.now();
  }

  /**
   * Verifica se os dados podem ser recuperados (chave ainda existe).
   *
   * @return true se os dados são recuperáveis
   */
  public boolean isRecoverable() {
    return !keyDestroyed;
  }
}
