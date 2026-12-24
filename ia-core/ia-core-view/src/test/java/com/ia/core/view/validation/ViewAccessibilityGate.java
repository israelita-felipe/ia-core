package com.ia.core.view.validation;

import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.ListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.page.PageView;
import com.ia.core.view.components.page.viewModel.IPageViewModel;
import com.ia.core.view.components.properties.HasNotificationCreator;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.usecase.UseCase;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.ViewPackages;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.i18n.I18NProvider;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Gate de acessibilidade WCAG 2.2 AA das views de referência, executado pelo
 * profile Maven {@code view-conformance} (T-043 / D-10 / ADR-057).
 *
 * <p>Renderiza views representativas no Browserless Testing - uma
 * {@link PageView} com formulário e lista, o diálogo de ajuda, o diálogo de
 * exceção e uma notificação - e reprova o build quando o
 * {@link WcagDomChecker} encontra uma violação bloqueante (nível A/AA) ou o
 * {@link ViewAccessibilityValidator} reporta um erro de componente.</p>
 *
 * <p><b>Por que não axe-core:</b> o axe-core é JavaScript e depende de um
 * navegador real (DOM do cliente, layout e estilos computados). O Browserless
 * executa a UI na JVM sem motor JavaScript, e não há checker de acessibilidade
 * oficial da Vaadin nos artefatos gratuitos do módulo (o auxílio do TestBench
 * é comercial e foi removido na T-044). A escolha aprovada é, portanto,
 * asserção de DOM/ARIA sobre a árvore do servidor, documentada em
 * {@code view-conformance.md} com as exclusões justificadas.</p>
 *
 * <p>O teste {@link NegativeControl} injeta violações de propósito e prova que
 * o checker as detecta: um gate que nunca falha não seria um gate.</p>
 *
 * @author ia-core-apps
 * @since 2026-12-23
 */
@ViewPackages(packages = "com.ia.core.view.validation")
@DisplayName("Gate de acessibilidade WCAG 2.2 AA (Browserless)")
class ViewAccessibilityGate extends BrowserlessTest {

  /** Relatório da execução, anexado como evidência em view-conformance.md. */
  private static final List<String> REPORT = new ArrayList<>();

  /** Provider determinístico: devolve a própria chave, sem depender de UI. */
  private static final I18NProvider I18N = new I18NProvider() {
    @Override
    public List<Locale> getProvidedLocales() {
      return List.of(Locale.forLanguageTag("pt-BR"));
    }

    @Override
    public String getTranslation(String key, Locale locale, Object... params) {
      return key;
    }
  };

  @AfterAll
  static void writeReport() throws IOException {
    StringBuilder report = new StringBuilder("""
        # Relatório do gate de acessibilidade (ViewAccessibilityGate)

        Gerado por `ia-core-view` no profile `view-conformance` (T-043).
        Checker: `WcagDomChecker` sobre o DOM do Browserless Testing, mais
        `ViewAccessibilityValidator` nos componentes. axe-core não roda no
        Browserless (sem motor JavaScript); ver `view-conformance.md`.

        Regras verificadas e critérios WCAG:
        """);
    for (WcagDomChecker.Rule rule : WcagDomChecker.Rule.values()) {
      report.append("- ").append(rule.id()).append(" - ")
          .append(rule.wcag()).append('\n');
    }
    report.append('\n');
    REPORT.forEach(line -> report.append(line).append('\n'));
    Path file = Path.of("target", "wcag-accessibility-report.md");
    Files.createDirectories(file.getParent());
    Files.writeString(file, report.toString());
  }

  @Nested
  @DisplayName("Views representativas")
  class ReferenceViews {

    @Test
    @DisplayName("PageView com formulário e lista não tem violação WCAG A/AA")
    @UseCase(id = "UC-085", scenario = "Acessibilidade WCAG 2.2 AA",
        businessRules = {"VIW_002"})
    @SuppressWarnings("unchecked")
    void pageViewWithFormAndListHasNoWcagViolations() {
      IPageViewModel<SampleItem> viewModel = mock(IPageViewModel.class);
      when(viewModel.getType()).thenReturn(SampleItem.class);
      when(viewModel.isReadOnly()).thenReturn(false);

      ReferencePageView view = new ReferencePageView(viewModel);
      UI.getCurrent().add(view);
      findComponent(view, TabSheet.class).orElseThrow().setSelectedIndex(0);
      // O TabSheet anexa o conteúdo selecionado em beforeClientResponse.
      UI.getCurrent().getInternals().getStateTree()
          .runExecutionsBeforeClientResponse();

      assertAccessible("PageView com formulário e lista", view, 10);
    }

    @Test
    @DisplayName("Diálogo de ajuda não tem violação WCAG A/AA")
    @UseCase(id = "UC-085", scenario = "Acessibilidade WCAG 2.2 AA",
        businessRules = {"VIW_002"})
    void helpDialogHasNoWcagViolations() {
      new HelpDialogViewFactory().show("Ajuda de Teste",
          "<p>Conteúdo de ajuda para teste de acessibilidade.</p>");
      Dialog dialog = find(Dialog.class).first();

      assertAccessible("HelpDialog", dialog, 1);
    }

    @Test
    @DisplayName("Diálogo de exceção não tem violação WCAG A/AA")
    @UseCase(id = "UC-085", scenario = "Acessibilidade WCAG 2.2 AA",
        businessRules = {"VIW_002"})
    void exceptionDialogHasNoWcagViolations() {
      new TestExceptionDialogViewFactory()
          .show(new IllegalStateException("Falha ao salvar o registro"),
              "Não foi possível salvar o registro", "Detalhe técnico da falha");
      Dialog dialog = find(Dialog.class).first();

      assertAccessible("ExceptionDialog", dialog, 1);
    }

    @Test
    @DisplayName("Notificação é anunciável e não tem violação WCAG A/AA")
    @UseCase(id = "UC-085", scenario = "Acessibilidade WCAG 2.2 AA",
        businessRules = {"VIW_002"})
    void notificationHasNoWcagViolations() {
      Notification notification = new TestNotificationCreator()
          .showNotification("Registro salvo com sucesso");

      assertEquals("Registro salvo com sucesso", notification.getText(),
          "A mensagem é o conteúdo anunciado pela live region");
      assertFalse(notification.isAssertive(),
          "Notificação padrão usa aria-live=polite");
      assertAccessible("Notificação", notification, 1);
    }
  }

  @Nested
  @DisplayName("Controle negativo do gate")
  class NegativeControl {

    @Test
    @DisplayName("Botão sem rótulo acessível é detectado (o gate falha)")
    @UseCase(id = "UC-085", scenario = "Acessibilidade WCAG 2.2 AA",
        businessRules = {"VIW_002"})
    void injectedButtonWithoutAccessibleNameIsDetected() {
      Div view = new Div(new Button());

      WcagDomChecker.Result result = WcagDomChecker.check(view);

      assertFalse(result.passed(), "O gate deve falhar com botão sem nome");
      assertTrue(result.violations().stream()
              .anyMatch(v -> v.rule() == WcagDomChecker.Rule.BUTTON_NAME),
          () -> "Esperada regra button-name, obtido: "
              + format(result.violations()));
      REPORT.add("## Controle negativo: botão sem rótulo\n"
          + "- resultado: FALHA detectada, como esperado\n"
          + "- violações: " + result.violations().stream()
              .map(WcagDomChecker.Violation::describe)
              .collect(Collectors.joining("; ")));
    }

    @Test
    @DisplayName("Botão com aria-label passa")
    @UseCase(id = "UC-085", scenario = "Acessibilidade WCAG 2.2 AA",
        businessRules = {"VIW_002"})
    void buttonWithAriaLabelPasses() {
      Button button = new Button();
      button.getElement().setAttribute("aria-label", "Salvar");

      WcagDomChecker.Result result = WcagDomChecker.check(new Div(button));

      assertTrue(result.passed(), () -> format(result.violations()));
    }
  }

  /**
   * Verifica o componente com o checker de DOM e o validador de componentes,
   * registra o resultado no relatório e falha em qualquer violação.
   *
   * @param name            nome da view de referência
   * @param root            raiz renderizada
   * @param minimumElements mínimo de elementos verificados (prova que o gate
   *                        não passou por vacuidade)
   */
  private static void assertAccessible(String name, Component root,
                                       int minimumElements) {
    WcagDomChecker.Result result = WcagDomChecker.check(root);
    List<ViewAccessibilityValidator.ValidationResult> componentErrors =
        validateComponents(root);

    REPORT.add("## " + name + "\n"
        + "- elementos verificados: " + result.elementsChecked() + "\n"
        + "- violações WCAG: " + (result.violations().isEmpty() ? "0" : "\n"
            + result.violations().stream()
                .map(v -> "  - " + v.describe())
                .collect(Collectors.joining("\n"))) + "\n"
        + "- erros do ViewAccessibilityValidator: "
        + (componentErrors.isEmpty() ? "0" : componentErrors.stream()
            .map(r -> r.ruleCode + " " + r.message + " (" + r.component + ")")
            .collect(Collectors.joining("; "))));

    assertTrue(result.elementsChecked() >= minimumElements,
        () -> name + ": apenas " + result.elementsChecked()
            + " elementos verificados - o gate não pode passar por vacuidade");
    assertTrue(result.passed(), () -> name + " tem violação WCAG:\n"
        + format(result.violations()));
    assertTrue(componentErrors.isEmpty(), () -> name
        + " tem erro de acessibilidade em componente: "
        + componentErrors.stream()
            .map(r -> r.ruleCode + " " + r.message + " (" + r.component + ")")
            .collect(Collectors.joining("; ")));
  }

  private static List<ViewAccessibilityValidator.ValidationResult> validateComponents(
      Component root) {
    ViewAccessibilityValidator validator = new ViewAccessibilityValidator();
    validateComponents(root, validator);
    return validator.getResults().stream()
        .filter(result ->
            result.severity == ViewAccessibilityValidator.ValidationSeverity.ERROR)
        .toList();
  }

  private static void validateComponents(Component component,
                                         ViewAccessibilityValidator validator) {
    validator.validate(component);
    component.getChildren().forEach(child ->
        validateComponents(child, validator));
  }

  private static String format(List<WcagDomChecker.Violation> violations) {
    return violations.stream()
        .map(WcagDomChecker.Violation::describe)
        .collect(Collectors.joining("\n  ", "\n  ", ""));
  }

  private static <T extends Component> Optional<T> findComponent(
      Component root, Class<T> type) {
    if (type.isInstance(root)) {
      return Optional.of(type.cast(root));
    }
    return root.getChildren()
        .map(child -> findComponent(child, type))
        .flatMap(Optional::stream)
        .findFirst();
  }

  /** Item de exemplo das views de referência. */
  public static class SampleItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name = "";
    private String email = "";

    public SampleItem() {
    }

    public SampleItem(String name, String email) {
      this.name = name;
      this.email = email;
    }

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }

    public String getEmail() {
      return email;
    }

    public void setEmail(String email) {
      this.email = email;
    }
  }

  /** View model mínimo de lista, sem mocks, para exercitar o {@link ListView}. */
  static class SampleListViewModel implements IListViewModel<SampleItem> {

    private final PropertyChangeSupport support =
        new PropertyChangeSupport(this);

    @Override
    public Class<SampleItem> getType() {
      return SampleItem.class;
    }

    @Override
    public boolean isReadOnly() {
      return false;
    }

    @Override
    public void setReadOnly(boolean readOnly) {
      // não há estado de somente leitura nesta view de referência
    }

    @Override
    public PropertyChangeSupport getPropertyChangeSupport() {
      return support;
    }

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }
  }

  /** View model mínimo de formulário, com um modelo real para o Binder. */
  static class SampleFormViewModel implements IFormViewModel<SampleItem> {

    private final PropertyChangeSupport support =
        new PropertyChangeSupport(this);
    private SampleItem model = new SampleItem("Maria", "maria@example.com");

    @Override
    public SampleItem getModel() {
      return model;
    }

    @Override
    public void setModel(SampleItem model) {
      this.model = model;
    }

    @Override
    public boolean isReadOnly() {
      return false;
    }

    @Override
    public void setReadOnly(boolean readOnly) {
      // não há estado de somente leitura nesta view de referência
    }

    @Override
    public PropertyChangeSupport getPropertyChangeSupport() {
      return support;
    }

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }
  }

  /** Lista de referência: uma coluna e dois itens. */
  static class ReferenceListView extends ListView<SampleItem> {

    private static final long serialVersionUID = 1L;

    ReferenceListView(IListViewModel<SampleItem> viewModel) {
      super(viewModel);
      addColumn(SampleItem::getName).setHeader("Nome");
      addColumn(SampleItem::getEmail).setHeader("E-mail");
      setItems(new SampleItem("Maria", "maria@example.com"),
          new SampleItem("João", "joao@example.com"));
    }
  }

  /** Formulário de referência: dois campos rotulados e um botão. */
  static class ReferenceFormView extends FormView<SampleItem> {

    private static final long serialVersionUID = 1L;

    ReferenceFormView(IFormViewModel<SampleItem> viewModel) {
      super(viewModel, null);
    }

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }

    @Override
    public void createLayout() {
      add(new TextField("Nome"), new TextField("E-mail"),
          new Button("Salvar"));
    }
  }

  /**
   * Página de referência: toolbar de ações, formulário (filtro) e lista.
   */
  static class ReferencePageView extends PageView<SampleItem> {

    private static final long serialVersionUID = 1L;

    ReferencePageView(IPageViewModel<SampleItem> viewModel) {
      super(viewModel, null);
    }

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }

    @Override
    public IFormView<SampleItem> createFormView(
        IFormViewModel<SampleItem> formViewModel) {
      return new ReferenceFormView(formViewModel);
    }

    @Override
    public IListView<SampleItem> createListView(
        IListViewModel<SampleItem> listViewModel) {
      return new ReferenceListView(listViewModel);
    }

    @Override
    public void createListView(VerticalLayout dataWrapper) {
      dataWrapper.add(createListView(new SampleListViewModel())
          .cast(Component.class));
    }

    @Override
    protected void createFilter(HorizontalLayout wrapper) {
      wrapper.add(createFormView(new SampleFormViewModel())
          .cast(Component.class));
    }
  }

  /** Fábrica de exceção com o provider determinístico do teste. */
  static class TestExceptionDialogViewFactory extends ExceptionDialogViewFactory {

    private static final long serialVersionUID = 1L;

    @Override
    public I18NProvider getI18NProvider() {
      return I18N;
    }
  }

  /** Criador de notificação para exercitar a live region. */
  static class TestNotificationCreator implements HasNotificationCreator {
  }
}
