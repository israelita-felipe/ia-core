# Spec Delta

## MODIFIED Requirements

### Requirement: Hierarquia e organização de abas
A camada view MUST limitar a dois os níveis de abas de conteúdo por jornada de
UI (contêiner principal e detalhe), MUST NOT aninhar um `TabSheet` de conteúdo
dentro de outro e MUST usar um único eixo de agrupamento por nível. O
`TabSheet` de toolbar de ações MUST ser visualmente distinto, único por página
e MUST NOT conter conteúdo de formulário. Rótulos MUST vir do Translator, ter
1-2 palavras, sem caixa alta, com ícone apenas acompanhado de texto.

#### Scenario: Terceiro nível de abas
- **WHEN** uma aba de formulário contém uma view que cria outra aba de conteúdo
- **THEN** o validador de hierarquia falha apontando o caminho das três abas

#### Scenario: Formulário curto
- **WHEN** um formulário tem menos de 10 campos e nenhuma coleção
- **THEN** ele não usa abas, apenas seções e `FormLayout`

#### Scenario: Mais de sete abas
- **WHEN** um nível precisa de mais de sete abas
- **THEN** o conteúdo é agrupado em navegação lateral ou seções, não em outra camada de abas

#### Scenario: Toolbar de página
- **WHEN** a página exibe ações em grupos
- **THEN** a toolbar usa variante visual distinta e não contém campos de formulário

#### Scenario: Rótulo de aba
- **WHEN** uma aba é criada
- **THEN** o rótulo vem do Translator, tem 1-2 palavras e não usa caixa alta

#### Scenario: Mobile
- **WHEN** a viewport tem menos de 640px
- **THEN** as abas usam scroll horizontal e o aninhamento é substituído por Accordion

## ADDED Requirements

### Requirement: Título obrigatório de TabSheet de conteúdo
Toda `TabSheet` de conteúdo MUST ser criada com título derivado do domínio da entidade, obtido por `createTabSheet(String title)`, e MUST rejeitar título nulo, vazio ou genérico.

#### Scenario: Título ausente ou genérico
- **WHEN** um formulário cria uma `TabSheet` de conteúdo sem `title` ou com título nulo, vazio ou "Tab 1"
- **THEN** a criação falha com `IllegalArgumentException`

#### Scenario: Título do domínio
- **WHEN** um formulário chama `createTabSheet("Cadastro de Usuario")`
- **THEN** a `TabSheet` retornada expõe o título informado

### Requirement: Validação de rótulos semânticos
Todo `label` passado a `createTab`/`createLazyTab` MUST ser semântico, não vazio, com ao menos 3 caracteres e livre de padrões genéricos como "Tab de", "Aba de", "Tab N" e "Aba N".

#### Scenario: Rótulo genérico
- **WHEN** uma aba é criada com rótulo "Tab de Usuario", "Tab 1", "Aba 1" ou "Tab"
- **THEN** a criação falha com `IllegalArgumentException`

#### Scenario: Rótulo válido
- **WHEN** uma aba é criada com rótulo "Dados Pessoais" ou "Enderecos"
- **THEN** a aba é criada com o rótulo normalizado e chave derivada estável

### Requirement: Agrupamento por domínio de aba
Abas que pertencem ao mesmo domínio semântico declarado por `@TabDomain` MUST ser agrupadas sob uma única `TabSheet` de conteúdo.

#### Scenario: Mesmo domínio em TabSheet distintas
- **WHEN** duas abas anotadas com o mesmo `@TabDomain` são adicionadas a `TabSheet` de conteúdo diferentes
- **THEN** a revisão de conformidade aponta o agrupamento inconsistente

#### Scenario: Formulário sem abas
- **WHEN** um formulário possui apenas campos diretos e nenhuma coleção
- **THEN** nenhuma `TabSheet` de conteúdo nem `@TabDomain` é exigido
