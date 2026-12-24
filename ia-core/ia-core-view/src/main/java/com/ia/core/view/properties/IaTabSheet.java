package com.ia.core.view.properties;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.HasText;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * {@link TabSheet} da camada view com hierarquia controlada, variante de
 * toolbar, lazy-load e preservação de seleção.
 *
 * <p>É o componente devolvido por
 * {@link HasTabSheetCreator#createTabSheet()} e
 * {@link HasTabSheetCreator#createToolBarTabSheet()}. Além do comportamento
 * nativo do Vaadin:
 *
 * <ul>
 *   <li><b>Hierarquia (VIW_020 / A-01):</b> ao adicionar conteúdo, os
 *   {@code TabSheet} de conteúdo aninhados recebem o nível seguinte da árvore de
 *   componentes. Um terceiro nível de conteúdo lança
 *   {@link TabSheetHierarchyException}. O {@code TabSheet} de toolbar não conta
 *   como nível (A-03).</li>
 *   <li><b>Toolbar (A-03):</b> a variante de toolbar aplica a classe
 *   {@value #TOOLBAR_CSS_CLASS} e recusa conteúdo de formulário (campos com
 *   valor e {@link FormLayout}).</li>
 *   <li><b>Lazy-load (A-11):</b> o conteúdo de uma aba registrada por
 *   {@link #addLazyTab(String, Tab, Supplier)} só é criado na primeira seleção
 *   da aba.</li>
 *   <li><b>Seleção preservada (A-11):</b> a aba selecionada é lembrada por
 *   chave e restaurada quando as abas forem recriadas
 *   ({@link #removeAll()} seguido de nova adição com a mesma chave).</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class IaTabSheet extends TabSheet {

  /**
   * Serial UID.
   */
  private static final long serialVersionUID = -6924751983170615309L;

  /**
   * Classe CSS da variante visual de toolbar de ações.
   */
  public static final String TOOLBAR_CSS_CLASS = "ia-toolbar-tabs";

  /**
   * Classe CSS do contêiner que recebe o conteúdo carregado sob demanda.
   */
  public static final String LAZY_CONTENT_CSS_CLASS = "ia-tab-lazy-content";

  /**
   * Nível do {@code TabSheet} na hierarquia da jornada.
   */
  private TabSheetLevel level;

  /**
   * Chave de cada aba por aba.
   */
  private final Map<Tab, String> keysByTab = new LinkedHashMap<>();

  /**
   * Aba por chave.
   */
  private final Map<String, Tab> tabsByKey = new LinkedHashMap<>();

  /**
   * Conteúdo ainda não carregado das abas lazy.
   */
  private final Map<Tab, LazyContent> lazyContents = new LinkedHashMap<>();

  /**
   * Chave da última aba selecionada.
   */
  private String selectedKey;

  /**
   * Chave da aba selecionada que deve ser restaurada na recriação.
   */
  private String pendingSelectionKey;

  /**
   * Cria um {@code TabSheet} de conteúdo no nível 1.
   */
  public IaTabSheet() {
    this(TabSheetLevel.CONTAINER);
  }

  /**
   * Cria um {@code TabSheet} no nível informado.
   *
   * @param level nível da hierarquia
   */
  public IaTabSheet(TabSheetLevel level) {
    this.level = Objects.requireNonNull(level, "level");
    if (level.isToolbar()) {
      addClassName(TOOLBAR_CSS_CLASS);
    }
    addSelectedChangeListener(event -> onSelectedChange());
  }

  /**
   * Nível atribuído na hierarquia; é resolvido quando o {@code TabSheet} é
   * aninhado em outro ou recebe conteúdo.
   *
   * @return nível atual na hierarquia
   */
  public TabSheetLevel getLevel() {
    return level;
  }

  /**
   * @return {@code true} quando é a variante de toolbar de ações
   */
  public boolean isToolbar() {
    return level.isToolbar();
  }

  /**
   * @return chave da aba selecionada, quando houver
   */
  public Optional<String> getSelectedKey() {
    return Optional.ofNullable(selectedKey);
  }

  /**
   * @return chave aguardando restauração, quando houver
   */
  Optional<String> getPendingSelectionKey() {
    return Optional.ofNullable(pendingSelectionKey);
  }

  /**
   * Adiciona uma aba com chave explícita, usada na preservação de seleção.
   *
   * @param key     chave estável da aba
   * @param tab     aba
   * @param content conteúdo
   * @return a aba adicionada
   */
  public Tab addTab(String key, Tab tab, Component content) {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(tab, "tab");
    Objects.requireNonNull(content, "content");
    prepareContent(content);
    Tab added = super.add(tab, content, -1);
    register(added, uniqueKey(key, added));
    return added;
  }

  /**
   * Adiciona uma aba com chave explícita e rótulo textual.
   *
   * @param key     chave estável da aba
   * @param label   rótulo da aba
   * @param content conteúdo
   * @return a aba adicionada
   */
  public Tab addTab(String key, String label, Component content) {
    return addTab(key, new Tab(label), content);
  }

  /**
   * Adiciona uma aba cujo conteúdo é criado somente na primeira seleção.
   *
   * @param key             chave estável da aba
   * @param tab             aba
   * @param contentSupplier fábrica do conteúdo, chamada no máximo uma vez
   * @return a aba adicionada
   */
  public Tab addLazyTab(String key, Tab tab,
                        Supplier<Component> contentSupplier) {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(tab, "tab");
    Objects.requireNonNull(contentSupplier, "contentSupplier");
    Div placeholder = new Div();
    placeholder.addClassName(LAZY_CONTENT_CSS_CLASS);
    Tab added = super.add(tab, placeholder, -1);
    lazyContents.put(added, new LazyContent(placeholder, contentSupplier));
    register(added, uniqueKey(key, added));
    return added;
  }

  /**
   * Adiciona uma aba lazy com chave explícita e rótulo textual.
   *
   * @param key             chave estável da aba
   * @param label           rótulo da aba
   * @param contentSupplier fábrica do conteúdo, chamada no máximo uma vez
   * @return a aba adicionada
   */
  public Tab addLazyTab(String key, String label,
                        Supplier<Component> contentSupplier) {
    return addLazyTab(key, new Tab(label), contentSupplier);
  }

  @Override
  public Tab add(Tab tab, Component content, int position) {
    Objects.requireNonNull(tab, "tab");
    Objects.requireNonNull(content, "content");
    prepareContent(content);
    Tab added = super.add(tab, content, position);
    register(added, uniqueKey(derivedKey(added), added));
    return added;
  }

  @Override
  public void remove(Tab tab) {
    if (tab == null) {
      return;
    }
    rememberSelection(tab);
    String key = keysByTab.remove(tab);
    if (key != null) {
      tabsByKey.remove(key, tab);
    }
    lazyContents.remove(tab);
    super.remove(tab);
  }

  @Override
  public void removeAll() {
    rememberSelection(getSelectedTab());
    super.removeAll();
    keysByTab.clear();
    tabsByKey.clear();
    lazyContents.clear();
    selectedKey = null;
  }

  /**
   * Verifica se o componente é conteúdo de formulário, proibido na toolbar.
   *
   * @param component componente a verificar
   * @return {@code true} para campos com valor e layouts de formulário
   */
  public static boolean isFormContent(Component component) {
    if (component == null) {
      return false;
    }
    if (component instanceof HasValue<?, ?> || component instanceof FormLayout) {
      return true;
    }
    return component.getChildren().anyMatch(IaTabSheet::isFormContent);
  }

  /**
   * Recusa conteúdo de formulário na toolbar de ações (A-03).
   *
   * @param component componente a validar
   * @throws IllegalArgumentException quando o componente é conteúdo de
   *     formulário
   */
  public static void requireActionContent(Component component) {
    if (isFormContent(component)) {
      throw new IllegalArgumentException(
        "A toolbar de ações não pode conter conteúdo de formulário "
          + "(campos com valor ou FormLayout): " + component.getClass().getName()
          + " (VIW_020 / A-03)");
    }
  }

  /**
   * Lembra a seleção atual antes de remover abas, para restaurá-la na
   * recriação.
   *
   * @param removed aba que será removida, possivelmente {@code null}
   */
  private void rememberSelection(Tab removed) {
    Tab selected = getSelectedTab();
    if (selected == null || !selected.equals(removed)) {
      return;
    }
    pendingSelectionKey = keysByTab.get(selected);
    selectedKey = null;
  }

  /**
   * Registra a aba e restaura a seleção pendente quando a chave coincide.
   *
   * @param tab aba adicionada
   * @param key chave da aba
   */
  private void register(Tab tab, String key) {
    keysByTab.put(tab, key);
    tabsByKey.put(key, tab);
    if (pendingSelectionKey != null && pendingSelectionKey.equals(key)) {
      pendingSelectionKey = null;
      setSelectedTab(tab);
      selectedKey = key;
      loadLazyContent(tab);
      return;
    }
    if (tab.equals(getSelectedTab())) {
      selectedKey = key;
      loadLazyContent(tab);
    }
  }

  /**
   * Atualiza a chave selecionada e carrega o conteúdo lazy da aba.
   */
  private void onSelectedChange() {
    Tab selected = getSelectedTab();
    if (selected == null) {
      return;
    }
    String key = keysByTab.get(selected);
    if (key == null) {
      return;
    }
    selectedKey = key;
    loadLazyContent(selected);
  }

  /**
   * Cria o conteúdo de uma aba lazy na primeira seleção.
   *
   * @param tab aba selecionada
   */
  private void loadLazyContent(Tab tab) {
    LazyContent lazy = lazyContents.get(tab);
    if (lazy == null || lazy.loaded) {
      return;
    }
    Component content = lazy.contentSupplier.get();
    if (content == null) {
      return;
    }
    prepareContent(content);
    lazy.placeholder.add(content);
    lazy.loaded = true;
  }

  /**
   * Prepara um conteúdo antes de adicioná-lo: valida a toolbar e a
   * profundidade da árvore e atribui o nível aos {@code TabSheet} aninhados.
   *
   * @param content conteúdo adicionado
   * @throws TabSheetHierarchyException quando a árvore passa de dois níveis de
   *     conteúdo
   */
  private void prepareContent(Component content) {
    validateToolbarContent(content);
    this.level = resolveLevel();
    assignContentLevel(content, level);
  }

  /**
   * Resolve o nível efetivo deste {@code TabSheet} pela árvore de componentes
   * viva, contando apenas {@code TabSheet} de conteúdo acima dele.
   *
   * <p>A árvore é percorrida pelo pai do componente e, quando o conteúdo de uma
   * aba ainda não está anexado, pelo {@code TabSheet} dono registrado no
   * componente (mesmo caminho usado pelo Vaadin). Sem ancestrais, vale o nível
   * atribuído no momento em que o {@code TabSheet} foi aninhado.
   *
   * @return nível efetivo
   * @throws TabSheetHierarchyException quando este {@code TabSheet} já está
   *     abaixo de dois níveis de conteúdo
   */
  private TabSheetLevel resolveLevel() {
    if (isToolbar()) {
      return TabSheetLevel.TOOLBAR;
    }
    int ancestors = 0;
    Component current = this;
    while (true) {
      Component node = current;
      Component parent = node.getParent()
        .orElseGet(() -> ComponentUtil.getData(node, TabSheet.class));
      if (parent == null || parent == current) {
        break;
      }
      if (parent instanceof IaTabSheet sheet) {
        if (!sheet.isToolbar()) {
          ancestors++;
        }
        current = sheet;
      } else {
        current = parent;
      }
    }
    if (ancestors == 0) {
      return level == null ? TabSheetLevel.CONTAINER : level;
    }
    int depth = ancestors + 1;
    if (depth > TabSheetLevel.MAX_CONTENT_DEPTH) {
      throw new TabSheetHierarchyException(TabSheetLevel.DETAIL, depth);
    }
    return depth == 1 ? TabSheetLevel.CONTAINER : TabSheetLevel.DETAIL;
  }

  /**
   * Valida a profundidade da árvore de conteúdo e atribui o nível a cada
   * {@code TabSheet} de conteúdo aninhado.
   *
   * @param component   conteúdo adicionado
   * @param parentLevel nível do {@code TabSheet} que o recebe
   * @throws TabSheetHierarchyException quando a árvore passa de dois níveis de
   *     conteúdo
   */
  private static void assignContentLevel(Component component,
                                         TabSheetLevel parentLevel) {
    if (component == null) {
      return;
    }
    if (component instanceof IaTabSheet tabSheet) {
      if (!tabSheet.isToolbar()) {
        tabSheet.level = parentLevel.childContentLevel();
      }
      TabSheetLevel childrenLevel =
        tabSheet.isToolbar() ? TabSheetLevel.TOOLBAR : tabSheet.level;
      for (Component content : tabSheet.contents()) {
        assignContentLevel(content, childrenLevel);
      }
      return;
    }
    component.getChildren()
      .forEach(child -> assignContentLevel(child, parentLevel));
  }

  /**
   * Valida o conteúdo adicionado à toolbar.
   *
   * @param content conteúdo adicionado
   */
  private void validateToolbarContent(Component content) {
    if (isToolbar()) {
      requireActionContent(content);
    }
  }

  /**
   * @return conteúdos associados às abas atuais
   */
  private List<Component> contents() {
    List<Component> contents = new ArrayList<>(getTabCount());
    for (int index = 0; index < getTabCount(); index++) {
      Component content = getComponent(getTabAt(index));
      if (content != null) {
        contents.add(content);
      }
    }
    return contents;
  }

  /**
   * Deriva uma chave estável do rótulo da aba; sem rótulo usa a posição.
   *
   * @param tab aba
   * @return chave derivada
   */
  private String derivedKey(Tab tab) {
    if (tab.getLabel() != null && !tab.getLabel().isBlank()) {
      return tab.getLabel();
    }
    return tab.getChildren()
      .filter(HasText.class::isInstance)
      .map(HasText.class::cast)
      .map(HasText::getText)
      .filter(text -> text != null && !text.isBlank())
      .findFirst()
      .orElseGet(() -> "tab-" + Math.max(getIndexOf(tab), 0));
  }

  /**
   * Garante unicidade da chave dentro do {@code TabSheet}.
   *
   * @param base chave desejada
   * @param tab  aba que receberá a chave
   * @return chave única
   */
  private String uniqueKey(String base, Tab tab) {
    String key = base;
    int suffix = 1;
    while (tabsByKey.containsKey(key) && !tabsByKey.get(key).equals(tab)) {
      key = base + "#" + suffix++;
    }
    return key;
  }

  /**
   * Conteúdo lazy de uma aba: contêiner vazio, fábrica e estado de carga.
   */
  private static final class LazyContent implements Serializable {

    /**
     * Serial UID.
     */
    private static final long serialVersionUID = 5747077653972187366L;

    /**
     * Contêiner exibido até (e depois de) a carga.
     */
    private final Div placeholder;

    /**
     * Fábrica do conteúdo real.
     */
    private final Supplier<Component> contentSupplier;

    /**
     * Indica se o conteúdo real já foi criado.
     */
    private boolean loaded;

    /**
     * @param placeholder     contêiner da aba
     * @param contentSupplier fábrica do conteúdo real
     */
    private LazyContent(Div placeholder,
                        Supplier<Component> contentSupplier) {
      this.placeholder = placeholder;
      this.contentSupplier = contentSupplier;
    }
  }
}
