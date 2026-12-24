package com.ia.core.view.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ia.core.view.components.editor.formEditor.IFormEditorView;
import com.ia.core.view.components.editor.formEditor.viewModel.IFormEditorViewModel;
import com.ia.core.view.components.filter.ISearchRequestView;
import com.ia.core.view.components.filter.viewModel.ISearchRequestViewModel;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.ListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.page.IPageView;
import com.ia.core.view.components.page.PageView;
import com.ia.core.view.components.page.viewModel.IPageViewModel.PageAction;
import com.ia.core.view.components.properties.ViewVariant;
import com.ia.core.view.theme.LumoThemeStrategy;
import com.ia.core.view.usecase.UseCase;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaConstructorCall;
import com.tngtech.archunit.core.domain.JavaFieldAccess;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.dom.Style;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Serializable;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Regras arquiteturais da camada view, executadas com ArchUnit (T-042).
 *
 * <p>Rastreabilidade: UC-085, RN-VIEW-001, TC-CDU085-005, D-09 do design da
 * change {@code ia-core-view-ui-standardization}. ArchUnit é Apache 2.0 e foi
 * aprovado pelo usuário em 2026-12-23.
 *
 * <h2>Regras</h2>
 * <ol>
 *   <li><b>R1</b> - classes concretas cujo nome termina em {@code PageView},
 *   {@code FormView} ou {@code ListView} são assignáveis a {@link IPageView},
 *   {@link IFormView} ou {@link IListView} (estendem a classe base).</li>
 *   <li><b>R2</b> - nenhum construtor de componente Vaadin coberto por fábrica
 *   {@code Has*Creator} é chamado fora dos pacotes de infraestrutura
 *   permitidos ({@code com.ia.core.view.components.properties..} e
 *   {@code com.ia.core.view.components.dialog..}).</li>
 *   <li><b>R3</b> - nenhuma chamada de estilo inline
 *   ({@code Element.getStyle()} ou métodos de {@link Style}) nas views.</li>
 *   <li><b>R4</b> - classes base compartilhadas não referenciam constantes
 *   {@code LUMO_*} de variantes nativas, exceto {@link ViewVariant} (a
 *   abstração autorizada) e {@link LumoThemeStrategy} (infraestrutura do tema
 *   Lumo).</li>
 * </ol>
 *
 * <h2>Escopo da importação</h2>
 *
 * <p>As regras rodam sobre os arquivos {@code target/classes} de todos os
 * módulos {@code ia-core-*-view} já compilados no reator, achados ao lado deste
 * módulo. Assim, a execução padrão
 * ({@code ./mvnw -o -pl ia-core-view test -Dtest=ViewArchitectureTest}) valida
 * o ia-core-view e, quando os demais módulos view estão compilados, também as
 * views de aplicação. Em um checkout limpo onde só o ia-core-view foi
 * compilado, os módulos ausentes são registrados no log e ignorados - a regra
 * continua valendo para o ia-core-view e nunca falha por ausência de um módulo
 * que o reator não compilou.
 *
 * <h2>Baseline documentado</h2>
 *
 * <p>Uma violação aceita é registrada item a item em
 * {@code *_BASELINE}, com a classe e a justificativa, nunca em bloco. O teste
 * {@link Baseline} falha quando uma entrada do baseline deixa de violar a
 * regra: a dívida corrigida deve ser removida do mapa (ratchet), como no
 * baseline do profile {@code view-conformance}. Ver também
 * {@code ia-core-view/view-conformance.md}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Arquitetura da camada view (ArchUnit)")
class ViewArchitectureTest {

  /**
   * Pacotes de infraestrutura onde a criação crua de componentes é a
   * responsabilidade da própria camada (fábricas e criadores).
   */
  private static final String[] INFRASTRUCTURE_PACKAGES = {
      "com.ia.core.view.components.properties..",
      "com.ia.core.view.components.dialog.."
  };

  /**
   * Componentes Vaadin que possuem fábrica {@code Has*Creator} em
   * {@code com.ia.core.view.components.properties}; views concretas devem
   * criá-los pela fábrica (D-04 / VIW_006).
   *
   * <p>Componentes sem fábrica (layouts, {@code Span}, {@code Div}, diálogos
   * nativos) não entram nesta lista: a obrigatoriedade de fábrica só existe
   * quando ela existe. Criar as fábricas restantes é escopo das tasks T-021 e
   * T-024.
   */
  private static final List<Class<? extends Component>> FACTORY_COMPONENTS = List.of(
      Badge.class, Button.class, Checkbox.class, CheckboxGroup.class,
      ComboBox.class, DatePicker.class, DateTimePicker.class,
      Notification.class, NumberField.class, PasswordField.class, TextArea.class,
      TextField.class, Upload.class);

  /**
   * Baseline R1: classes concretas terminadas em View que ainda não estendem a
   * base correspondente. Cada entrada tem a dívida e o dono da correção.
   */
  private static final Map<String, String> R1_BASELINE = new LinkedHashMap<>();

  static {
    R1_BASELINE.put(
        "com.ia.core.view.components.layout.homePage.DefaultHomePageView",
        "Página inicial (rota /) é um placeholder de layout, não uma página "
            + "CRUD; mesma dívida do baseline do profile view-conformance "
            + "(COMPONENT). Correção exige a anatomia de T-024.");
    R1_BASELINE.put(
        "com.ia.core.llm.view.construcao.page.ConstrucaoPageView",
        "View de ferramenta LLM sobre VerticalLayout em vez de PageView; "
            + "refatoração de abas/anatomia pertence a T-035/T-024, fora do "
            + "escopo de T-042.");
    R1_BASELINE.put(
        "com.ia.core.llm.view.dialogo.page.DialogoPageView",
        "View de ferramenta LLM sobre VerticalLayout em vez de PageView; "
            + "refatoração de abas/anatomia pertence a T-035/T-024, fora do "
            + "escopo de T-042.");
    R1_BASELINE.put(
        "com.ia.core.llm.view.validacao.page.ValidacaoPageView",
        "View de ferramenta LLM sobre VerticalLayout em vez de PageView; "
            + "refatoração de abas/anatomia pertence a T-035/T-024, fora do "
            + "escopo de T-042.");
  }

  /**
   * Baseline R2: classes que ainda instanciam componentes com fábrica fora dos
   * pacotes de infraestrutura.
   */
  private static final Map<String, String> R2_BASELINE = new LinkedHashMap<>();

  static {
    R2_BASELINE.put(
        "com.ia.core.view.components.textArea.RichTextArea",
        "Subclasse de TextArea na biblioteca base: o próprio componente é "
            + "infraestrutura de campo; revisar o contrato em T-024.");
    R2_BASELINE.put(
        "com.ia.core.view.help.HelpOnlineComponent",
        "Infraestrutura de ajuda da biblioteca base; o Button interno será "
            + "migrado com a anatomia de diálogos em T-024.");
    R2_BASELINE.put(
        "com.ia.core.view.components.attachment.list.AttachmentListView",
        "Lista base de anexos; o botão de download acompanha a anatomia de "
            + "página/lista de T-024/T-036.");
    R2_BASELINE.put(
        "com.ia.core.view.components.configuracao.page.ConfigurationTabView",
        "Componente interno de ConfigurationPageView; reorganização prevista "
            + "em T-035.");
    R2_BASELINE.put(
        "com.ia.core.view.components.filter.FilterRequestView",
        "View de filtro da biblioteca base; migração de botões pertence a "
            + "T-024/T-036.");
    R2_BASELINE.put(
        "com.ia.core.view.components.filter.SearchRequestView",
        "View de busca da biblioteca base; migração de botões pertence a "
            + "T-024/T-036.");
    R2_BASELINE.put(
        "com.ia.core.security.view.role.form.RoleFormView",
        "CheckboxGroup criado diretamente; T-023 migrou os criadores "
            + "disponíveis na época e não cobriu CheckboxGroup. Correção na "
            + "view de segurança está fora do escopo de T-042.");
    R2_BASELINE.put(
        "com.ia.core.security.view.user.form.UserFormView",
        "CheckboxGroup criado diretamente; T-023 migrou os criadores "
            + "disponíveis na época e não cobriu CheckboxGroup. Correção na "
            + "view de segurança está fora do escopo de T-042.");
  }

  /**
   * Baseline R3: chamadas de estilo inline aceitas.
   */
  private static final Map<String, String> R3_BASELINE = new LinkedHashMap<>();

  /**
   * Classes ainda compiladas em {@code target/classes} de algum módulo view.
   */
  private static JavaClasses productionClasses;

  /**
   * Importa as classes de produção uma única vez por execução.
   */
  @BeforeAll
  static void importProductionClasses() {
    productionClasses = importViewModules();
  }

  /**
   * Importa as classes principais do ia-core-view e dos módulos view vizinhos
   * que já foram compilados no reator.
   *
   * @return classes de produção
   */
  private static JavaClasses importViewModules() {
    Path moduleDir = Path.of(System.getProperty("user.dir"))
        .toAbsolutePath().normalize();
    Set<Path> roots = new LinkedHashSet<>();
    Path ownClasses = moduleDir.resolve("target/classes");
    if (!Files.isDirectory(ownClasses)) {
      throw new IllegalStateException("target/classes ausente em " + moduleDir);
    }
    roots.add(ownClasses);
    Path reactorDir = moduleDir.getParent();
    if (reactorDir != null && Files.isDirectory(reactorDir)) {
      try (Stream<Path> modules = Files.list(reactorDir)) {
        modules.filter(Files::isDirectory)
            .filter(dir -> dir.getFileName().toString().matches("ia-core-.*-view"))
            .map(dir -> dir.resolve("target/classes"))
            .filter(Files::isDirectory)
            .sorted()
            .forEach(roots::add);
      } catch (IOException exception) {
        throw new UncheckedIOException(exception);
      }
    }
    System.out.println("[ViewArchitectureTest] módulos view importados:");
    roots.forEach(root -> System.out.println("  - " + root));
    return new ClassFileImporter()
        .importPaths(roots.toArray(Path[]::new));
  }

  private static DescribedPredicate<JavaClass> concreteClass() {
    return DescribedPredicate.describe(
        "classe concreta (não abstrata, interface, enum ou anotação)",
        javaClass -> !javaClass.getModifiers().contains(JavaModifier.ABSTRACT));
  }

  private static DescribedPredicate<JavaClass> notInBaseline(
      Map<String, String> baseline) {
    return DescribedPredicate.describe(
        "fora do baseline documentado",
        javaClass -> !baseline.containsKey(javaClass.getName()));
  }

  private static ArchRule pageViewsExtendBase(Map<String, String> baseline) {
    return classes()
        .that(concreteClass())
        .and().haveSimpleNameEndingWith("PageView")
        .and(notInBaseline(baseline))
        .should().beAssignableTo(IPageView.class)
        .because("views concretas de página estendem PageView/IPageView "
            + "(ADR-101 / VIW_005)");
  }

  private static ArchRule formViewsExtendBase(Map<String, String> baseline) {
    return classes()
        .that(concreteClass())
        .and().haveSimpleNameEndingWith("FormView")
        .and(notInBaseline(baseline))
        .should().beAssignableTo(IFormView.class)
        .because("views concretas de formulário estendem FormView/IFormView "
            + "(ADR-101 / VIW_005)");
  }

  private static ArchRule listViewsExtendBase(Map<String, String> baseline) {
    return classes()
        .that(concreteClass())
        .and().haveSimpleNameEndingWith("ListView")
        .and(notInBaseline(baseline))
        .should().beAssignableTo(IListView.class)
        .because("views concretas de lista estendem ListView/IListView "
            + "(ADR-101 / VIW_005)");
  }

  private static ArchRule componentsOnlyFromFactories(
      Map<String, String> baseline) {
    DescribedPredicate<JavaConstructorCall> factoryComponentConstructor =
        DescribedPredicate.describe(
            "construtor de componente Vaadin com fábrica Has*Creator",
            call -> FACTORY_COMPONENTS.stream()
                .anyMatch(type -> call.getTargetOwner().isAssignableTo(type)));
    return noClasses()
        .that().areAssignableTo(Component.class)
        .and(concreteClass())
        .and().resideOutsideOfPackages(INFRASTRUCTURE_PACKAGES)
        .and(notInBaseline(baseline))
        .should().callConstructorWhere(factoryComponentConstructor)
        .because("componentes com fábrica Has*Creator são criados pela fábrica, "
            + "nunca com `new` na view (D-04 / VIW_006)");
  }

  private static ArchRule noInlineStyles(Map<String, String> baseline) {
    DescribedPredicate<JavaMethodCall> inlineStyleMutation =
        DescribedPredicate.describe(
            "chamada de estilo inline (Element.getStyle() ou método de Style)",
            call -> {
              boolean styleAccessor =
                  "getStyle".equals(call.getTarget().getName());
              boolean styleMethod =
                  call.getTargetOwner().isAssignableTo(Style.class);
              return styleAccessor || styleMethod;
            });
    return noClasses()
        .that(notInBaseline(baseline))
        .should().callMethodWhere(inlineStyleMutation)
        .because("estilos vivem em classes CSS do tema, aplicadas por "
            + "addClassName (ADR-056 / D-06 / VIW_018)");
  }

  private static ArchRule noLumoConstantsInSharedBase() {
    DescribedPredicate<JavaFieldAccess> lumoConstant =
        DescribedPredicate.describe(
            "acesso a constante LUMO_* de variante nativa",
            access -> access.getTarget().getName().startsWith("LUMO_"));
    return noClasses()
        .that().resideInAPackage("com.ia.core.view..")
        .and().doNotHaveFullyQualifiedName(ViewVariant.class.getName())
        .and().doNotHaveFullyQualifiedName(LumoThemeStrategy.class.getName())
        .should().accessFieldWhere(lumoConstant)
        .because("classes base compartilhadas usam ViewVariant/HasViewVariants; "
            + "ViewVariant é a abstração autorizada e LumoThemeStrategy é a "
            + "infraestrutura do tema Lumo (D-05 / VIW_013)");
  }

  /**
   * Avalia uma regra sobre classes de teste dedicadas.
   *
   * @param rule    regra avaliada
   * @param classes classes de fixture
   * @return classes importadas
   */
  private static JavaClasses importFixtures(Class<?>... classes) {
    return new ClassFileImporter().importClasses(classes);
  }

  private static void assertRulePasses(ArchRule rule, Class<?>... fixtures) {
    assertThatCode(() -> rule.check(importFixtures(fixtures)))
        .doesNotThrowAnyException();
  }

  private static void assertRuleFails(ArchRule rule, Class<?>... fixtures) {
    assertThatThrownBy(() -> rule.check(importFixtures(fixtures)))
        .isInstanceOf(AssertionError.class);
  }

  /**
   * Garante que cada entrada do baseline ainda corresponde a uma violação
   * real; entradas obsoletas devem ser removidas (ratchet).
   *
   * <p>Uma entrada de um módulo que não foi compilado nesta execução é
   * ignorada com registro no log: a importação de módulos vizinhos é
   * best-effort (ver Javadoc da classe).
   */
  private static void assertBaselineStillViolates(
      ArchRule ruleWithoutBaseline, Map<String, String> baseline) {
    for (Map.Entry<String, String> entry : baseline.entrySet()) {
      JavaClasses singleClass = productionClasses.that(
          DescribedPredicate.describe("classe do baseline",
              javaClass -> javaClass.getName().equals(entry.getKey())));
      if (singleClass.isEmpty()) {
        System.out.println("[ViewArchitectureTest] baseline ignorado: "
            + entry.getKey() + " não foi importado (módulo não compilado): "
            + entry.getValue());
        continue;
      }
      assertThatThrownBy(() -> ruleWithoutBaseline.check(singleClass))
          .as("entrada do baseline ainda viola a regra: %s (%s)",
              entry.getKey(), entry.getValue())
          .isInstanceOf(AssertionError.class);
    }
  }

  @Nested
  @DisplayName("R1 - views concretas estendem a classe base")
  class R1 {

    @Test
    @UseCase(id = "UC-085", scenario = "Views concretas estendem a base",
        businessRules = {"VIW_005"})
    @DisplayName("o código de produção cumpre R1")
    void productionCodeComplies() {
      pageViewsExtendBase(R1_BASELINE).check(productionClasses);
      formViewsExtendBase(R1_BASELINE).check(productionClasses);
      listViewsExtendBase(R1_BASELINE).check(productionClasses);
    }

    @Test
    @DisplayName("aceita uma view concreta que estende a base")
    void acceptsViewExtendingBase() {
      assertRulePasses(pageViewsExtendBase(Map.of()), ConformingPageView.class);
      assertRulePasses(formViewsExtendBase(Map.of()), ConformingFormView.class);
      assertRulePasses(listViewsExtendBase(Map.of()), ConformingListView.class);
    }

    @Test
    @DisplayName("rejeita uma view concreta que não estende a base")
    void rejectsViewNotExtendingBase() {
      assertRuleFails(pageViewsExtendBase(Map.of()), OrphanPageView.class);
      assertRuleFails(formViewsExtendBase(Map.of()), OrphanFormView.class);
      assertRuleFails(listViewsExtendBase(Map.of()), OrphanListView.class);
    }
  }

  @Nested
  @DisplayName("R2 - componentes com fábrica são criados pela fábrica")
  class R2 {

    @Test
    @UseCase(id = "UC-085", scenario = "Componentes criados pelas fábricas",
        businessRules = {"VIW_006"})
    @DisplayName("o código de produção cumpre R2")
    void productionCodeComplies() {
      componentsOnlyFromFactories(R2_BASELINE).check(productionClasses);
    }

    @Test
    @DisplayName("aceita view concreta que não instancia componente cru")
    void acceptsViewWithoutRawComponent() {
      assertRulePasses(componentsOnlyFromFactories(Map.of()), CleanView.class);
    }

    @Test
    @DisplayName("rejeita view concreta que instancia componente cru")
    void rejectsViewWithRawComponent() {
      assertRuleFails(componentsOnlyFromFactories(Map.of()), RawButtonView.class);
    }
  }

  @Nested
  @DisplayName("R3 - nenhum estilo inline")
  class R3 {

    @Test
    @UseCase(id = "UC-085", scenario = "Estilo CSS-first",
        businessRules = {"VIW_018"})
    @DisplayName("o código de produção cumpre R3")
    void productionCodeComplies() {
      noInlineStyles(R3_BASELINE).check(productionClasses);
    }

    @Test
    @DisplayName("aceita view que aplica classe CSS")
    void acceptsCssClass() {
      assertRulePasses(noInlineStyles(Map.of()), CssClassView.class);
    }

    @Test
    @DisplayName("rejeita view que altera estilo inline")
    void rejectsInlineStyle() {
      assertRuleFails(noInlineStyles(Map.of()), InlineStyleView.class);
    }
  }

  @Nested
  @DisplayName("R4 - variantes agnósticas de tema nas classes base")
  class R4 {

    @Test
    @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
        businessRules = {"VIW_013"})
    @DisplayName("o código de produção cumpre R4")
    void productionCodeComplies() {
      noLumoConstantsInSharedBase().check(productionClasses);
    }

    @Test
    @DisplayName("aceita classe base que usa ViewVariant")
    void acceptsViewVariant() {
      assertRulePasses(noLumoConstantsInSharedBase(), VariantAbstraction.class);
    }

    @Test
    @DisplayName("rejeita classe base que referencia LUMO_*")
    void rejectsLumoConstant() {
      assertRuleFails(noLumoConstantsInSharedBase(), LumoLeak.class);
    }
  }

  @Nested
  @DisplayName("Baseline")
  class Baseline {

    @Test
    @DisplayName("cada entrada do baseline ainda viola a regra (ratchet)")
    void entriesStillViolate() throws ClassNotFoundException {
      assertBaselineStillViolates(pageViewsExtendBase(Map.of()), R1_BASELINE);
      assertBaselineStillViolates(formViewsExtendBase(Map.of()), R1_BASELINE);
      assertBaselineStillViolates(listViewsExtendBase(Map.of()), R1_BASELINE);
      assertBaselineStillViolates(componentsOnlyFromFactories(Map.of()),
          R2_BASELINE);
      assertBaselineStillViolates(noInlineStyles(Map.of()), R3_BASELINE);
    }
  }

  /*
   * ==========================================================================
   * Fixtures: classes dedicadas, importadas apenas pelo teste da própria regra.
   * Nunca entram na importação de produção (target/classes).
   * ==========================================================================
   */

  /** R1 conforme: view concreta de página que estende a base. */
  static class ConformingPageView extends PageView<Serializable> {

    ConformingPageView() {
      super(null, null);
    }

    @Override
    public void addAction(PageAction<Serializable> action) {
      // fixture: sem comportamento
    }

    @Override
    public void addActions(Collection<PageAction<Serializable>> actions) {
      // fixture: sem comportamento
    }

    @Override
    public TabSheet createToolBar() {
      return null;
    }

    @Override
    public Collection<PageAction<Serializable>> createDefaultPageActions() {
      return List.of();
    }

    @Override
    public IFormEditorView<Serializable> createEditorView(
        IFormEditorViewModel<Serializable> viewModel) {
      return null;
    }

    @Override
    public ISearchRequestView createFilter(
        ISearchRequestViewModel searchViewModel) {
      return null;
    }

    @Override
    public IFormView<Serializable> createFormView(
        IFormViewModel<Serializable> formViewModel) {
      return null;
    }

    @Override
    public IListView<Serializable> createListView(
        IListViewModel<Serializable> listViewModel) {
      return null;
    }

    @Override
    public boolean refreshAction(PageAction<Serializable> action) {
      return false;
    }

    @Override
    public void refreshButtons() {
      // fixture: sem comportamento
    }

    @Override
    public void showFilter() {
      // fixture: sem comportamento
    }
  }

  /** R1 conforme: view concreta de formulário que estende a base. */
  static class ConformingFormView extends FormView<Serializable> {

    ConformingFormView() {
      super(null, null);
    }
  }

  /** R1 conforme: view concreta de lista que estende a base. */
  static class ConformingListView extends ListView<Serializable> {

    ConformingListView() {
      super(null);
    }
  }

  /** R1 violadora: termina em PageView mas não é uma IPageView. */
  static class OrphanPageView extends Div {
  }

  /** R1 violadora: termina em FormView mas não é uma IFormView. */
  static class OrphanFormView extends Div {
  }

  /** R1 violadora: termina em ListView mas não é uma IListView. */
  static class OrphanListView extends Div {
  }

  /** R2 conforme: view concreta sem instanciação de componente cru. */
  static class CleanView extends Div {

    CleanView() {
      addClassName("ia-clean-view");
    }
  }

  /** R2 violadora: view concreta instancia um Button fora das fábricas. */
  static class RawButtonView extends Div {

    RawButtonView() {
      add(new Button("Ação"));
    }
  }

  /** R3 conforme: view que aplica apenas classes CSS. */
  static class CssClassView extends Div {

    CssClassView() {
      addClassName("ia-css-first");
    }
  }

  /** R3 violadora: view que altera o estilo inline. */
  static class InlineStyleView extends Div {

    InlineStyleView() {
      getStyle().set("color", "red");
    }
  }

  /** R4 conforme: classe base que usa a abstração de variantes. */
  static class VariantAbstraction {

    private final Object variant = ViewVariant.ERROR;
  }

  /** R4 violadora: classe base que referencia uma constante LUMO_*. */
  static class LumoLeak {

    private final Object variant = NotificationVariant.LUMO_ERROR;
  }
}
