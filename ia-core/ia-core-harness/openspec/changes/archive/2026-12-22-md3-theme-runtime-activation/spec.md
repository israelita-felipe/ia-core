# Spec: Ativação em Runtime e Correção do Tema MD3

## Resumo Executivo

Torna o tema MD3 funcional em runtime na camada `ia-core-view`: ativação por configuração, correção da
precedência de tokens (MD3 → Lumo), dark mode sincronizado com o Vaadin/Lumo, regras reais para a classe
`md3-theme` e carregamento idempotente de estilos. Lumo permanece o padrão para retrocompatibilidade.

## Escopo

### Incluído

- Propriedades `ia-core.view.theme` (`lumo` | `md3`, default `lumo`) e `ia-core.view.theme.dark-mode` (default `false`).
- Auto-configuração Spring em `ia-core-view` que aplica o tema em cada `UI` criada.
- `ThemeAssetLoader` idempotente (upsert/remoção de `<link>`/`<style>` por id).
- Correção de `Md3ThemeManager` e `ThemeState` (sem trocar MD3 por Lumo ao alternar claro/escuro).
- Inversão do bridge de tokens no modo MD3 e escopo do mapeamento inverso no modo Lumo.
- Regras CSS escopadas em `.md3-theme` para componentes Vaadin comuns.
- Sincronização de `data-theme` e `theme` no `<html>`.
- Testes unitários/browserless dos cenários abaixo.
- Atualização de `docs/design-system/md3.md` e dos artefatos AIUP impactados.

### Não Incluído

- Redesenho completo das telas ou novos componentes visuais.
- Substituição do Lumo como base interna dos componentes Vaadin.
- Seletor visual de tema na UI.
- Alteração de ADRs existentes.

## Requisitos

### REQ-MD3-001 - Ativação por configuração

- **Dado** um app consumidor sem configuração, **quando** uma `UI` inicia, **então** o tema é Lumo (comportamento atual).
- **Dado** `ia-core.view.theme=md3`, **quando** uma `UI` inicia, **então** os 4 CSS `md3-*.css` são carregados e a
  estratégia MD3 é a ativa.
- Valor inválido falha no startup com mensagem clara (não cai silenciosamente em Lumo).

### REQ-MD3-002 - Dark mode preserva o tema

- **Dado** MD3 ativo, **quando** `toggleDarkMode()` é chamado, **então** nenhum stylesheet Lumo é adicionado e os
  tokens MD3 dark passam a valer.
- O `<html>` recebe `data-theme="dark"` **e** `theme="dark"`; ao voltar para claro, ambos são revertidos.

### REQ-MD3-003 - Precedência de tokens

- Com MD3 ativo, `--md-sys-color-primary` resolve para o valor da paleta MD3, nunca para `--lumo-primary-color`.
- `--lumo-primary-color` resolve para o valor MD3 correspondente (bridge MD3 → Lumo).
- Com MD3 inativo, os tokens Lumo permanecem os originais.

### REQ-MD3-004 - `.md3-theme` tem efeito visual

- Componente com a classe `md3-theme` (aplicada por `DesignSystemApplier`) usa cores, shape e tipografia MD3.
- Nenhum `!important` é necessário para aplicar os tokens.

### REQ-MD3-005 - Idempotência

- Aplicar o mesmo tema N vezes mantém exatamente um `<link>` por arquivo CSS e um único `<style>` dinâmico.
- Trocar MD3 → Lumo remove os assets MD3; trocar Lumo → MD3 não duplica Lumo além do já existente.

### REQ-MD3-006 - Retrocompatibilidade

- Os testes existentes de `ia-core-view` continuam verdes.
- Nenhum consumidor que não configure nada muda de aparência.

### REQ-MD3-007 - Acessibilidade

- Pares de cor usados (primary/on-primary, surface/on-surface, error/on-error) atendem WCAG 2.2 AA (4.5:1 para texto
  normal, 3:1 para texto grande e componentes).

### REQ-MD3-008 - Documentação

- `docs/design-system/md3.md` explica ativação, precedência, dark mode e como sobrescrever tokens.
- UC-085/RN-VIEW-001 refletem o comportamento entregue.

## Arquitetura

```
App consumidor (@Theme("core"))
        │
        ▼
ia-core-view auto-configuração (ia-core.view.theme=md3)
        │
        ▼
ThemeRuntimeInitializer (UIInitListener)
        │
        ├── ThemeAssetLoader ── upsert <link id="md3-tokens|bridge|components|utilities">
        ├── Md3ThemeManager ── Md3ThemeStrategy | LumoThemeStrategy
        └── ThemeState ── data-theme + theme (dark/light)
                                  │
                                  ▼
                     md3-tokens.css → md3-bridge.css (MD3 → Lumo) → md3-components.css (.md3-theme)
```

## Regras de Negócio

| ID | Descrição | Vínculo |
|----|-----------|---------|
| RN-VIEW-001 | Identidade visual consistente nas views Vaadin; MD3 ativável sem quebrar Lumo | `docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md` |
| RN-MD3-001 | Lumo é o default; MD3 é opt-in por configuração | Derivada de REQ-MD3-001/006 |
| RN-MD3-002 | Ao alternar claro/escuro, a estratégia ativa é preservada | Derivada de REQ-MD3-002 |
| RN-MD3-003 | Quando MD3 está ativo, MD3 é a fonte dos tokens; nunca o inverso | Derivada de REQ-MD3-003 |
| RN-MD3-004 | Carregar estilos é idempotente por id | Derivada de REQ-MD3-005 |

## Dependências

- Vaadin Flow 25.x (`UI`, `Page`, `Lumo`, `VaadinServiceInitListener`)
- Spring Boot (`@ConfigurationProperties`, `@ConditionalOnProperty`)
- JUnit 5 + Mockito (padrão de testes de `ia-core-view`)

## Critérios de Aceite

- [ ] `ia-core.view.theme=md3` aplica MD3 em uma UI e `lumo` (default) mantém o comportamento atual.
- [ ] Alternar claro/escuro não carrega Lumo quando MD3 está ativo.
- [ ] `--md-sys-color-primary` não é sobrescrito por Lumo quando MD3 está ativo.
- [ ] Classe `md3-theme` altera a aparência dos componentes cobertos.
- [ ] Nenhum `<link>`/`<style>` duplicado após N trocas de tema.
- [ ] Testes existentes verdes e novos testes cobrindo os cenários acima.
- [ ] Documentação atualizada.
