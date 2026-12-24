# Mapa de migração TestBench → Browserless / Playwright (T-044)

Task T-044 da change `ia-core-view-ui-standardization` (UC-085, RN-VIEW-001,
TC-CDU085-002). Decisão do usuário em 2026-12-23 (OQ-VIEW-002): **não há licença
TestBench válida**, a migração para ferramentas gratuitas é obrigatória.

Stack alvo (ADR-105 / D-11): **Vaadin Browserless Testing** para testes de view
e componente; **Playwright for Java** somente quando um E2E real de navegador
for necessário.

## Inventário (antes)

### Dependências

| Módulo | Dependência | Versão | Situação |
|--------|-------------|--------|----------|
| `ia-core-view-test` | `com.vaadin:vaadin-testbench-junit5` | `${vaadin.version}` | removida |
| `ia-core-view-test` | `com.vaadin:vaadin-testbench` | 5.2.0 | removida |
| `ia-core-view-test` | `org.seleniumhq.selenium:selenium-java` | BOM | removida |
| `ia-core-view` | `vaadin-testbench-junit5` em `dependencyManagement` | `${vaadin.version}` | removida |

Nenhum teste Java importava `TestBenchTestCase`, `@BrowserTest` ou
`VaadinTestBench`; o acoplamento era ao Selenium WebDriver, que vinha do
TestBench.

### Arquivos com Selenium/WebDriver

| # | Arquivo | Tipo | Usos |
|---|---------|------|------|
| 1 | `ia-core-view-test/src/main/java/com/ia/core/view/CoreE2EBase.java` | base | `WebDriver`, `ChromeDriver`, `ChromeOptions` |
| 2 | `ia-core-view-test/src/main/java/com/ia/core/view/CoreBaseE2ETest.java` | base | `WebDriver`, `ChromeDriver`, `@SpringBootTest` |
| 3 | `ia-core-view/src/test/java/com/ia/core/view/test/VaadinTestRunner.java` | extensão JUnit | `WebDriver`, `ChromeDriver`, `ChromeOptions` |
| 4 | `ia-core-view/src/test/java/com/ia/core/view/test/AbstractViewTest.java` | base | `WebDriver`, `ChromeDriver`, `By` |
| 5 | `ia-core-view/src/test/java/com/ia/core/view/test/AbstractFormTest.java` | base | `By`, `WebElement` |
| 6 | `ia-core-view/src/test/java/com/ia/core/view/test/components/ButtonTester.java` | page object | `WebDriver`, `By`, `WebElement` |
| 7 | `ia-core-view/src/test/java/com/ia/core/view/test/components/FormTester.java` | page object | `WebDriver`, `By`, `WebElement` |
| 8 | `ia-core-view/src/test/java/com/ia/core/view/test/components/NavigationTester.java` | page object | `WebDriver`, `By`, `WebElement` |
| 9 | `ia-core-view/src/test/java/com/ia/core/view/test/components/GridTester.java` | page object | `WebDriver`, `By`, `WebElement` |
| 10 | `ia-core-view/src/test/java/com/ia/core/view/help/e2e/HelpDialogAccessibilityE2eTest.java` | E2E | Selenium, `@SpringBootTest` |
| 11 | `ia-core-view/src/test/java/com/ia/core/view/help/e2e/HelpOnlineAccessibilityE2eTest.java` | E2E | Selenium, `@SpringBootTest` |
| 12 | `ia-core-view/src/test/java/com/ia/core/view/help/e2e/HelpKeyboardNavigationE2eTest.java` | E2E | Selenium, `@SpringBootTest` |
| 13 | `ia-core-view/src/test/java/com/ia/core/view/help/e2e/HelpHighContrastE2eTest.java` | E2E | Selenium, `@SpringBootTest` |
| 14 | `ia-core-view/src/test/java/com/ia/core/view/help/e2e/E2eTestApplication.java` | config | aplicação Spring só para os E2E acima |

Antes da migração, os 4 testes E2E estavam `@Disabled("E2E tests require
frontend build and Chrome browser setup")`: **cobertura executada igual a
zero**. Os arquivos 3-9 não eram usados por nenhum teste.

## Mapa de migração (antes → depois)

### Classes de suporte

| Antes | Depois | Justificativa |
|-------|--------|---------------|
| `CoreE2EBase` (Selenium) | removida; usar `com.vaadin.browserless.BrowserlessTest` | O Browserless é a base oficial gratuita; `@ViewPackages` restringe o scan. |
| `CoreBaseE2ETest` (Selenium + `@SpringBootTest`) | removida; usar `BrowserlessTest` | Não há mais WebDriver nem servidor web no teste de view. |
| `VaadinTestRunner` | removida; `BrowserlessTest` já gerencia UI, round trips e eventos | Extensão JUnit sem uso. |
| `AbstractViewTest` | removida; `BrowserlessTest` + `navigate()` | Navegação e busca de componentes passam a ser server-side. |
| `AbstractFormTest` | removida; testers do Browserless (`test(TextField.class)` etc.) | Preenchimento e validação são feitos pelos testers oficiais. |
| `ButtonTester` | removida; `com.vaadin.flow.component.button.ButtonTester` | Tester oficial. |
| `FormTester` | removida; testers por componente (`TextFieldTester`, `ComboBoxTester`, ...) | O Browserless não tem um FormTester único. |
| `NavigationTester` | removida; `navigate(Class)` / `navigate(String)` | API oficial. |
| `GridTester` | removida; `com.vaadin.flow.component.grid.GridTester` | Tester oficial. |
| `E2eTestApplication` | removida | Sem servidor web, as views são instanciadas no teste. |

### Casos dos testes E2E de ajuda

Legenda: **BL** = Browserless (executado na JVM); **PW** = Playwright (só
quando houver navegador/CI E2E; o caso permanece documentado aqui).

#### HelpDialogAccessibilityE2eTest (10 casos → 12 testes Browserless)

| Caso original | Migrado para | Tipo |
|---------------|--------------|------|
| `shouldHaveAriaModalTrue` | `aria-modal="true"` no elemento do `Dialog` | BL |
| `shouldHaveRoleDialog` | `role="dialog"` no elemento do `Dialog` | BL |
| `shouldHaveAriaLabelledBy` | `getHeaderTitle()` = título informado | BL |
| `shouldHaveAriaLivePolite` | conteúdo `Html` com `aria-live="polite"` | BL |
| `shouldHaveAriaAtomicTrue` | conteúdo `Html` com `aria-atomic="true"` | BL |
| `shouldTrapFocusInDialog` | `dialog.isModal()` (contrato do focus trap) + `PF` para foco real | BL + PW |
| `shouldCloseDialogWithEscape` | `dialog.close()` fecha + `PF` para a tecla Escape | BL + PW |
| `shouldHaveVisibleBorderInHighContrast` | declaração CSS `@media (prefers-contrast: high)` de `vaadin-dialog-overlay::part(dialog)` | BL |
| `shouldHaveVisibleFocusOutlineInHighContrast` | declaração CSS `outline: 3px` em `:focus-visible` | BL |
| `shouldRespectReducedMotion` | declaração CSS `@media (prefers-reduced-motion: reduce)` | BL |
| (novo) | `aria-expanded` = `true` enviado ao abrir | BL |
| (novo) | `aria-expanded` = `false` enviado ao fechar | BL |

#### HelpOnlineAccessibilityE2eTest (15 casos → 15 testes Browserless)

| Caso original | Migrado para | Tipo |
|---------------|--------------|------|
| `shouldHaveAriaLabelOnHelpButton` | `aria-label="Ajuda"` no `HelpOnlineComponent` | BL |
| `shouldHaveAriaExpandedFalseInitially` | `aria-expanded="false"` | BL |
| `shouldChangeAriaExpandedOnOpen` | JS `setAttribute('aria-expanded', 'true')` capturado após o clique | BL |
| `shouldChangeAriaExpandedOnClose` | JS `setAttribute('aria-expanded', 'false')` capturado ao fechar | BL |
| `shouldHaveAriaModalTrue` | `aria-modal="true"` | BL |
| `shouldHaveRoleDialog` | `role="dialog"` | BL |
| `shouldHaveAriaLivePolite` | `aria-live="polite"` | BL |
| `shouldHaveAriaAtomicTrue` | `aria-atomic="true"` | BL |
| `shouldTrapFocusInDialog` | `dialog.isModal()` + `PF` | BL + PW |
| `tabShouldNavigateToHelpButton` | participação na ordem de foco (`focus()`/`isFocused()`) + `PF` para Tab | BL + PW |
| `enterShouldOpenDialog` | clique abre o diálogo (Enter ativa botão nativo) + `PF` para a tecla | BL + PW |
| `escapeShouldCloseDialog` | `dialog.close()` + `PF` para Escape | BL + PW |
| `shouldApplyHighContrastStyles` | borda 2px no bloco high contrast | BL |
| `shouldHaveVisibleBorderInHighContrast` | fundo por token do tema no bloco high contrast | BL |
| `shouldHaveVisibleFocusOutlineInHighContrast` | outline 3px em `:focus-visible` | BL |

#### HelpKeyboardNavigationE2eTest (9 casos → 9 testes Browserless)

| Caso original | Migrado para | Tipo |
|---------------|--------------|------|
| `tabShouldNavigateToHelpButton` | botão focável (`focus()`/`isFocused()`) + `PF` para Tab | BL + PW |
| `doubleTabShouldNavigateToNextElement` | campo seguinte focável + `PF` para Tab duplo | BL + PW |
| `shiftTabShouldNavigateToPreviousElement` | botão anterior focável + `PF` para Shift+Tab | BL + PW |
| `enterShouldOpenDialog` | clique abre o diálogo + `PF` para Enter | BL + PW |
| `enterShouldChangeAriaExpanded` | JS `aria-expanded=true` | BL |
| `escapeShouldCloseDialog` | `dialog.close()` + `PF` para Escape | BL + PW |
| `escapeShouldChangeAriaExpanded` | JS `aria-expanded=false` | BL |
| `focusShouldBeTrappedInDialog` | `dialog.isModal()` + `PF` para o foco real | BL + PW |
| `tabShouldNotLeaveDialog` | `dialog.isModal()` e diálogo aberto + `PF` para Tab | BL + PW |

#### HelpHighContrastE2eTest (7 casos → 7 testes Browserless)

| Caso original | Migrado para | Tipo |
|---------------|--------------|------|
| `shouldHaveVisibleBorderInHighContrast` (botão) | borda 2px no bloco high contrast | BL |
| `shouldHaveVisibleFocusOutlineInHighContrast` | outline 3px em `:focus-visible` | BL |
| `shouldHaveAdequateColorContrast` | `background-color` e `border` definidos por token | BL |
| `shouldHaveVisibleBorderInHighContrast` (diálogo) | borda 2px no `vaadin-dialog-overlay::part(dialog)` | BL |
| `shouldHaveAdequateContrastInDialogContent` | borda do diálogo definida por token | BL |
| `shouldRespectReducedMotionOnButton` | `animation-duration: 0.01ms` | BL |
| `shouldRespectReducedMotionOnDialog` | `transition-duration: 0.01ms` | BL |

### Pendências Playwright (PF)

Só são necessárias se um E2E real de navegador voltar a ser exigido. Hoje não
há suíte Playwright no projeto; estes casos eram `@Disabled` e continuam sem
execução no navegador:

- Ordem de tabulação real (Tab, Shift+Tab, Tab duplo) e contenção do foco no diálogo modal.
- Fechamento do diálogo pela tecla Escape e ativação do botão pela tecla Enter.
- Estilos computados (`getComputedStyle`) de contraste, borda e outline em high contrast/reduced motion.

O Browserless cobre o contrato server-side correspondente (modalidade,
atributos ARIA, live region, JavaScript enviado ao cliente e declarações CSS do
tema), que é o que o servidor controla.

## Inventário (depois)

| Suíte | Testes | Status |
|-------|--------|--------|
| `HelpDialogAccessibilityE2eTest` | 12 | Browserless, verde |
| `HelpOnlineAccessibilityE2eTest` | 15 | Browserless, verde |
| `HelpKeyboardNavigationE2eTest` | 9 | Browserless, verde |
| `HelpHighContrastE2eTest` | 7 | Browserless, verde |
| **Total** | **43** | |

Nenhum caso foi removido sem mapeamento. A cobertura executada passou de 0
(todas as suítes `@Disabled`) para 43 testes.

## Verificação

```bash
cd ia-core
mvn -pl ia-core-view-test dependency:tree   # sem TestBench/Selenium
mvn -pl ia-core-view dependency:tree        # sem TestBench/Selenium
mvn -pl ia-core-view test -Dtest='Help*E2eTest'
```
