package com.ia.core.view.properties;

import com.ia.core.view.usecase.UseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de {@link IaTabSheet} e {@link TabSheetLevel}: profundidade máxima de
 * dois níveis de conteúdo, toolbar distinta e sem formulário, lazy-load e
 * preservação da seleção (VIW_020 / A-01, A-03, A-11).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("IaTabSheet")
class IaTabSheetTest {

  /**
   * Implementação mínima dos defaults de {@link HasTabSheetCreator}.
   */
  private final HasTabSheetCreator creator = new HasTabSheetCreator() {
  };

  @Test
  @UseCase(id = "UC-085", scenario = "Hierarquia de abas",
    businessRules = {"VIW_020"})
  @DisplayName("permite dois níveis de conteúdo e falha no terceiro")
  void shouldAllowTwoContentLevelsAndFailOnThird() {
    IaTabSheet level1 = creator.createTabSheet();
    IaTabSheet level2 = creator.createTabSheet();

    level1.addTab("detail", "Detalhe", level2);

    assertThat(level1.getLevel()).isEqualTo(TabSheetLevel.CONTAINER);
    assertThat(level2.getLevel()).isEqualTo(TabSheetLevel.DETAIL);

    IaTabSheet level3 = creator.createTabSheet();
    assertThatThrownBy(() -> level2.addTab("third", "Terceiro", level3))
      .isInstanceOf(TabSheetHierarchyException.class)
      .hasMessageContaining("nível 3");
    assertThat(level2.getTabCount()).isZero();
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Hierarquia de abas",
    businessRules = {"VIW_020"})
  @DisplayName("revalida a árvore ao aninhar um TabSheet que já tem filhos")
  void shouldRevalidateExistingTreeWhenNested() {
    IaTabSheet level1 = creator.createTabSheet();
    IaTabSheet level2 = creator.createTabSheet();
    IaTabSheet level3 = creator.createTabSheet();
    level2.addTab("third", "Terceiro", level3);

    assertThat(level3.getLevel()).isEqualTo(TabSheetLevel.DETAIL);
    assertThatThrownBy(() -> level1.addTab("detail", "Detalhe", level2))
      .isInstanceOf(TabSheetHierarchyException.class);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Hierarquia de abas",
    businessRules = {"VIW_020"})
  @DisplayName("toolbar não conta como nível de conteúdo")
  void shouldNotCountToolbarAsContentLevel() {
    IaTabSheet toolbar = creator.createToolBarTabSheet();
    IaTabSheet level1 = creator.createTabSheet();
    IaTabSheet level2 = creator.createTabSheet();

    toolbar.addTab("actions", "Ações", level1);
    level1.addTab("detail", "Detalhe", level2);

    assertThat(level1.getLevel()).isEqualTo(TabSheetLevel.CONTAINER);
    assertThat(level2.getLevel()).isEqualTo(TabSheetLevel.DETAIL);

    IaTabSheet level3 = creator.createTabSheet();
    assertThatThrownBy(() -> level2.addTab("third", "Terceiro", level3))
      .isInstanceOf(TabSheetHierarchyException.class);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Hierarquia de abas",
    businessRules = {"VIW_020"})
  @DisplayName("encontra TabSheet aninhado dentro de um wrapper")
  void shouldFindTabSheetInsideWrapper() {
    IaTabSheet level1 = creator.createTabSheet();
    Div wrapper = new Div();
    IaTabSheet level2 = creator.createTabSheet();
    wrapper.add(level2);

    level1.addTab("detail", "Detalhe", wrapper);

    assertThat(level2.getLevel()).isEqualTo(TabSheetLevel.DETAIL);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Hierarquia de abas",
    businessRules = {"VIW_020"})
  @DisplayName("valida conteúdo adicionado depois do aninhamento")
  void shouldValidateLateContentInsideNestedTree() {
    IaTabSheet level1 = creator.createTabSheet();
    FormLayout layout = new FormLayout();
    level1.addTab("detail", "Detalhe", layout);

    IaTabSheet level2 = creator.createTabSheet();
    layout.add(level2);
    IaTabSheet level3 = creator.createTabSheet();

    assertThatThrownBy(() -> level2.addTab("third", "Terceiro", level3))
      .isInstanceOf(TabSheetHierarchyException.class)
      .hasMessageContaining("nível 3");
    assertThat(level2.getLevel()).isEqualTo(TabSheetLevel.DETAIL);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Hierarquia de abas",
    businessRules = {"VIW_020"})
  @DisplayName("toolbar tem variante própria e recusa conteúdo de formulário")
  void shouldApplyToolbarVariantAndRejectFormContent() {
    IaTabSheet toolbar = creator.createToolBarTabSheet();

    assertThat(toolbar.isToolbar()).isTrue();
    assertThat(toolbar.getLevel()).isEqualTo(TabSheetLevel.TOOLBAR);
    assertThat(toolbar.getElement().getClassList())
      .contains(IaTabSheet.TOOLBAR_CSS_CLASS);

    toolbar.addTab("new", "Novo", new Button("Novo"));

    assertThatThrownBy(() -> toolbar.addTab("field", "Campo", new TextField()))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessageContaining("formulário");
    assertThatThrownBy(() -> toolbar.addTab("form", "Formulário",
      new FormLayout()))
      .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Hierarquia de abas",
    businessRules = {"VIW_020"})
  @DisplayName("aba de conteúdo aceita formulário")
  void shouldAcceptFormContentInContentTab() {
    IaTabSheet content = creator.createTabSheet();

    content.addTab("form", "Formulário", new TextField());

    assertThat(content.getTabCount()).isEqualTo(1);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Seleção preservada e lazy-load",
    businessRules = {"VIW_020"})
  @DisplayName("carrega o conteúdo lazy somente na primeira seleção")
  void shouldLazyLoadContentOnFirstSelection() {
    AtomicInteger loads = new AtomicInteger();
    IaTabSheet sheet = creator.createTabSheet();
    sheet.addTab("first", "Primeiro", new Span("Primeiro"));
    Tab lazyTab = creator.createLazyTab(sheet, "second", "Segundo", () -> {
      loads.incrementAndGet();
      return new Span("Conteúdo carregado");
    });

    assertThat(loads).hasValue(0);

    sheet.setSelectedTab(lazyTab);
    assertThat(loads).hasValue(1);
    assertThat(((Div) sheet.getComponent(lazyTab)).getChildren())
      .hasSize(1);

    sheet.setSelectedTab(sheet.getTabAt(0));
    sheet.setSelectedTab(lazyTab);
    assertThat(loads).hasValue(1);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Seleção preservada e lazy-load",
    businessRules = {"VIW_020"})
  @DisplayName("restaura a aba selecionada após recriar as abas por chave")
  void shouldRestoreSelectedTabAfterRebuildByKey() {
    IaTabSheet sheet = creator.createTabSheet();
    sheet.addTab("first", "Primeiro", new Span("Primeiro"));
    Tab second = sheet.addTab("second", "Segundo", new Span("Segundo"));
    sheet.setSelectedTab(second);

    sheet.removeAll();
    assertThat(sheet.getSelectedTab()).isNull();

    sheet.addTab("first", "Primeiro", new Span("Primeiro"));
    sheet.addTab("second", "Segundo", new Span("Segundo"));

    assertThat(sheet.getSelectedTab().getLabel()).isEqualTo("Segundo");
    assertThat(sheet.getSelectedKey()).contains("second");
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Seleção preservada e lazy-load",
    businessRules = {"VIW_020"})
  @DisplayName("restaura a aba selecionada após recriar por rótulo")
  void shouldRestoreSelectedTabAfterRebuildByLabel() {
    IaTabSheet sheet = creator.createTabSheet();
    sheet.add(new Tab("Primeiro"), new Span("Primeiro"));
    Tab second = sheet.add(new Tab("Segundo"), new Span("Segundo"));
    sheet.setSelectedTab(second);

    sheet.removeAll();
    sheet.add(new Tab("Primeiro"), new Span("Primeiro"));
    sheet.add(new Tab("Segundo"), new Span("Segundo"));

    assertThat(sheet.getSelectedTab().getLabel()).isEqualTo("Segundo");
  }
}
