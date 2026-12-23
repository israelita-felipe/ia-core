package com.ia.core.service.dto;

/**
 * Limites de tamanho para campos de texto persistidos como {@code @Lob}
 * (CLOB) nas entidades.
 * <p>
 * Campos {@code @Lob String} não têm tamanho declarado no banco e podem
 * crescer sem limite. Os DTOs correspondentes aplicam {@code @Size} com estes
 * limites para conter payloads abusivos mantendo folga para o uso normal.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class TextLimits {

  /**
   * Valor de configuração simples.
   */
  public static final int CONFIG_VALUE = 10_000;

  /**
   * Corpo de mensagem/modelo de comunicação.
   */
  public static final int MESSAGE_BODY = 100_000;

  /**
   * Snapshot de auditoria (JSON de oldValue/newValue).
   */
  public static final int AUDIT_SNAPSHOT = 1_000_000;

  /**
   * Instruções de agente e expressões de axioma.
   */
  public static final int INSTRUCTIONS = 1_000_000;

  /**
   * Conteúdo de ontologia (produto ou entendimento).
   */
  public static final int ONTOLOGY_CONTENT = 5_000_000;

  /**
   * Histórico acumulado de uma sessão.
   */
  public static final int SESSION_HISTORY = 5_000_000;

  private TextLimits() {
  }
}
