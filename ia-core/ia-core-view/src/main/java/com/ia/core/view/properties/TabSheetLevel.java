package com.ia.core.view.properties;

/**
 * Nível de um {@code TabSheet} na hierarquia de abas de uma jornada de UI.
 *
 * <p>Uma jornada de UI pode ter no máximo {@value #MAX_CONTENT_DEPTH} níveis de
 * abas de <em>conteúdo</em>: o nível 1 ({@link #CONTAINER}) divide o objeto
 * principal da jornada e o nível 2 ({@link #DETAIL}) detalha uma única área
 * dentro dele. O {@link #TOOLBAR} agrupa ações da página, não é nível de
 * conteúdo e não conta na profundidade. Um terceiro nível de conteúdo é
 * proibido e deve ser substituído por {@code Accordion}/{@code Details}, seções
 * com título, master-detail ou sub-rota (VIW_020 / A-01 da diretriz de abas).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public enum TabSheetLevel {

  /**
   * Toolbar de ações: nível 0, não conta como nível de conteúdo.
   */
  TOOLBAR(0),

  /**
   * Nível 1: abas que dividem o objeto principal da jornada.
   */
  CONTAINER(1),

  /**
   * Nível 2: abas que detalham uma única área de uma aba de nível 1.
   */
  DETAIL(2);

  /**
   * Profundidade máxima de abas de conteúdo permitida por jornada.
   */
  public static final int MAX_CONTENT_DEPTH = 2;

  /**
   * Profundidade de conteúdo do nível; toolbar é 0.
   */
  private final int contentDepth;

  /**
   * @param contentDepth profundidade de conteúdo do nível
   */
  TabSheetLevel(int contentDepth) {
    this.contentDepth = contentDepth;
  }

  /**
   * @return profundidade de conteúdo do nível (0 para toolbar, 1 e 2 para
   *     conteúdo)
   */
  public int contentDepth() {
    return contentDepth;
  }

  /**
   * @return {@code true} quando o nível é a toolbar de ações
   */
  public boolean isToolbar() {
    return this == TOOLBAR;
  }

  /**
   * @return {@code true} quando o nível é de conteúdo
   */
  public boolean isContent() {
    return !isToolbar();
  }

  /**
   * Calcula o nível de um {@code TabSheet} de conteúdo aninhado neste nível.
   *
   * <p>A toolbar não consome nível: conteúdo dentro dela começa no nível 1.
   *
   * @return nível do {@code TabSheet} aninhado ({@link #CONTAINER} ou
   *     {@link #DETAIL})
   * @throws TabSheetHierarchyException quando o aninhamento criaria um terceiro
   *     nível de conteúdo
   */
  public TabSheetLevel childContentLevel() {
    int depth = contentDepth + 1;
    if (depth > MAX_CONTENT_DEPTH) {
      throw new TabSheetHierarchyException(this, depth);
    }
    return depth == 1 ? CONTAINER : DETAIL;
  }
}
