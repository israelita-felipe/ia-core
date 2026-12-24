package com.ia.core.view.properties;

/**
 * Exceção lançada quando a hierarquia de abas de uma jornada de UI passa de
 * {@link TabSheetLevel#MAX_CONTENT_DEPTH} níveis de conteúdo (VIW_020).
 *
 * <p>O terceiro nível de abas de conteúdo é proibido; o conteúdo deve ser
 * reorganizado com {@code Accordion}/{@code Details}, seções com título,
 * master-detail ou sub-rota.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class TabSheetHierarchyException extends RuntimeException {

  /**
   * Serial UID.
   */
  private static final long serialVersionUID = 4530933607317791517L;

  /**
   * Cria a exceção a partir do nível do pai e da profundidade tentada.
   *
   * @param parentLevel     nível do {@code TabSheet} que recebeu o conteúdo
   * @param attemptedDepth  profundidade de conteúdo que seria criada
   */
  public TabSheetHierarchyException(TabSheetLevel parentLevel,
                                    int attemptedDepth) {
    super(String.format(
      "Hierarquia de abas inválida: tentativa de criar o nível %d de conteúdo "
        + "dentro de um TabSheet de nível %d (%s). O máximo é %d níveis de "
        + "conteúdo; substitua o nível excedente por Accordion/Details, seções "
        + "com título, master-detail ou sub-rota (VIW_020).",
      attemptedDepth, parentLevel.contentDepth(), parentLevel,
      TabSheetLevel.MAX_CONTENT_DEPTH));
  }

  /**
   * Cria a exceção com a mensagem informada.
   *
   * @param message mensagem
   */
  public TabSheetHierarchyException(String message) {
    super(message);
  }
}
