# md3-theme-runtime-activation Specification

## Purpose

Tornar o tema MD3 da camada `ia-core-view` funcional em runtime: ativação por configuração, precedência correta de tokens (MD3 como fonte quando ativo), dark mode sincronizado com Vaadin/Lumo, regras efetivas para a classe `md3-theme` e carregamento idempotente de estilos, preservando Lumo como padrão.

## Requirements

### Requirement: O tema é ativado por configuração com Lumo como padrão
O sistema MUST selecionar a estratégia de tema pela propriedade `ia-core.view.theme` (`lumo` ou `md3`, default `lumo`) e MUST aplicar a estratégia em cada `UI` criada, antes da primeira resposta, sem exigir código de bootstrap do app consumidor.

#### Scenario: Sem configuração
- **WHEN** um app consumidor não define `ia-core.view.theme`
- **THEN** a UI usa Lumo e o comportamento visual atual é preservado

#### Scenario: MD3 configurado
- **WHEN** `ia-core.view.theme=md3`
- **THEN** os quatro CSS `md3-*.css` são carregados e a estratégia MD3 é a ativa

#### Scenario: Valor inválido
- **WHEN** `ia-core.view.theme` recebe um valor desconhecido
- **THEN** o startup falha com mensagem clara em vez de cair silenciosamente em Lumo

### Requirement: Alternar claro/escuro preserva a estratégia ativa
O `ThemeState` MUST NOT instanciar ou carregar `LumoThemeStrategy`; ele MUST aplicar `data-theme` e `theme` no `<html>` e delegate ao `Md3ThemeManager` a reaplicação da estratégia corrente.

#### Scenario: Toggle com MD3 ativo
- **WHEN** MD3 está ativo e `toggleDarkMode()` é chamado
- **THEN** nenhum stylesheet Lumo é adicionado e a estratégia continua MD3

#### Scenario: Toggle para escuro
- **WHEN** o modo escuro é ativado
- **THEN** o `<html>` recebe `data-theme="dark"` e `theme="dark"`
- **AND** ao voltar para claro ambos são revertidos

### Requirement: MD3 é a fonte dos tokens quando ativo
Quando MD3 está ativo, o bridge MUST mapear `--lumo-*` a partir de `--md-sys-*`; o mapeamento inverso (Lumo → MD3) MUST ficar restrito ao modo Lumo. Nenhuma variável pode referenciar a si mesma.

#### Scenario: Token primário com MD3 ativo
- **WHEN** MD3 está ativo
- **THEN** `--md-sys-color-primary` resolve para a paleta MD3
- **AND** `--lumo-primary-color` resolve para o valor MD3 correspondente

#### Scenario: Token primário com MD3 inativo
- **WHEN** MD3 não está ativo
- **THEN** os tokens Lumo permanecem com os valores originais do Lumo

### Requirement: A classe md3-theme produz efeito visual
Componentes que recebem `md3-theme` por `DesignSystemApplier` MUST ser estilizados com tokens MD3 (cores, shape e tipografia) para os componentes Vaadin cobertos, sem exigir `!important`.

#### Scenario: Botão com md3-theme
- **WHEN** um `vaadin-button` está sob um container com `md3-theme`
- **THEN** ele usa as cores/shape MD3 definidas nos tokens

#### Scenario: Grid com md3-theme
- **WHEN** um `vaadin-grid` está sob um container com `md3-theme`
- **THEN** cabeçalho, linhas e foco usam os tokens MD3

### Requirement: O carregamento de estilos é idempotente
O sistema MUST fazer upsert de `<link>`/`<style>` por id e MUST remover os assets do tema anterior ao trocar de tema.

#### Scenario: Mesmo tema aplicado duas vezes
- **WHEN** o mesmo tema é aplicado duas vezes
- **THEN** existe exatamente um `<link>` por arquivo CSS e um único `<style>` dinâmico

#### Scenario: Troca de tema
- **WHEN** o tema muda de MD3 para Lumo e de volta para MD3
- **THEN** não há duplicação de elementos de estilo

### Requirement: Contraste atende WCAG 2.2 AA
Os pares de cor usados pelo tema MUST atender 4.5:1 para texto normal e 3:1 para texto grande e componentes.

#### Scenario: Par primário
- **WHEN** o par primary/on-primary é avaliado
- **THEN** o ratio de contraste é maior ou igual ao mínimo exigido para o tamanho de texto em uso

### Requirement: A documentação descreve ativação e precedência
`docs/design-system/md3.md` MUST documentar ativação por propriedade, precedência de tokens, dark mode, override pelo consumidor e limitações.

#### Scenario: Consumidor consulta a documentação
- **WHEN** um desenvolvedor lê `docs/design-system/md3.md`
- **THEN** encontra como ativar MD3, como sobrescrever tokens e o que muda em relação ao Lumo
