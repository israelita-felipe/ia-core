package com.ia.core.view.properties;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.ThemableLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;

import java.util.function.Supplier;

/**
 * Contrato para criação de {@link TabSheet} e {@link Tab}
 *
 * @author Israel Araújo
 */
public interface HasTabSheetCreator {
  /**
   * Cria uma {@link Tab}
   *
   * @param icon ícone
   * @return {@link Tab}
   */
  default Tab createTab(Icon icon) {
    Tab tab = new Tab();
    tab.add(icon);
    return tab;
  }

  /**
   * Cria uma {@link Tab}
   *
   * @param icon  ícone
   * @param label título da tab
   * @return {@link Tab}
   */
  default Tab createTab(Icon icon, String label) {
    Tab tab = new Tab();
    tab.add(icon, new NativeLabel(label));
    return tab;
  }

  /**
   * Cria uma {@link Tab}
   *
   * @param icon  ícone
   * @param label título da tab
   * @return {@link Tab}
   */
  default Tab createTab(String label) {
    Tab tab = new Tab();
    tab.add(new NativeLabel(label));
    return tab;
  }

  /**
   * Cria uma {@link Tab} em uma {@link TabSheet}
   *
   * @param tabSheet  {@link TabSheet} onde será criada
   * @param icon      ícone
   * @param component conteúdo da tab
   * @return {@link Tab}
   */
  default Tab createTab(TabSheet tabSheet, Icon icon, Component component) {
    Tab tab = createTab(icon);
    if (ThemableLayout.class.isInstance(component)) {
      ((ThemableLayout) component).setMargin(false);
    }
    tabSheet.add(tab, component);
    return tab;
  }

  /**
   * Cria uma {@link Tab} em uma {@link TabSheet}
   *
   * @param tabSheet  {@link TabSheet} onde será criada
   * @param icon      ícone
   * @param label     título
   * @param component conteúdo da tab
   * @return {@link Tab}
   */
  default Tab createTab(TabSheet tabSheet, Icon icon, String label,
                        Component component) {
    Tab tab = createTab(icon, label);
    if (ThemableLayout.class.isInstance(component)) {
      ((ThemableLayout) component).setPadding(false);
      ((ThemableLayout) component).setMargin(false);
    }
    tabSheet.add(tab, component);
    return tab;
  }

  /**
   * Cria uma {@link Tab} em uma {@link TabSheet}
   *
   * @param tabSheet  {@link TabSheet} onde será criada
   * @param icon      ícone
   * @param label     título
   * @param component conteúdo da tab
   * @return {@link Tab}
   */
  default Tab createTab(TabSheet tabSheet, String label,
                        Component component) {
    Tab tab = createTab(label);
    if (ThemableLayout.class.isInstance(component)) {
      ((ThemableLayout) component).setPadding(false);
      ((ThemableLayout) component).setMargin(false);
    }
    tabSheet.add(tab, component);
    return tab;
  }

  /**
   * Cria uma {@link TabSheet} de conteúdo com controle de hierarquia,
   * lazy-load e preservação de seleção.
   *
   * <p>O nível efetivo é atribuído quando a aba é aninhada em outra
   * {@code TabSheet}: no máximo dois níveis de conteúdo são permitidos
   * (VIW_020).
   *
   * @return {@link IaTabSheet} no nível de contêiner
   */
  default IaTabSheet createTabSheet() {
    return new IaTabSheet(TabSheetLevel.CONTAINER);
  }

  /**
   * Cria a {@link TabSheet} da toolbar de ações da página.
   *
   * <p>A toolbar não conta como nível de conteúdo, recebe a variante visual
   * {@value IaTabSheet#TOOLBAR_CSS_CLASS} e não aceita conteúdo de formulário
   * (A-03 / VIW_020).
   *
   * @return {@link IaTabSheet} na variante de toolbar
   */
  default IaTabSheet createToolBarTabSheet() {
    return new IaTabSheet(TabSheetLevel.TOOLBAR);
  }

  /**
   * Cria uma aba em uma {@link IaTabSheet} com o conteúdo carregado somente na
   * primeira seleção (A-11).
   *
   * @param tabSheet        {@link IaTabSheet} onde será criada
   * @param key             chave estável da aba
   * @param label           título da aba
   * @param contentSupplier fábrica do conteúdo, chamada no máximo uma vez
   * @return {@link Tab} criada
   */
  default Tab createLazyTab(IaTabSheet tabSheet, String key, String label,
                            Supplier<Component> contentSupplier) {
    return tabSheet.addLazyTab(key, label, contentSupplier);
  }

  /**
   * Cria uma aba com ícone em uma {@link IaTabSheet} com o conteúdo carregado
   * somente na primeira seleção (A-11).
   *
   * @param tabSheet        {@link IaTabSheet} onde será criada
   * @param key             chave estável da aba
   * @param icon            ícone
   * @param label           título da aba
   * @param contentSupplier fábrica do conteúdo, chamada no máximo uma vez
   * @return {@link Tab} criada
   */
  default Tab createLazyTab(IaTabSheet tabSheet, String key, Icon icon,
                            String label,
                            Supplier<Component> contentSupplier) {
    return tabSheet.addLazyTab(key, createTab(icon, label), contentSupplier);
  }
}
