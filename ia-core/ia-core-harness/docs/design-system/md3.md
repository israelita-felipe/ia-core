# Tokens de Design MD3 (Material Design 3)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001 - IdentidadeVisualConsistenteRule (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
RN: MD3_001 a MD3_004 (openspec/specs/ia-core/ia-core/view/specification/md3-design-tokens/README.md)

## Visão Geral

O tema Material Design 3 (MD3) está implementado na camada `ia-core-view` como infraestrutura de tema alternativo ao Lumo/Aura. A implementação fornece:

- **Tokens de design** (cores, tipografia, shape, elevation, motion) via CSS custom properties `--md-sys-*` e `--md3-*`
- **Registro de tokens Java** (`Md3TokenRegistry` - padrão Composite)
- **Factory de esquemas de cor** (`Md3SchemeFactory` - padrão Factory Method)
- **Gerenciador de tema** (`Md3ThemeManager` - padrão Facade)
- **Estratégia de tema** (`Md3ThemeStrategy` - padrão Strategy)
- **CSS de componentes** (`md3-components.css`, `md3-utilities.css`, `md3-tokens.css`, `md3-bridge.css`)

## Tokens de Cor MD3

| Token | Valor (Light) | Uso |
|-------|--------------|-----|
| `--md-sys-color-primary` | #6750A4 | Cor primária da marca |
| `--md-sys-color-on-primary` | #FFFFFF | Texto sobre cor primária |
| `--md-sys-color-secondary` | #625B71 | Cor secundária |
| `--md-sys-color-on-secondary` | #FFFFFF | Texto sobre cor secundária |
| `--md-sys-color-tertiary` | #7D5260 | Cor terciária |
| `--md-sys-color-error` | #B3261E | Mensagens de erro |
| `--md-sys-color-on-error` | #FFFFFF | Texto sobre cor de erro |
| `--md-sys-color-background` | #FFFBFE | Fundo principal |
| `--md-sys-color-surface` | #FFFBFE | Superfície de componentes |
| `--md-sys-color-surface-variant` | #E7E0EC | Superfície variante |
| `--md-sys-color-on-surface` | #1C1B1F | Texto sobre superfície |
| `--md-sys-color-outline` | #79747E | Bordas e divisórias |

## Tokens de Shape (Borda)

| Token | Valor | Uso |
|-------|-------|-----|
| `--md3-shape-extra-small` | 4px | Bordas muito pequenas |
| `--md3-shape-small` | 8px | Botões, campos de texto |
| `--md3-shape-medium` | 12px | Cards |
| `--md3-shape-large` | 16px | Diálogos |
| `--md3-shape-extra-large` | 28px | Componentes grandes |
| `--md3-shape-full` | 9999px | Elementos totalmente arredondados |

## Tokens de Elevation (Sombra)

| Token | Valor | Uso |
|-------|-------|-----|
| `--md3-elevation-0` | none | Sem elevação |
| `--md3-elevation-1` | 0 1px 2px... | Elevação baixa (cards) |
| `--md3-elevation-3` | 0 4px 8px... | Diálogos MD3 |
| `--md3-elevation-5` | 0 8px 12px... | Elevação alta |

## Tokens de Tipografia e Motion

| Token | Valor | Uso |
|-------|-------|-----|
| `--md-sys-typescale-body-large-size` | 16px | Texto corporal grande |
| `--md-sys-typescale-label-large-weight` | 500 | Peso de labels |
| `--md3-motion-short` | 150ms | Animações curtas |
| `--md3-motion-medium` | 250ms | Animações médias |
| `--md3-easing-standard` | cubic-bezier(0.2, 0, 0, 1) | Easing padrão |

## Regras de Negócio MD3

| Regra | Nome | Severidade | Descrição |
|-------|------|-----------|-----------|
| MD3_001 | Tokens Únicos como Fonte Única de Verdade | ERRO | Todos os valores de design devem ser tokens CSS em `md3-tokens.css`. Nenhum valor hardcodado. |
| MD3_002 | Compatibilidade WCAG 2.2 AA | ERRO | Contraste mínimo 4.5:1 texto normal, 3:1 texto grande. |
| MD3_003 | Retrocompatibilidade com Temas Existentes | AVISO | MD3 não deve quebrar views que usam Lumo/Aura diretamente. |
| MD3_004 | Alternância de Tema em Runtime | ERRO | `Md3ThemeManager.setTheme()` altera o tema sem reload. |

## Aplicação na Codificação

### Ativação do Tema MD3

Por configuração (recomendado):

```yaml
ia-core:
  view:
    theme: md3        # lumo (padrão) | md3
    dark-mode: false  # aparência inicial
```

A auto-configuração `ThemeConfiguration` (`com.ia.core.view.theme`) registra o
`ThemeRuntimeInitializer` (`VaadinServiceInitListener`), que aplica o tema em cada UI no `UIInitEvent`,
antes da primeira resposta. O default continua sendo `lumo`.

Programaticamente:

```java
Md3ThemeManager themeManager = new Md3ThemeManager(ui);
themeManager.applyTheme(new Md3ThemeStrategy());
themeManager.toggleDarkMode(); // preserva o MD3 ativo
```

### Precedência de Tokens

`md3-bridge.css` opera em duas direções **mutuamente exclusivas**, controladas pelo atributo
`data-md3-theme` no `<html>`:

| `data-md3-theme` | Fonte da verdade | Efeito |
|------------------|------------------|--------|
| `active` | MD3 | `--lumo-*` espelha `--md-sys-*` |
| `inactive` | Lumo | `--md-sys-*` espelha `--lumo-*` (compatibilidade) |

Nunca as duas direções no mesmo escopo (evita ciclos de custom properties).

Para sobrescrever tokens no app consumidor, use especificidade igual ou maior que a dos assets carregados em
runtime (eles entram no `<head>` depois do tema do app):

```css
html[data-md3-theme] {
  --md-sys-color-primary: #0066CC;
}
```

### Dark Mode

`ThemeState.applyAttributes` define `data-theme="dark|light"` e mantém o atributo `theme` do Vaadin/Lumo
sincronizado (preservando outras variantes). Os tokens MD3 respondem a `[data-theme="dark"]` e a
`html[theme~="dark"]`.

### Classes CSS MD3 Disponíveis

- `md3-filled` - Botão preenchido MD3 (aplicar em `vaadin-button`)
- `md3-outlined` - Campo de texto com contorno MD3 (aplicar em `vaadin-text-field`)
- `md3` - Tema MD3 em diálogos (aplicar em `vaadin-dialog-overlay`)
- `md3-card` - Card com elevação MD3
- `md3-theme` - Aplicada por `DesignSystemApplier` nas views base; tem efeito somente com MD3 ativo
- Utilitários: `md3-text-*`, `md3-bg-*`, `md3-rounded-*` (em `md3-utilities.css`)

### Carregamento Idempotente

Os stylesheets e o estilo dinâmico são carregados por `ThemeAssetLoader` com ids estáveis
(`md3-tokens`, `md3-bridge`, `md3-components`, `md3-utilities`, `md3-dynamic`). Aplicar o tema N vezes
atualiza os mesmos elementos em vez de duplicá-los; trocar para Lumo remove os assets MD3.

### CSS Carregados pelo Md3ThemeStrategy

1. `themes/core/md3-tokens.css` - Tokens base de cor e tipografia
2. `themes/core/md3-bridge.css` - Ponte entre MD3 e Vaadin
3. `themes/core/md3-components.css` - Estilos de componentes Vaadin
4. `themes/core/md3-utilities.css` - Utilitários de texto, fundo e borda

## Rastreabilidade

- **UC**: UC-085-melhorias-visuais
- **RN**: VIW_001 (Identidade Visual Consistente), MD3_001 a MD3_004
- **TC**: TC-CDU085-001 (Identidade Visual Consistente), TC-CDU085-006 (Tokens de Design)
- **Implementação Java**: `com.ia.core.view.theme.*` (pacote theme)
- **CSS**: `src/main/resources/META-INF/resources/themes/core/md3-*.css`

## Nível de Confiança

🟢 CONFIRMED - Implementação MD3 confirmada em código-fonte (arquivos Java e CSS com referências a arquivo e linha).
