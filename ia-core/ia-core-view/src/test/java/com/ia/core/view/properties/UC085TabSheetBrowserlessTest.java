package com.ia.core.view.properties;

import com.ia.core.view.usecase.UseCase;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.tabs.Tab;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Teste Browserless de abas da {@link IaTabSheet} (T-047): cobre as regras
 * A-01 (profundidade m&aacute;xima 2 n&iacute;veis de conte&uacute;do),
 * A-09 (mobile < 640 px, scroll horizontal), A-11 (preserva&ccedil;&atilde;o
 * de sele&ccedil;&atilde;o e lazy-load) e A-12 (acessibilidade nativa e
 * navega&ccedil;&atilde;o por teclado) da diretriz de abas
 * (docs/design-system/tabs.md).
 *
 * <p>O Browserless Testing roda na JVM sem navegador real, portanto n&atilde;o
 * despacha eventos de teclado reais. A valida&ccedil;&atilde;o de teclado
 * (setas/Home/End/Enter/Espa&ccedil;o) &eacute; feita pela inspe&ccedil;&atilde;o
 * da estrutura de componentes e das declara&ccedil;&otilde;es CSS que habilitam
 * a navega&ccedil;&atilde;o por teclado, com coment&aacute;rio sobre a limita&ccedil;&atilde;o.
 *
 * @author Israel Ara&uacute;jo
 * @since 1.0.0
 */
class UC085TabSheetBrowserlessTest extends BrowserlessTest {

  private static final String THEME_PATH = "/META-INF/resources/themes/core/";

  // ========================================================================
  // A-01: Limite de profundidade m&aacute;xima de 2 n&iacute;veis de conte&uacute;do
  // ========================================================================

  @Test
  @UseCase(id = "UC-085", scenario = "A-01: Limite de profundidade - n&iacute;vel 1 com n&iacute;vel 2",
    businessRules = {"VIW_020"})
  @DisplayName("A-01 sucesso: permite TabSheet n&iacute;vel 1 com conte&uacute;do n&iacute;vel 2")
  void shouldAllowLevel1WithLevel2Content() {
    HasTabSheetCreator creator = new HasTabSheetCreator() {};
    IaTabSheet level1 = creator.createTabSheet();
    IaTabSheet level2 = creator.createTabSheet();

    level1.addTab("detail", "Detalhe", level2);

    assertThat(level1.getLevel()).isEqualTo(TabSheetLevel.CONTAINER);
    assertThat(level2.getLevel()).isEqualTo(TabSheetLevel.DETAIL);
    assertThat(level1.getTabCount()).isEqualTo(1);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "A-01: Limite de profundidade - terceiro n&iacute;vel rejeitado",
    businessRules = {"VIW_020"})
  @DisplayName("A-01 falha: injetar n&iacute;vel 3 de conte&uacute;do lan&ccedil;a TabSheetHierarchyException")
  void shouldRejectThirdContentLevel() {
    HasTabSheetCreator creator = new HasTabSheetCreator() {};
    IaTabSheet level1 = creator.createTabSheet();
    IaTabSheet level2 = creator.createTabSheet();
    level1.addTab("detail", "Detalhe", level2);

    IaTabSheet level3 = creator.createTabSheet();
    assertThatThrownBy(() -> level2.addTab("third", "Terceiro", level3))
      .isInstanceOf(TabSheetHierarchyException.class)
      .hasMessageContaining("nível 3");
    assertThat(level2.getTabCount()).isZero();
  }

  // ========================================================================
  // A-11: Preserva&ccedil;&atilde;o de sele&ccedil;&atilde;o
  // ========================================================================

  @Test
  @UseCase(id = "UC-085", scenario = "A-11: Preserva&ccedil;&atilde;o de sele&ccedil;&atilde;o - restaura ap&oacute;s recriar",
    businessRules = {"VIW_020"})
  @DisplayName("A-11 sucesso: sele&ccedil;&atilde;o restaurada ap&oacute;s removeAll + readd mesma chave")
  void shouldRestoreSelectionAfterRebuild() {
    HasTabSheetCreator creator = new HasTabSheetCreator() {};
    IaTabSheet sheet = creator.createTabSheet();
    sheet.addTab("first", "Primeiro", new Span("Primeiro"));
    Tab second = sheet.addTab("second", "Segundo", new Span("Segundo"));
    sheet.setSelectedTab(second);

    assertThat(sheet.getSelectedTab()).isEqualTo(second);
    assertThat(sheet.getSelectedKey()).hasValue("second");

    sheet.removeAll();
    assertThat(sheet.getSelectedTab()).isNull();

    sheet.addTab("first", "Primeiro", new Span("Primeiro"));
    sheet.addTab("second", "Segundo", new Span("Segundo"));

    assertThat(sheet.getSelectedTab().getLabel()).isEqualTo("Segundo");
    assertThat(sheet.getSelectedKey()).hasValue("second");
  }

  @Test
  @UseCase(id = "UC-085", scenario = "A-11: Preserva&ccedil;&atilde;o de sele&ccedil;&atilde;o - chaves diferentes n&atilde;o restauram",
    businessRules = {"VIW_020"})
  @DisplayName("A-11 falha: chaves diferentes ap&oacute;s recriar n&atilde;o restauram sele&ccedil;&atilde;o anterior")
  void shouldNotRestoreSelectionWhenKeysChange() {
    HasTabSheetCreator creator = new HasTabSheetCreator() {};
    IaTabSheet sheet = creator.createTabSheet();
    sheet.addTab("first", "Primeiro", new Span("Primeiro"));
    Tab second = sheet.addTab("second", "Segundo", new Span("Segundo"));
    sheet.setSelectedTab(second);

    sheet.removeAll();
    sheet.addTab("first", "Primeiro", new Span("Primeiro"));
    sheet.addTab("third", "Terceiro", new Span("Terceiro"));

    // A sele&ccedil;&atilde;o anterior ("second") n&atilde;o &eacute; restaurada porque a chave n&atilde;o existe mais
    assertThat(sheet.getSelectedTab().getLabel()).isEqualTo("Primeiro");
    assertThat(sheet.getSelectedKey()).hasValue("first");
  }

  // ========================================================================
  // A-11: Lazy-load
  // ========================================================================

  @Test
  @UseCase(id = "UC-085", scenario = "A-11: Lazy-load - conte&uacute;do criado apenas na primeira sele&ccedil;&atilde;o",
    businessRules = {"VIW_020"})
  @DisplayName("A-11 sucesso: conte&uacute;do lazy carregado s&oacute; na primeira sele&ccedil;&atilde;o")
  void shouldLazyLoadContentOnFirstSelection() {
    AtomicInteger loads = new AtomicInteger();
    HasTabSheetCreator creator = new HasTabSheetCreator() {};
    IaTabSheet sheet = creator.createTabSheet();
    sheet.addTab("first", "Primeiro", new Span("Primeiro"));
    Tab lazyTab = creator.createLazyTab(sheet, "second", "Segundo", () -> {
      loads.incrementAndGet();
      return new Span("Conte&uacute;do carregado");
    });

    assertThat(loads).hasValue(0);

    sheet.setSelectedTab(lazyTab);
    assertThat(loads).hasValue(1);

    sheet.setSelectedTab(sheet.getTabAt(0));
    sheet.setSelectedTab(lazyTab);
    assertThat(loads).hasValue(1);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "A-11: Lazy-load - conte&uacute;do n&atilde;o carregado sem sele&ccedil;&atilde;o",
    businessRules = {"VIW_020"})
  @DisplayName("A-11 falha: conte&uacute;do lazy n&atilde;o &eacute; carregado antes da primeira sele&ccedil;&atilde;o")
  void shouldNotLoadLazyContentBeforeSelection() {
    AtomicInteger loads = new AtomicInteger();
    HasTabSheetCreator creator = new HasTabSheetCreator() {};
    IaTabSheet sheet = creator.createTabSheet();
    sheet.addTab("first", "Primeiro", new Span("Primeiro"));
    creator.createLazyTab(sheet, "second", "Segundo", () -> {
      loads.incrementAndGet();
      return new Span("Conte&uacute;do carregado");
    });

    assertThat(loads).hasValue(0);
  }

  // ========================================================================
  // A-12: Acessibilidade e navega&ccedil;&atilde;o por teclado
  // ========================================================================

  @Test
  @UseCase(id = "UC-085", scenario = "A-12: Acessibilidade - estrutura DOM/ARIA nativa",
    businessRules = {"VIW_020"})
  @DisplayName("A-12 sucesso: abas com r&oacute;tulos &uacute;nicos e conte&uacute;do associado")
  void shouldHaveAccessibleTabStructure() {
    HasTabSheetCreator creator = new HasTabSheetCreator() {};
    IaTabSheet sheet = creator.createTabSheet();
    Tab tab1 = sheet.addTab("tab-a", "Aba A", new Span("Conte&uacute;do A"));
    Tab tab2 = sheet.addTab("tab-b", "Aba B", new Span("Conte&uacute;do B"));

    // Integra ao UI para inicializar elementos (Browserless Testing)
    UI.getCurrent().add(sheet);

    // R&oacute;tulos &uacute;nicos por aba (essencial para leitores de tela)
    Set<String> labels = new HashSet<>();
    for (int i = 0; i < sheet.getTabCount(); i++) {
      Tab tab = sheet.getTabAt(i);
      String label = tab.getLabel();
      assertThat(label).as("R&oacute;tulo da aba " + i).isNotBlank();
      assertThat(labels.add(label)).as("R&oacute;tulo duplicado: " + label).isTrue();
    }

    // Cada aba tem conte&uacute;do associado (tabpanel)
    for (int i = 0; i < sheet.getTabCount(); i++) {
      Tab tab = sheet.getTabAt(i);
      Component content = sheet.getComponent(tab);
      assertThat(content).as("Conte&uacute;do da aba " + tab.getLabel()).isNotNull();
    }

    // Cada aba tem r&oacute;tulo de texto leg&iacute;vel
    assertThat(tab1.getLabel()).isEqualTo("Aba A");
    assertThat(tab2.getLabel()).isEqualTo("Aba B");

    // Nota: Browserless Testing n&atilde;o executa o cliente Vaadin, portanto
    // atributos ARIA (role=tab, role=tabpanel, aria-controls) s&oacute; s&atilde;o
    // definidos no navegador. A navega&ccedil;&atilde;o por teclado
    // (setas/Home/End/Enter/Espa&ccedil;o) depende dessa estrutura cliente.
    // Aqui valida-se a estrutura de componentes e a associa&ccedil;&atilde;o
    // aba-conte&uacute;do que habilita a acessibilidade nativa.
  }

  @Test
  @UseCase(id = "UC-085", scenario = "A-12: Acessibilidade - &iacute;cone acompanhado de texto",
    businessRules = {"VIW_020"})
  @DisplayName("A-12 sucesso: &iacute;cone &eacute; acompanhado de texto rotulativo na aba")
  void shouldHaveIconWithTextLabel() {
    HasTabSheetCreator creator = new HasTabSheetCreator() {};
    IaTabSheet sheet = creator.createTabSheet();

    Tab tabWithIcon = creator.createTab(sheet, VaadinIcon.USER.create(), "Usu&aacute;rio",
      new Span("Perfil"));

    // O &iacute;cone est&aacute; presente como filho da aba
    assertThat(tabWithIcon.getChildren().anyMatch(Icon.class::isInstance))
      .as("Aba deve conter um &iacute;cone")
      .isTrue();

    // O texto rotulativo est&aacute; presente (NativeLabel com o texto)
    assertThat(tabWithIcon.getChildren()
      .filter(NativeLabel.class::isInstance)
      .map(c -> ((NativeLabel) c).getText())
      .anyMatch("Usu&aacute;rio"::equals))
      .as("Aba deve conter texto rotulativo acompanhando o &iacute;cone")
      .isTrue();
  }

  @Test
  @UseCase(id = "UC-085", scenario = "A-12: Acessibilidade - aba s&oacute; &iacute;cone sem texto &eacute; falha",
    businessRules = {"VIW_020"})
  @DisplayName("A-12 falha: aba com apenas &iacute;cone e sem texto n&atilde;o atende acessibilidade")
  void shouldFailWhenTabHasOnlyIconWithoutText() {
    HasTabSheetCreator creator = new HasTabSheetCreator() {};
    IaTabSheet sheet = creator.createTabSheet();

    // Aba apenas com &iacute;cone, sem r&oacute;tulo de texto
    Tab iconOnlyTab = creator.createTab(VaadinIcon.USER.create());
    sheet.add(iconOnlyTab, new Span("Conte&uacute;do"));

    // Verifica que n&atilde;o h&aacute; texto rotulativo na aba
    assertThat(iconOnlyTab.getChildren()
      .filter(NativeLabel.class::isInstance)
      .map(c -> ((NativeLabel) c).getText())
      .findAny()
      .isPresent())
      .isFalse();
  }

  // ========================================================================
  // A-09: Responsividade mobile < 640 px
  // ========================================================================

  @Test
  @UseCase(id = "UC-085", scenario = "A-09: Mobile < 640 px - scroll horizontal preservado",
    businessRules = {"VIW_020"})
  @DisplayName("A-09 sucesso: tema mant&eacute;m overflow-x: auto para scroll horizontal em mobile")
  void shouldMaintainHorizontalScrollOnMobile() throws IOException {
    String tabSheetCss = themeCss("tab-sheet-styles.css");
    String componentCss = themeCss("component-styles.css");

    // N&atilde;o h&aacute; flex-wrap: wrap que quebraria abas em v&aacute;rias linhas em mobile
    assertThat(tabSheetCss).doesNotContain("flex-wrap: wrap");
    assertThat(componentCss).doesNotContain("flex-wrap: wrap");

    // Utilit&aacute;rio overflow-x: auto est&aacute; dispon&iacute;vel no tema
    assertThat(componentCss).contains("overflow-x: auto");

    // Scroller de abas n&atilde;o tem overflow escondido (impediria scroll mobile)
    assertThat(tabSheetCss).doesNotContain("overflow: hidden");
    assertThat(tabSheetCss).doesNotContain("overflow-x: hidden");
  }

  @Test
  @UseCase(id = "UC-085", scenario = "A-09: Mobile < 640 px - CSS sem overflow escondido",
    businessRules = {"VIW_020"})
  @DisplayName("A-09 falha: CSS com overflow: hidden quebraria scroll horizontal em mobile")
  void shouldNotHaveHiddenOverflowInTabStyles() throws IOException {
    String tabSheetCss = themeCss("tab-sheet-styles.css");

    // Falha se o tema escondesse o overflow das abas (impossibilitando scroll mobile)
    assertThat(tabSheetCss).doesNotContain("overflow: hidden");
    assertThat(tabSheetCss).doesNotContain("overflow-x: hidden");
    assertThat(tabSheetCss).doesNotContain("display: none");
  }

  // ========================================================================
  // Helpers
  // ========================================================================

  private String themeCss(String name) throws IOException {
    try (InputStream in = getClass().getResourceAsStream(THEME_PATH + name)) {
      if (in == null) {
        throw new AssertionError("CSS do tema n&atilde;o encontrado no classpath: " + name);
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }
}
