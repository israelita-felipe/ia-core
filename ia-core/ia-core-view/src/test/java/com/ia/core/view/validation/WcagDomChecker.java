package com.ia.core.view.validation;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.dom.Element;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Checker de acessibilidade WCAG 2.2 níveis A/AA sobre a árvore de elementos
 * renderizada no Browserless Testing.
 *
 * <p>O axe-core é JavaScript e precisa de um navegador real (DOM, layout e
 * estilos computados); o Browserless executa a UI na JVM sem motor JavaScript.
 * Este checker cobre, sobre o DOM do servidor, o subconjunto de regras que é
 * verificável sem layout, cada uma mapeada ao critério WCAG correspondente em
 * {@link Rule}.
 *
 * <p>Critérios que dependem de layout, estilos computados ou do navegador
 * (1.4.3 contraste, 1.4.4 redimensionamento, 1.4.10 reflow, 2.4.7 foco visível,
 * 2.5.8 alvo de toque, 2.1.1 teclado completo, 2.3 redução de movimento) são
 * justificados em {@code view-conformance.md} e cobertos por outros testes do
 * profile (contraste de tokens) ou pela revisão manual (T-046).
 *
 * @author ia-core-apps
 * @since 2026-12-23
 */
final class WcagDomChecker {

  /** Roles ARIA de widget que exigem nome acessível. */
  private static final Set<String> BUTTON_ROLES = Set.of("button");

  /** Tags nativas tratadas como botão. */
  private static final Set<String> BUTTON_TAGS = Set.of("button", "vaadin-button");

  /** Tags de campo de formulário nativas. */
  private static final Set<String> NATIVE_FORM_TAGS = Set.of("input", "select", "textarea");

  /** Tipos de input que não são campos de formulário rotuláveis. */
  private static final Set<String> NON_LABEL_INPUT_TYPES = Set.of(
      "hidden", "submit", "button", "reset", "image");

  /** Componentes Vaadin que expõem um campo de formulário no host. */
  private static final Set<String> FORM_COMPONENTS = Set.of(
      "vaadin-text-field", "vaadin-text-area", "vaadin-password-field",
      "vaadin-email-field", "vaadin-number-field", "vaadin-integer-field",
      "vaadin-big-decimal-field", "vaadin-combo-box", "vaadin-select",
      "vaadin-date-picker", "vaadin-time-picker", "vaadin-date-time-picker",
      "vaadin-checkbox", "vaadin-checkbox-group", "vaadin-radio-button",
      "vaadin-radio-group", "vaadin-upload");

  /** Valores válidos por atributo ARIA enumerado. */
  private static final Map<String, Set<String>> ARIA_VALUES = Map.ofEntries(
      Map.entry("aria-hidden", Set.of("true", "false")),
      Map.entry("aria-expanded", Set.of("true", "false", "undefined")),
      Map.entry("aria-modal", Set.of("true", "false")),
      Map.entry("aria-live", Set.of("off", "polite", "assertive")),
      Map.entry("aria-atomic", Set.of("true", "false")),
      Map.entry("aria-pressed", Set.of("true", "false", "mixed")),
      Map.entry("aria-checked", Set.of("true", "false", "mixed")),
      Map.entry("aria-selected", Set.of("true", "false")),
      Map.entry("aria-disabled", Set.of("true", "false")),
      Map.entry("aria-required", Set.of("true", "false")),
      Map.entry("aria-busy", Set.of("true", "false")),
      Map.entry("aria-haspopup", Set.of("true", "false", "menu", "listbox",
          "tree", "grid", "dialog")),
      Map.entry("aria-current", Set.of("page", "step", "location", "date",
          "time", "true", "false")));

  /** Atributos ARIA que referenciam ids de outros elementos. */
  private static final Set<String> IDREF_ATTRIBUTES = Set.of(
      "aria-labelledby", "aria-describedby", "aria-controls", "aria-owns");

  /**
   * Slots que não fazem parte do nome acessível do componente: no Vaadin o
   * helper, o tooltip e os adornos são slotted fora do conteúdo principal.
   */
  private static final Set<String> NON_LABEL_SLOTS = Set.of(
      "helper", "tooltip", "prefix", "suffix", "error-message", "clear-button",
      "indicator");

  private final List<Violation> violations = new ArrayList<>();
  private final Map<String, Element> ids = new HashMap<>();
  private int elementsChecked;

  private WcagDomChecker(Element root) {
    indexIds(root);
    walk(root, root.getTag());
  }

  /**
   * Verifica um componente e seus descendentes.
   *
   * @param root componente raiz já renderizado
   * @return resultado com a contagem de elementos e as violações
   */
  static Result check(Component root) {
    Objects.requireNonNull(root, "root");
    return check(root.getElement());
  }

  /**
   * Verifica um elemento e seus descendentes.
   *
   * @param root elemento raiz já renderizado
   * @return resultado com a contagem de elementos e as violações
   */
  static Result check(Element root) {
    Objects.requireNonNull(root, "root");
    WcagDomChecker checker = new WcagDomChecker(root);
    return new Result(checker.elementsChecked, List.copyOf(checker.violations));
  }

  /**
   * Regras do checker, com o id equivalente ao do axe e o critério WCAG.
   */
  enum Rule {
    BUTTON_NAME("button-name", "WCAG 4.1.2 Name, Role, Value (A)"),
    LINK_NAME("link-name", "WCAG 2.4.4 Link Purpose / 4.1.2 (A)"),
    LABEL("label", "WCAG 1.3.1 Info and Relationships / 3.3.2 Labels or Instructions / 4.1.2 (A)"),
    IMAGE_ALT("image-alt", "WCAG 1.1.1 Non-text Content (A)"),
    DIALOG_NAME("dialog-name", "WCAG 4.1.2 Name, Role, Value (A)"),
    ARIA_VALUE("aria-valid-attr-value", "WCAG 4.1.2 Name, Role, Value (A)"),
    ARIA_REFERENCE("aria-reference", "WCAG 4.1.2 Name, Role, Value (A)"),
    ARIA_LIVE("aria-live-region", "WCAG 4.1.3 Status Messages (AA)"),
    ARIA_HIDDEN_FOCUS("aria-hidden-focus", "WCAG 4.1.2 Name, Role, Value (A)"),
    TABINDEX("tabindex-positive", "WCAG 2.4.3 Focus Order (A)"),
    HEADING("heading-empty", "WCAG 1.3.1 Info and Relationships (A)");

    private final String id;
    private final String wcag;

    Rule(String id, String wcag) {
      this.id = id;
      this.wcag = wcag;
    }

    String id() {
      return id;
    }

    String wcag() {
      return wcag;
    }
  }

  /**
   * Uma violação WCAG: regra, alvo no DOM e mensagem.
   *
   * @param rule   regra violada
   * @param target caminho do elemento na árvore
   * @param detail mensagem legível
   */
  record Violation(Rule rule, String target, String detail) {

    String describe() {
      return rule.id() + " [" + rule.wcag() + "] " + target + ": " + detail;
    }
  }

  /**
   * Resultado de uma verificação.
   *
   * @param elementsChecked quantos elementos não-texto foram verificados
   * @param violations      violações encontradas
   */
  record Result(int elementsChecked, List<Violation> violations) {

    boolean passed() {
      return violations.isEmpty();
    }
  }

  private void walk(Element element, String path) {
    if (element.isTextNode()) {
      return;
    }
    elementsChecked++;
    checkNameRoleValue(element, path);
    checkLabel(element, path);
    checkImage(element, path);
    checkDialog(element, path);
    checkAriaValues(element, path);
    checkAriaHiddenFocus(element, path);
    checkTabIndex(element, path);
    checkHeading(element, path);
    for (int index = 0; index < element.getChildCount(); index++) {
      Element child = element.getChild(index);
      walk(child, child.isTextNode()
          ? path + "/#text[" + index + "]"
          : path + "/" + child.getTag() + "[" + index + "]");
    }
  }

  private void indexIds(Element element) {
    if (element.isTextNode()) {
      return;
    }
    String id = element.getAttribute("id");
    if (id != null && !id.isBlank()) {
      ids.putIfAbsent(id, element);
    }
    for (int index = 0; index < element.getChildCount(); index++) {
      indexIds(element.getChild(index));
    }
  }

  private void checkNameRoleValue(Element element, String path) {
    String role = role(element);
    if (BUTTON_ROLES.contains(role)) {
      if (accessibleName(element).isBlank()) {
        add(Rule.BUTTON_NAME, path,
            "botão sem nome acessível (texto, aria-label ou aria-labelledby)");
      }
      return;
    }
    if ("link".equals(role) && element.hasAttribute("href")
        && accessibleName(element).isBlank()) {
      add(Rule.LINK_NAME, path, "link sem nome acessível");
    }
  }

  private void checkLabel(Element element, String path) {
    if (!isLabelable(element)) {
      return;
    }
    if (hasLabel(element)) {
      return;
    }
    add(Rule.LABEL, path,
        "campo de formulário sem label associado nem aria-label");
  }

  private void checkImage(Element element, String path) {
    if ("img".equals(element.getTag())) {
      if (element.getAttribute("alt") == null) {
        add(Rule.IMAGE_ALT, path,
            "imagem sem atributo alt (use alt=\"\" se decorativa)");
      }
      return;
    }
    if ("img".equals(role(element)) && accessibleName(element).isBlank()) {
      add(Rule.IMAGE_ALT, path, "elemento com role=img sem nome acessível");
    }
  }

  private void checkDialog(Element element, String path) {
    String role = role(element);
    if (!"dialog".equals(role) && !"alertdialog".equals(role)) {
      return;
    }
    if (dialogName(element).isBlank()) {
      add(Rule.DIALOG_NAME, path,
          "diálogo sem nome acessível (aria-label, aria-labelledby ou título)");
    }
  }

  /**
   * Nome acessível de um diálogo: apenas fontes de nome autorais, como no
   * accname - {@code aria-labelledby}/{@code accessibleNameRef},
   * {@code aria-label}/{@code accessibleName}, o {@code headerTitle} do
   * {@code Dialog} do Vaadin (renderizado no cliente) ou {@code title}. O
   * conteúdo do diálogo não é usado como nome.
   */
  private String dialogName(Element element) {
    String labelledBy = firstNonBlank(element.getAttribute("aria-labelledby"),
        element.getProperty("accessibleNameRef", ""));
    if (!labelledBy.isBlank()) {
      String text = idText(labelledBy);
      if (!text.isBlank()) {
        return text;
      }
    }
    String ariaLabel = firstNonBlank(element.getAttribute("aria-label"),
        element.getProperty("accessibleName", ""));
    if (!ariaLabel.isBlank()) {
      return ariaLabel.trim();
    }
    String headerTitle = element.getProperty("headerTitle", "");
    if (!headerTitle.isBlank()) {
      return headerTitle.trim();
    }
    String title = element.getAttribute("title");
    return title == null ? "" : title.trim();
  }

  private void checkAriaValues(Element element, String path) {
    for (String attribute : attributes(element)) {
      if (!attribute.startsWith("aria-")) {
        continue;
      }
      String value = element.getAttribute(attribute);
      Set<String> allowed = ARIA_VALUES.get(attribute);
      if (allowed != null && (value == null
          || !allowed.contains(value.trim().toLowerCase(Locale.ROOT)))) {
        add(Rule.ARIA_VALUE, path,
            attribute + "=\"" + value + "\" inválido; use " + allowed);
      }
      if (IDREF_ATTRIBUTES.contains(attribute) && value != null) {
        for (String reference : value.trim().split("\\s+")) {
          if (!reference.isBlank() && !ids.containsKey(reference)) {
            add(Rule.ARIA_REFERENCE, path,
                attribute + " referencia id inexistente: " + reference);
          }
        }
      }
    }
    String live = element.getAttribute("aria-live");
    if (live != null && !live.isBlank() && !"off".equals(live)
        && !hasAnnounceableContent(element)
        && element.getAttribute("aria-label") == null
        && element.getAttribute("aria-labelledby") == null) {
      add(Rule.ARIA_LIVE, path,
          "live region sem conteúdo que possa ser anunciado");
    }
  }

  /**
   * Conteúdo anunciável de uma live region: texto no DOM do servidor,
   * {@code innerHTML} (conteúdo de {@code Html}, renderizado no cliente) ou a
   * propriedade {@code text} (usada por componentes como {@code Notification}).
   */
  private boolean hasAnnounceableContent(Element element) {
    return !textRecursively(element).isBlank()
        || !element.getProperty("innerHTML", "").isBlank()
        || !element.getProperty("text", "").isBlank();
  }

  private void checkAriaHiddenFocus(Element element, String path) {
    if (!"true".equals(element.getAttribute("aria-hidden"))) {
      return;
    }
    List<Element> focusable = new ArrayList<>();
    collectFocusable(element, focusable);
    if (!focusable.isEmpty()) {
      add(Rule.ARIA_HIDDEN_FOCUS, path,
          "aria-hidden=true contém elemento focável: "
              + focusable.stream().map(Element::getTag).distinct()
                  .collect(Collectors.joining(", ")));
    }
  }

  private void checkTabIndex(Element element, String path) {
    String tabIndex = element.getAttribute("tabindex");
    if (tabIndex == null) {
      return;
    }
    try {
      if (Integer.parseInt(tabIndex.trim()) > 0) {
        add(Rule.TABINDEX, path,
            "tabindex positivo (" + tabIndex + ") impõe ordem de foco artificial");
      }
    } catch (NumberFormatException ignored) {
      add(Rule.TABINDEX, path, "tabindex não numérico: " + tabIndex);
    }
  }

  private void checkHeading(Element element, String path) {
    if (element.getTag().matches("h[1-6]")
        && textRecursively(element).isBlank()) {
      add(Rule.HEADING, path, "cabeçalho vazio");
    }
  }

  private boolean isLabelable(Element element) {
    String tag = element.getTag();
    if (NATIVE_FORM_TAGS.contains(tag)) {
      String type = element.getAttribute("type");
      return type == null
          || !NON_LABEL_INPUT_TYPES.contains(type.toLowerCase(Locale.ROOT));
    }
    return FORM_COMPONENTS.contains(tag);
  }

  private boolean hasLabel(Element element) {
    if (!accessibleName(element).isBlank()) {
      return true;
    }
    String id = element.getAttribute("id");
    if (id != null && !id.isBlank()) {
      Element label = ids.get(id);
      if (label != null && "label".equals(label.getTag())) {
        return true;
      }
    }
    Element parent = element.getParent();
    while (parent != null) {
      if ("label".equals(parent.getTag())) {
        return true;
      }
      parent = parent.getParent();
    }
    // Componentes Vaadin renderizam o label como filho do host.
    return element.getChildren()
        .anyMatch(child -> "label".equals(child.getTag())
            && !textRecursively(child).isBlank());
  }

  private String role(Element element) {
    String role = element.getAttribute("role");
    if (role != null && !role.isBlank()) {
      return role.trim().split("\\s+")[0];
    }
    return switch (element.getTag()) {
      case "button" -> "button";
      case "a" -> element.hasAttribute("href") ? "link" : "";
      case "img" -> "img";
      case "h1", "h2", "h3", "h4", "h5", "h6" -> "heading";
      case "input" -> inputRole(element);
      default -> BUTTON_TAGS.contains(element.getTag()) ? "button" : "";
    };
  }

  private String inputRole(Element element) {
    String type = element.getAttribute("type");
    if (type == null) {
      return "textbox";
    }
    return switch (type.toLowerCase(Locale.ROOT)) {
      case "button", "submit", "reset", "image" -> "button";
      case "checkbox" -> "checkbox";
      case "radio" -> "radio";
      case "range" -> "slider";
      case "hidden" -> "";
      default -> "textbox";
    };
  }

  private String accessibleName(Element element) {
    String labelledBy = firstNonBlank(element.getAttribute("aria-labelledby"),
        element.getProperty("accessibleNameRef", ""));
    if (!labelledBy.isBlank()) {
      String text = idText(labelledBy);
      if (!text.isBlank()) {
        return text;
      }
    }
    String ariaLabel = firstNonBlank(element.getAttribute("aria-label"),
        element.getProperty("accessibleName", ""));
    if (!ariaLabel.isBlank()) {
      return ariaLabel.trim();
    }
    // O Vaadin 25 expõe o label visível como propriedade do host.
    String label = element.getProperty("label", "");
    if (!label.isBlank()) {
      return label.trim();
    }
    String text = textForName(element);
    if (text != null && !text.isBlank()) {
      return text.trim();
    }
    if ("img".equals(element.getTag())) {
      String alt = element.getAttribute("alt");
      return alt == null ? "" : alt.trim();
    }
    if ("input".equals(element.getTag())) {
      String type = element.getAttribute("type");
      if (type != null && Set.of("submit", "button", "reset")
          .contains(type.toLowerCase(Locale.ROOT))) {
        String value = element.getAttribute("value");
        if (value != null && !value.isBlank()) {
          return value.trim();
        }
      }
    }
    String title = element.getAttribute("title");
    return title == null ? "" : title.trim();
  }

  private String idText(String idRefs) {
    return Arrays.stream(idRefs.trim().split("\\s+"))
        .map(ids::get)
        .filter(Objects::nonNull)
        .map(WcagDomChecker::textRecursively)
        .filter(Objects::nonNull)
        .collect(Collectors.joining(" ")).trim();
  }

  private static String firstNonBlank(String first, String second) {
    if (first != null && !first.isBlank()) {
      return first;
    }
    return second == null ? "" : second;
  }

  private void collectFocusable(Element element, List<Element> focusable) {
    if (element.isTextNode()) {
      return;
    }
    if (isFocusable(element)) {
      focusable.add(element);
    }
    for (int index = 0; index < element.getChildCount(); index++) {
      collectFocusable(element.getChild(index), focusable);
    }
  }

  private boolean isFocusable(Element element) {
    String tabIndex = element.getAttribute("tabindex");
    if (tabIndex != null) {
      try {
        return Integer.parseInt(tabIndex.trim()) >= 0;
      } catch (NumberFormatException ignored) {
        return false;
      }
    }
    return switch (element.getTag()) {
      case "a" -> element.hasAttribute("href");
      case "button", "select", "textarea", "vaadin-button" -> true;
      case "input" -> !"hidden".equals(element.getAttribute("type"));
      default -> false;
    };
  }

  /**
   * Texto do elemento e descendentes, sem usar o jsoup: o módulo tem uma
   * versão de jsoup anterior à exigida por {@code Element.getTextRecursively}
   * do Flow 25.4.
   */
  static String textRecursively(Element element) {
    if (element.isTextNode()) {
      String text = element.getText();
      return text == null ? "" : text;
    }
    StringBuilder text = new StringBuilder();
    for (int index = 0; index < element.getChildCount(); index++) {
      text.append(textRecursively(element.getChild(index)));
    }
    return text.toString();
  }

  /**
   * Texto que participa do nome acessível: igual a
   * {@link #textRecursively(Element)}, mas ignora os slots de helper, tooltip
   * e adornos, que não rotulam o componente.
   */
  static String textForName(Element element) {
    if (element.isTextNode()) {
      String text = element.getText();
      return text == null ? "" : text;
    }
    StringBuilder text = new StringBuilder();
    for (int index = 0; index < element.getChildCount(); index++) {
      Element child = element.getChild(index);
      if (!child.isTextNode()) {
        String slot = child.getAttribute("slot");
        if (slot != null && NON_LABEL_SLOTS.contains(slot)) {
          continue;
        }
      }
      text.append(textForName(child));
    }
    return text.toString();
  }

  private static List<String> attributes(Element element) {
    return element.getAttributeNames().collect(Collectors.toList());
  }

  private void add(Rule rule, String path, String detail) {
    violations.add(new Violation(rule, path, detail));
  }
}
