# Material Design 3 (MD3) - Tema Suportado

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regras: VIW_001 - IdentidadeVisualConsistenteRule, VIW_013 - CamadaSemanticaTokensRule
(docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md), MD3_001 a MD3_004
(openspec/specs/ia-core/ia-core/view/specification/md3-design-tokens/README.md)

## Status

O MD3 é um **tema suportado** da camada view, ao lado do Lumo (padrão), com
paridade das variantes semânticas e testes nos dois temas (OQ-VIEW-004,
respondida em 2026-12-23). `ia-core.view.theme` aceita `lumo` (padrão) ou `md3`,
e a intenção semântica dos componentes é a mesma nos dois temas
(`ViewVariant`/`HasViewVariants`, D-05).

O Aura não foi adotado neste ciclo; a decisão continua em aberto
(OQ-VIEW-001).

## Fonte única de tokens

A regra MD3_001 (fonte única de verdade) vale para o MD3:

- `themes/core/md3-tokens.css` é a **única** fonte dos valores de paleta MD3
  (`--md-sys-*` e `--md3-*`).
- `Md3TokenRegistry` lê esse CSS do classpath (`MD3_TOKENS_RESOURCE`);
  `Md3ThemeStrategy.getTokens()` delega ao registry e `Md3SchemeFactory` apenas
  deriva esquemas da cor fonte. Nenhum valor de paleta é repetido em Java
  (D-02).
- A camada semântica `--ia-*` mapeia cada token para o `--md-sys-*`/`--md3-*`
  correspondente no bloco `:root[data-md3-theme="active"]` de `ia-tokens.css`.
  O mapeamento completo (Lumo x MD3 x uso) está em [tokens.md](tokens.md); os
  valores não são repetidos aqui.

## Componentes da implementação

- **Tokens de design** (cor, tipografia, shape, elevation, motion) em
  `md3-tokens.css`
- **Registro de tokens Java** (`Md3TokenRegistry` - Composite, lê o CSS)
- **Factory de esquemas de cor** (`Md3SchemeFactory` - deriva da cor fonte)
- **Gerenciador de tema** (`Md3ThemeManager` - Facade; `setTheme()` troca o tema
  em runtime)
- **Estratégia de tema** (`Md3ThemeStrategy` - Strategy)
- **CSS de componentes** (`md3-components.css`, `md3-utilities.css`,
  `md3-tokens.css`, `md3-bridge.css`)

## Precedência e bridge

A precedência da camada semântica está em [tokens.md](tokens.md):

```text
--ia-* (semântico)
  -> tokens do tema (--lumo-* no modo Lumo; --md-sys-* / --md3-* com data-md3-theme="active")
  -> style properties de componente (--vaadin-*)
```

`md3-bridge.css` opera em duas direções **mutuamente exclusivas**, controladas
pelo atributo `data-md3-theme` no `<html>`:

| `data-md3-theme` | Fonte da verdade | Efeito |
|------------------|------------------|--------|
| `active` | MD3 | `--lumo-*` espelha `--md-sys-*` |
| `inactive` | Lumo | `--md-sys-*` espelha `--lumo-*` (compatibilidade) |

Nunca as duas direções no mesmo escopo (evita ciclos de custom properties). O
bridge existe para os componentes Vaadin que ainda consomem `--lumo-*`; a view
consome sempre `--ia-*`.

Para sobrescrever tokens no app consumidor, use especificidade igual ou maior
que a dos assets carregados em runtime (eles entram no `<head>` depois do tema
do app):

```css
html[data-md3-theme] {
  --md-sys-color-primary: #0066CC;
}
```

## Ativação

Por configuração (recomendado):

```yaml
ia-core:
  view:
    theme: md3        # lumo (padrão) | md3
    dark-mode: false  # aparência inicial
```

A auto-configuração `ThemeConfiguration` (`com.ia.core.view.theme`) registra o
`ThemeRuntimeInitializer` (`VaadinServiceInitListener`), que aplica o tema em
cada UI no `UIInitEvent`, antes da primeira resposta. O default continua sendo
`lumo`.

Programaticamente:

```java
Md3ThemeManager themeManager = new Md3ThemeManager(ui);
themeManager.applyTheme(new Md3ThemeStrategy());
themeManager.toggleDarkMode(); // preserva o MD3 ativo
```

## Dark Mode

`ThemeState.applyAttributes` define `data-theme="dark|light"` e mantém o
atributo `theme` do Vaadin/Lumo sincronizado (preservando outras variantes). Os
tokens MD3 respondem a `[data-theme="dark"]` e a `html[theme~="dark"]`, e
`Md3TokenRegistry.defaultTokens(true)` sobrepõe o bloco escuro do CSS.

## Variantes semânticas (paridade Lumo/MD3)

`ViewVariant` mapeia a intenção para a variante do tema ativo; nenhuma classe
compartilhada referencia `LUMO_*` diretamente (VIW_017, D-05).

| Intenção | Variante nativa no Lumo | Variante nativa no MD3 | Classe semântica |
|----------|-------------------------|------------------------|------------------|
| `ERROR` | `NotificationVariant.LUMO_ERROR` | `NotificationVariant.ERROR` | `ia-variant-error` |
| `SUCCESS` | `NotificationVariant.LUMO_SUCCESS` | `NotificationVariant.SUCCESS` | `ia-variant-success` |
| `WARNING` | `NotificationVariant.LUMO_WARNING` | `NotificationVariant.WARNING` | `ia-variant-warning` |
| `INFO` | `NotificationVariant.LUMO_PRIMARY` | `NotificationVariant.INFO` | `ia-variant-info` |
| `PRIMARY` | `NotificationVariant.LUMO_PRIMARY` | sem variante (fallback CSS) | `ia-variant-primary` |
| `CONTRAST` | `NotificationVariant.LUMO_CONTRAST` | sem variante (fallback CSS) | `ia-variant-contrast` |

A classe `ia-variant-<intenção>` é sempre aplicada, com o nome de tema `md3`
no MD3; quando o tema não tem variante nativa, o CSS de fallback é o único
estilo semântico. A matriz completa é verificada em teste parametrizado por
intenção x tema x aparência (claro/escuro).

## Classes CSS MD3 Disponíveis

- `md3-filled` - Botão preenchido MD3 (aplicar em `vaadin-button`)
- `md3-outlined` - Campo de texto com contorno MD3 (aplicar em `vaadin-text-field`)
- `md3` - Tema MD3 em diálogos (aplicar em `vaadin-dialog-overlay`)
- `md3-card` - Card com elevação MD3
- `md3-theme` - Aplicada por `DesignSystemApplier` nas views base; tem efeito somente com MD3 ativo
- Utilitários: `md3-text-*`, `md3-bg-*`, `md3-rounded-*` (em `md3-utilities.css`)

## Carregamento idempotente

Os stylesheets e o estilo dinâmico são carregados por `ThemeAssetLoader` com ids estáveis
(`md3-tokens`, `md3-bridge`, `md3-components`, `md3-utilities`, `md3-dynamic`). Aplicar o tema N vezes
atualiza os mesmos elementos em vez de duplicá-los; trocar para Lumo remove os assets MD3.

### CSS carregados pelo Md3ThemeStrategy

1. `themes/core/md3-tokens.css` - Tokens base de cor e tipografia
2. `themes/core/md3-bridge.css` - Ponte entre MD3 e Vaadin
3. `themes/core/md3-components.css` - Estilos de componentes Vaadin
4. `themes/core/md3-utilities.css` - Utilitários de texto, fundo e borda

## Regras de Negócio MD3

| Regra | Nome | Severidade | Descrição |
|-------|------|-----------|-----------|
| MD3_001 | Tokens Únicos como Fonte Única de Verdade | ERRO | Todos os valores de design devem ser tokens CSS em `md3-tokens.css`. Nenhum valor hardcodado. |
| MD3_002 | Compatibilidade WCAG 2.2 AA | ERRO | Contraste mínimo 4.5:1 texto normal, 3:1 texto grande. |
| MD3_003 | Retrocompatibilidade com Temas Existentes | AVISO | MD3 não deve quebrar views que usam Lumo diretamente. |
| MD3_004 | Alternância de Tema em Runtime | ERRO | `Md3ThemeManager.setTheme()` altera o tema sem reload. |

## Rastreabilidade

- **UC**: UC-085-melhorias-visuais
- **RN**: VIW_001, VIW_013, MD3_001 a MD3_004
- **TC**: TC-CDU085-001 (Identidade Visual Consistente), TC-CDU085-006 (Tokens de Design), TC-CDU085-013 (variantes agnósticas)
- **Implementação Java**: `com.ia.core.view.theme.*` (pacote theme)
- **CSS**: `ia-core-view/src/main/resources/META-INF/resources/themes/core/md3-*.css`
- **Documentos relacionados**: [tokens.md](tokens.md) (camada semântica e mapeamento), [temas.md](temas.md) (modos de tema), [components.md](components.md) (catálogo e alternativas gratuitas)

## Nível de Confiança

🟢 CONFIRMED - Implementação MD3 confirmada em código-fonte (arquivos Java e CSS
com referências a arquivo e linha).
