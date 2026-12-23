# Proposal: Ativação em Runtime e Correção do Tema MD3

## Why

O tema Material Design 3 (MD3) foi implementado na camada `ia-core-view` (tokens, estratégias, factory de esquema,
utilitários e CSS), mas **não funciona na aplicação**: nenhum caminho de código de produção o ativa e, quando
ativado, ele é sobrescrito pelo Lumo. A documentação em `docs/design-system/md3.md` descreve o tema como disponível,
o que hoje não corresponde ao comportamento real.

### Evidências (causas raiz)

| # | Causa raiz | Evidência |
|---|------------|-----------|
| R1 | `Md3ThemeManager` nunca é instanciado em código de produção; só existe em testes. Nada chama `setTheme("md3")`. | `ia-core-view/src/main/java/com/ia/core/view/theme/Md3ThemeManager.java:32` e usos apenas em `ia-core-view/src/test/java/com/ia/core/view/theme/*` |
| R2 | `ThemeState.LIGHT/DARK.apply` recarrega `LumoThemeStrategy`, descartando o MD3 ao alternar claro/escuro. | `ia-core-view/src/main/java/com/ia/core/view/theme/ThemeState.java:19` e `:37` |
| R3 | A estratégia padrão do manager é Lumo e é aplicada no construtor. | `ia-core-view/src/main/java/com/ia/core/view/theme/Md3ThemeManager.java:13` e `:17` |
| R4 | `md3-bridge.css` mapeia Lumo → MD3 de forma incondicional em `:root` e é carregado **depois** de `md3-tokens.css`, sobrescrevendo toda a paleta MD3 com valores derivados do Lumo (direção invertida). O bridge inverso (MD3 → Lumo) existe em `.md3-theme-source`, mas essa classe nunca é aplicada. | `md3-bridge.css:10-15` vs `md3-tokens.css:10-12`; `md3-bridge.css:109`; ordem em `Md3ThemeStrategy.java:12-17` |
| R5 | `styles.css` do tema `core` não importa os arquivos `md3-*.css`; eles só entram via `Page.addStyleSheet` quando alguém usa o manager. | `themes/core/styles.css:8-11` |
| R6 | `DesignSystemApplier` adiciona a classe `md3-theme` aos componentes, mas não existe nenhuma regra CSS para essa classe (só `md3-theme-source` e `md3-theme-active`). | `DesignSystemApplier.java:34`, `:49`, `:64`, `:77`; `md3-bridge.css:109`; `md3-utilities.css:848` |
| R7 | O modo escuro define apenas `data-theme`; o Vaadin/Lumo usa o atributo `theme="dark"` no `<html>`, então os componentes permanecem claros enquanto os tokens MD3 escurecem. | `ThemeState.java:17` e `:35` |
| R8 | Carregamento não idempotente: cada troca de tema adiciona novos `<link>`/`<style>`, sem remover os anteriores. | `Md3ThemeStrategy.java:25-27`; `Md3SchemeFactory.java:172-179` |
| R9 | A `ia-core-view` é biblioteca: não há `@Theme` no código principal. O tema `core` e sua ativação dependem do app consumidor, e não há documentação/auto-configuração que faça isso. | `grep @Theme` sem ocorrências em `ia-core-view/src/main`; ausência de import dos CSS MD3 em `styles.css` |

### Impacto

- O UC-085 promete identidade visual consistente com design system, e o MD3 é o mecanismo principal; hoje ele é inerte.
- Consumidores que tentam usar MD3 não têm como ativá-lo sem escrever código próprio de bootstrap.
- Alternar claro/escuro quebra qualquer tentativa de uso do MD3.
- O tema dinâmico (cor-fonte) vaza elementos `<style>` a cada aplicação.

## What Changes

- **Ativação por configuração**: propriedade `ia-core.view.theme` (`lumo` padrão, `md3` opt-in) e
  `ia-core.view.theme.dark-mode` (padrão `false`), aplicadas por um `VaadinServiceInitListener`/`UIInitListener`
  auto-configurado em `ia-core-view` antes da primeira resposta da UI (sem FOUC).
- **Correção do `ThemeState`**: alternar claro/escuro preserva a estratégia ativa (MD3 continua MD3).
- **Inversão do bridge**: quando MD3 está ativo, `--lumo-*` passa a consumir `--md-sys-*` (MD3 como fonte),
  mantendo o mapeamento inverso apenas no modo Lumo.
- **Regras reais para `.md3-theme`**: estilo MD3 para os componentes Vaadin comuns (botão, campo de texto, grid)
  escopado pela classe aplicada por `DesignSystemApplier`.
- **Sincronização do dark mode**: aplicar `data-theme="dark"` **e** `theme="dark"` no `<html>`, com tokens MD3 dark.
- **Carregamento idempotente e trocável**: um `ThemeAssetLoader` que faz upsert/remoção de `<link>`/`<style>` por id,
  sem duplicar estilos.
- **Testes de regressão e documentação**: testes unitários/browserless que hoje falham e passam após a correção;
  atualização de `docs/design-system/md3.md` e de `UC-085`/`RN-VIEW-001` onde o comportamento descrito mudar.

## Impact

- **Camadas afetadas**: `ia-core-view` (tema e componentes base `PageView`, `FormView`, `ListView`).
- **Compatibilidade**: sem quebra por padrão (`lumo` continua sendo o default). Consumidores optam por MD3 via
  propriedade ou API programática.
- **Fora de escopo**: redesenho visual completo das telas, troca do Lumo como base de componentes Vaadin e
  componentes novos de UI. O objetivo é fazer o MD3 existente funcionar de ponta a ponta.
