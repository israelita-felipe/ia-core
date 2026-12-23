# Design: Ativação em Runtime e Correção do Tema MD3

## Context (Estado Atual)

| Componente | Estado atual |
|------------|--------------|
| `Md3TokenRegistry` | Registra tokens `--md-sys-*`/`--md3-*` em memória; usado pela factory e testes |
| `Md3SchemeFactory` | Gera esquema de cores a partir de uma cor-fonte e cria `ThemeStrategy` dinâmico |
| `Md3ThemeStrategy` | Strategy concreta que carrega 4 CSS via `Page.addStyleSheet` |
| `LumoThemeStrategy` | Carrega `Lumo.STYLESHEET` |
| `Md3ThemeManager` | Facade com `setTheme`, `toggleDarkMode`, `getToken(s)`; default Lumo |
| `ThemeState` | Enum LIGHT/DARK; `apply` seta `data-theme` e recarrega **Lumo** |
| `DesignSystemApplier` | Adiciona `ds-page`/`ds-form`/`ds-list` + `md3-theme` aos componentes |
| CSS `md3-*` | Tokens, bridge, componentes e utilitários em `META-INF/resources/themes/core/` |
| Tema `core` | `styles.css` importa apenas os CSS legados (scroll, tab-sheet, responsive, component) |

## Goals / Non-Goals

**Goals**

1. Fazer o tema MD3 ser aplicado de fato em uma UI quando selecionado.
2. Manter Lumo como padrão (retrocompatibilidade) e MD3 como opt-in explícito.
3. Corrigir precedência de tokens, dark mode e idempotência.
4. Cobrir o caminho de ativação com testes que falham antes e passam depois.

**Non-Goals**

- Redesenhar todas as telas ou substituir o Lumo como base interna dos componentes Vaadin.
- Criar novos componentes de UI ou um seletor visual de tema.
- Alterar ADR-056/ADR-057 sem aprovação (apenas cumprir o que já está documentado).

## Root Cause Analysis

### RC-1: MD3 nunca é ativado (R1, R3, R9)

`Md3ThemeManager` não é usado fora dos testes. Como `ia-core-view` é uma biblioteca, o app consumidor não tem
nenhum ponto de entrada que aplique MD3. O construtor do manager ainda aplica `LumoThemeStrategy` por padrão,
então mesmo um uso ingênuo do manager mantém Lumo.

**Correção**: auto-configuração Spring em `ia-core-view` que registra um `VaadinServiceInitListener` (ou
`UIInitListener`) e aplica a estratégia configurada em toda UI criada.

### RC-2: `ThemeState` descarta a estratégia ativa (R2)

`ThemeState.apply` instancia `new LumoThemeStrategy()` independentemente do tema corrente. O estado claro/escuro
não deveria conhecer estratégia alguma.

**Correção**: o manager mantém `currentStrategy` e um `currentState`; `ThemeState.apply` apenas atualiza atributos
do documento e delega `manager.reapply()`.

### RC-3: Precedência de tokens invertida (R4)

`md3-tokens.css` define `--md-sys-color-primary: #6750A4`. `md3-bridge.css`, carregado depois, redefine
`--md-sys-color-primary: var(--lumo-primary-color, #6750A4)`. Como Lumo está sempre carregado, o valor MD3 nunca
prevalece. O bridge inverso existe (`.md3-theme-source`, `md3-bridge.css:109`), mas a classe nunca é aplicada.
Além disso, `--md3-shape-*` do bridge sobrescreve o registry.

**Correção**: o bridge passa a ser `MD3 → Lumo` (Lumo consome MD3) quando `html[data-md3-theme="active"]`; o
mapeamento `Lumo → MD3` fica escopado em `html[data-md3-theme="inactive"]` (ou é removido, mantendo apenas os
tokens MD3 estáticos). Nenhuma variável pode referenciar a si mesma em ciclo.

### RC-4: Estilos não entram no tema e a classe `md3-theme` é vazia (R5, R6)

Os CSS MD3 só são carregados pelo manager, que não é usado; e `.md3-theme` não tem regra. Adicionar a classe hoje
não muda nada.

**Correção**: carregar os CSS no bootstrap da UI quando MD3 ativo (via `ThemeAssetLoader`, idempotente) e escrever
regras `md3-components.css` escopadas em `.md3-theme` para os componentes Vaadin mais usados.

### RC-5: Dark mode inconsistente (R7)

`data-theme` só afeta os tokens MD3. Componentes Vaadin/Lumo continuam claros porque o Lumo verifica
`html[theme~="dark"]`.

**Correção**: aplicar os dois atributos no `<html>` e manter tokens dark MD3 sob `[data-theme="dark"]` **e**
`html[theme~="dark"]`.

### RC-6: Injeção não idempotente (R8)

`Page.addStyleSheet` sempre adiciona um `<link>`; a estratégia dinâmica sempre cria um `<style>`. Alternar N vezes
gera N cópias.

**Correção**: `ThemeAssetLoader` faz upsert por `id`/`href` via `Page.executeJs`, e remove os assets do tema
anterior ao trocar. O estilo dinâmico usa um único `<style id="md3-dynamic">` reutilizado.

## Decisions

### D-01: Ativação por configuração Spring, default Lumo

- Propriedades: `ia-core.view.theme` (`lumo` | `md3`, default `lumo`) e `ia-core.view.theme.dark-mode`
  (boolean, default `false`).
- Registro via `@Configuration` + `@ConditionalOnProperty`/`@ConfigurationProperties`, sem exigir código do consumidor.
- **Rationale**: `ia-core-view` é dependência de vários apps; mudar o default para MD3 seria quebra visual silenciosa.
  O usuário do framework ativa MD3 explicitamente e a documentação mostra como.

**Alternativas rejeitadas**

| Alternativa | Motivo da rejeição |
|-------------|--------------------|
| Tornar MD3 o default | Quebra visual em todos os consumidores existentes |
| Cada app implementar seu bootstrap | Duplica código e perpetua a inércia atual |
| Importar MD3 direto em `styles.css` | Tokens globais vazariam para o modo Lumo |

### D-02: `ThemeAssetLoader` com upsert por id

- Adiciona `<link id="md3-tokens" href="themes/core/md3-tokens.css">` etc. via JS.
- Antes de adicionar, verifica `document.getElementById(id)`; ao trocar de tema, remove os ids do tema anterior.
- **Rationale**: `Page` não oferece remoção de stylesheet; o upsert por id é simples e verificável em testes de UI.

### D-03: Bridge MD3 → Lumo no modo MD3

- Com `data-md3-theme="active"`, mapear os tokens Lumo mais usados a partir dos MD3:
  `--lumo-primary-color`, `--lumo-primary-contrast-color`, `--lumo-base-color`, `--lumo-body-text-color`,
  `--lumo-secondary-text-color`, `--lumo-border-color`, `--lumo-border-radius-*`, `--lumo-font-family`.
- O bloco Lumo → MD3 existente fica sob `html[data-md3-theme="inactive"]`.
- **Rationale**: o MD3 precisa ser a fonte da verdade quando ativo; manter os dois sentidos no mesmo seletor cria ciclo
  e dependência do Lumo.

### D-04: `ThemeState` sem conhecimento de estratégia

- `Md3ThemeManager` expõe `applyTheme(ThemeStrategy)`, `reapply()` e `getCurrentStrategy()`.
- `ThemeState.apply(manager)` seta atributos no documento e chama `manager.reapply()`.
- **Rationale**: SRP; o estado é claro/escuro, não Lumo/MD3.

### D-05: `.md3-theme` como escopo de componente

- Manter a classe aplicada por `DesignSystemApplier` e adicionar regras em `md3-components.css` para
  `vaadin-button`, `vaadin-text-field`, `vaadin-grid` e superfícies.
- **Rationale**: a classe já é aplicada nas views base; dar-lhe regras é menos invasivo que reescrever as views.

### D-06: Dark mode sincronizado

- `document.documentElement.setAttribute('data-theme', dark ? 'dark' : 'light')`
- `document.documentElement.setAttribute('theme', dark ? 'dark' : '')` (Lumo lê `theme~=dark`)
- Tokens dark MD3 duplicados sob `html[theme~="dark"]` para o caso de o atributo ser aplicado por fora.

### D-07: Testes

- Seguir o padrão existente de `ia-core-view` (JUnit + Mockito para `UI`/`Page`).
- Testes que hoje falham:
  - `Md3ThemeManager` com estratégia MD3 não chama `Lumo.STYLESHEET` após `toggleDarkMode`.
  - `ThemeState.apply` não instancia Lumo.
  - Bridge: ordem de carregamento não sobrescreve `--md-sys-color-primary` com valor Lumo.
  - `ThemeAssetLoader` chamado duas vezes mantém um único link por id.
  - `Md3SchemeFactory.createDynamicStrategy` reutiliza um único `<style id="md3-dynamic">`.

## Risks & Mitigations

| Risco | Mitigação |
|-------|-----------|
| FOUC ao aplicar tema após o primeiro render | Aplicar no `UIInitListener`, antes da resposta inicial |
| Especificidade CSS dos componentes Vaadin | Escopo `.md3-theme` + tokens; evitar `!important` |
| Ciclo entre tokens Lumo e MD3 | Um sentido por seletor; teste de computed style |
| Contraste insuficiente (WCAG 2.2 AA) | Teste/validação de contraste para pares primary/on-primary etc. |
| Consumidor sobrescrever tokens | Documentar precedência e permitir override no `styles.css` do app (carregado antes do runtime) |
| Cache de CSS entre versões | Nomes de arquivo/ids estáveis; cache busting do Vaadin |

## Migration

- Nenhuma migração de dados.
- Consumidores que hoje não configuram nada continuam em Lumo.
- Consumidores que já forçam MD3 por código passam a poder usar a propriedade; a API antiga (`Md3ThemeManager`)
  é mantida, corrigida e documentada.
