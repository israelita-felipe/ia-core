# ia-core-view-test

## Objetivo

Módulo de testes para interfaces Vaadin contendo classes base para testes de views e componentes UI.

## Funcionalidades Principais

- `CoreVaadinViewBase` - Base para testes de Views Vaadin (mockado, sem servidor)
- `CoreBaseVaadinViewTest` - Base para testes de Views com ambiente mockado simples
- `CoreVaadinManagerBase` - Base para testes de diálogos/managers

Testes de view executáveis usam o **Vaadin Browserless Testing** (gratuito,
ADR-105) diretamente do módulo da view, por exemplo:

```java
@ViewPackages(packages = "com.ia.core.view")
class MinhaViewTest extends com.vaadin.browserless.BrowserlessTest {
}
```

E2E real de navegador, quando estritamente necessário, usa **Playwright for Java**
- nunca TestBench/Selenium (OQ-VIEW-002: sem licença TestBench válida).

## Tipos de Testes Aplicáveis

| Tipo de Teste | Classe Base | Descrição |
|--------------|-------------|-----------|
| Testes de View Vaadin | `CoreVaadinViewBase` | Testes de componentes UI (mockado) |
| Testes de View Simples | `CoreBaseVaadinViewTest` | Testes com ambiente mockado básico |
| Testes de Manager | `CoreVaadinManagerBase` | Testes de diálogos e forms |
| Testes Browserless | `com.vaadin.browserless.BrowserlessTest` | Testes de view sem navegador (gratuito) |
| Testes E2E | Playwright for Java | Somente para jornadas que exigem navegador real |

## Dependências Incluídas

- Spring Test
- Vaadin Dev (opcional, para desenvolvimento)
- Nenhuma dependência de TestBench ou Selenium

## Uso

### Teste de View Vaadin

```java
// Em módulos de aplicação (biblia-view, gestor-igreja-view)
class PessoaViewTest extends CoreVaadinViewBase {

    @Test
    void testViewRendering() {
        var view = new PessoaView();
        addToUI(view);

        assertThat(view).isNotNull();
    }
}
```

### Teste Browserless

```java
@ViewPackages(classes = PessoaView.class)
class PessoaViewBrowserlessTest extends BrowserlessTest {

    @Test
    void shouldRenderPessoaForm() {
        PessoaView view = navigate(PessoaView.class);
        test(view.getNomeField()).setValue("Maria");
    }
}
```

## Classes Disponíveis

| Classe | Pacote | Descrição |
|--------|--------|-----------|
| `CoreVaadinViewBase` | `com.ia.core.view` | Base para testes de Views Vaadin (mockado) |
| `CoreBaseVaadinViewTest` | `com.ia.core.view` | Base para testes de Views com ambiente mockado simples |
| `CoreVaadinManagerBase` | `com.ia.core.view` | Base para testes de diálogos/managers |

## Hierarquia

```
ia-core-test
    └── ia-core-model-test
            └── ia-core-service-model-test
                    └── ia-core-view-test
```

## ADRs Relevantes

- ADR-012: Testing Patterns - Arquitetura de módulos em camadas
- ADR-105: Padronização de view sobre componentes gratuitos do Vaadin (Browserless Testing)
- ADR-008: Arquitetura MVVM com ViewModel
