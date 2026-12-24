# view-ui-standardization Specification

## Purpose

Definir o contrato de padronização da camada view do ia-core sobre os
componentes gratuitos do Vaadin: uma camada semântica única de tokens, catálogo
de componentes, fábricas obrigatórias, variantes agnósticas de tema,
internacionalização, anatomia padrão, hierarquia de abas, responsividade e
gates automatizados de conformidade e acessibilidade.

## Requirements

### Requirement: Camada semântica única de tokens
A camada view MUST expor uma única camada semântica de tokens `--ia-*`,
definida em `themes/core/ia-tokens.css` e importada por `themes/core/styles.css`.
Cada token documentado em `docs/design-system/` MUST existir no CSS, e cada
token do CSS MUST estar documentado. Nenhum valor de token pode ser duplicado
em código Java.

#### Scenario: Documentação e CSS divergem
- **WHEN** um token `--ia-*` é removido do CSS sem ser removido da documentação
- **THEN** o script de validação de tokens falha o build com a lista de divergências

#### Scenario: Tema MD3 ativo
- **WHEN** `data-md3-theme="active"` está no documento
- **THEN** cada token `--ia-*` resolve para o token `--md-sys-*`/`--md3-*` correspondente

#### Scenario: Tema Lumo ativo
- **WHEN** MD3 não está ativo
- **THEN** cada token `--ia-*` resolve para o token `--lumo-*` correspondente

#### Scenario: Token duplicado em Java
- **WHEN** uma classe Java define um valor de paleta já definido em CSS
- **THEN** o teste de fonte única falha apontando a classe e o token

### Requirement: Especificação de design legível por máquina
A camada view MUST manter uma representação legível por máquina do design
system (tokens no formato W3C DTCG e catálogo de componentes com metadados)
além da documentação em prosa. Um linter MUST validar a consistência entre a
especificação, o CSS e o código.

#### Scenario: Token na especificação sem CSS
- **WHEN** um token existe na especificação mas não no CSS
- **THEN** o linter falha apontando o token

#### Scenario: Componente usado fora do catálogo
- **WHEN** uma view usa um componente que não está no catálogo
- **THEN** o linter reporta o componente e a view

### Requirement: Catálogo de componentes gratuitos
A camada view MUST usar apenas componentes disponíveis no tier gratuito do
Vaadin. O catálogo em `docs/design-system/components.md` MUST documentar, para
cada componente aprovado, a finalidade, a fábrica preferida e as notas de
acessibilidade, e MUST indicar uma alternativa gratuita para cada componente
Pro.

#### Scenario: Desenvolvedor precisa de gráfico
- **WHEN** uma view precisa exibir gráfico e o componente Charts é Pro
- **THEN** o catálogo indica a alternativa gratuita aprovada (relatório Jasper / `ReportUtils`)

#### Scenario: Dependência Pro adicionada
- **WHEN** um `pom.xml` de módulo view declara um componente comercial da Vaadin
- **THEN** a verificação de dependências falha com a mensagem do catálogo

#### Scenario: Componente sem entrada no catálogo
- **WHEN** uma view usa um componente Vaadin que não está no catálogo
- **THEN** o validador de componentes reporta o componente e a view

### Requirement: Criação de componentes via fábricas
Views concretas MUST NOT instanciar componentes Vaadin diretamente; elas MUST
usar os criadores `Has*Creator` ou as fábricas do módulo. A instanciação
direta MUST ficar restrita ao pacote de fábricas/criadores.

#### Scenario: Botão criado em view concreta
- **WHEN** uma view concreta executa `new Button(...)`
- **THEN** a regra ArchUnit falha apontando classe e linha

#### Scenario: Botão criado via fábrica
- **WHEN** uma view concreta usa `createButton(label, help)`
- **THEN** o botão recebe label, help, variante e acessibilidade no único ponto de criação

### Requirement: Variantes agnósticas de tema
Classes base compartilhadas MUST NOT referenciar variantes `LUMO_*`
diretamente. Uma abstração de variante MUST mapear a intenção semântica
(erro, sucesso, aviso, primária, contraste) para a variante do tema ativo.

#### Scenario: Notificação de erro com MD3 ativo
- **WHEN** MD3 está ativo e uma notificação de erro é exibida
- **THEN** a notificação usa a variante/classe MD3 de erro

#### Scenario: Notificação de erro com Lumo ativo
- **WHEN** Lumo está ativo e uma notificação de erro é exibida
- **THEN** a notificação usa `NotificationVariant.LUMO_ERROR`

#### Scenario: Variante Lumo em classe compartilhada
- **WHEN** uma classe base compartilhada referencia `LUMO_*`
- **THEN** a regra ArchUnit falha

### Requirement: Estilo CSS-first
O código Java de view MUST NOT alterar estilos via `getStyle().set(...)`.
Todo estilo MUST ser definido como classe CSS em `themes/core/*.css` e
aplicado via `addClassName`/`addClassNames`.

#### Scenario: Estilo inline em view
- **WHEN** uma classe de view contém `getStyle().set(...)`
- **THEN** o validador de conformidade falha apontando o arquivo e a linha

#### Scenario: Estilo em CSS
- **WHEN** a view precisa de margem padrão
- **THEN** ela adiciona uma classe utilitária existente em vez de um valor inline

### Requirement: Direcionalidade com propriedades lógicas
O CSS da camada view MUST usar propriedades lógicas para direção
(`margin-inline-*`, `padding-inline-*`, `border-inline-*`,
`text-align: start/end`, `inset-inline-*`). Propriedades físicas direcionais
MUST NOT ser usadas no tema. Um teste Browserless MUST verificar a renderização
com `dir="rtl"`.

#### Scenario: Propriedade física no CSS
- **WHEN** um arquivo CSS do tema usa `margin-left`
- **THEN** o lint falha apontando arquivo e linha

#### Scenario: Renderização RTL
- **WHEN** uma view de referência é renderizada com `dir="rtl"`
- **THEN** ícones, alinhamento e espaçamento permanecem corretos no teste

### Requirement: Internacionalização completa da UI
Nenhum texto visível de UI pode ser literal em Java de view. Labels, help,
mensagens, descrições de ação e nomes de tipo de exceção MUST vir do Translator
(ADR-003).

#### Scenario: Texto literal em classe base
- **WHEN** uma classe base exibe uma string literal de UI
- **THEN** o validador de i18n falha apontando arquivo e linha

#### Scenario: Chave de tradução ausente
- **WHEN** uma chave usada não existe no bundle
- **THEN** o fallback documentado é aplicado e um warning é registrado

### Requirement: Anatomia padrão de página, formulário e diálogo
As classes base MUST seguir a anatomia padrão: página = toolbar + filtro +
lista + editor; formulário = `FormLayout` com `ResponsiveStep`; diálogo =
`DialogHeaderBar` + conteúdo + rodapé de ações. Tamanhos de página, formulário
e diálogo MUST vir de tokens, com defaults responsivos.

#### Scenario: Diálogo de entidade
- **WHEN** um diálogo de edição é aberto
- **THEN** ele usa o header padrão, ações no rodapé e tamanho máximo responsivo definido por token

#### Scenario: Tela pequena
- **WHEN** a viewport tem menos de 640px
- **THEN** o formulário usa uma coluna e o diálogo ocupa no máximo a largura disponível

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

### Requirement: Responsividade mobile-first verificável
A camada view MUST usar os breakpoints canônicos do Lumo (XS &lt; 640, S 640,
M 768, L 1024, XL 1440) como fonte única e MUST adotar defaults progressivos
de 1, 2, 4, 6 e 6 colunas em formulários. Larguras de diálogo, editor e painéis
MUST ser fluidas com limite de viewport; MUST NOT existir largura fixa em
pixels que cause overflow em 320px. A matriz de validação MUST cobrir 320,
360, 640, 768, 1024 e 1440 px, 200% de zoom e `dir="rtl"`.

#### Scenario: Formulário em 640px
- **WHEN** um formulário padrão é renderizado em 640px
- **THEN** ele usa 2 colunas, não 6

#### Scenario: Página de configuração em desktop
- **WHEN** a configuração do sistema é aberta em 1024px ou mais
- **THEN** ela usa mais de uma coluna

#### Scenario: Diálogo em 320px
- **WHEN** um diálogo é aberto em viewport de 320px
- **THEN** ele cabe na tela sem scroll horizontal

#### Scenario: Editor em tela baixa
- **WHEN** a altura da viewport é 600px
- **THEN** o editor ocupa no máximo 85% da altura

#### Scenario: Largura fixa
- **WHEN** uma view define largura fixa em pixels sem `clamp()`/`min()`/`max()`
- **THEN** o validador de responsividade falha apontando arquivo e linha

#### Scenario: Zoom e reflow
- **WHEN** a página é testada com 200% de zoom em 320px
- **THEN** não há scroll bidimensional (WCAG 1.4.10/1.4.4)

#### Scenario: Alvo de toque
- **WHEN** um botão ou ícone interativo é renderizado
- **THEN** o alvo tem ao menos 24x24 px (WCAG 2.5.8)

### Requirement: Gate automatizado de conformidade
Os validadores de acessibilidade, i18n, responsividade e componentes MUST
executar no build Maven e no CI, MUST falhar em severidade ERROR e MUST NOT
produzir falsos positivos conhecidos (por exemplo, exigir `aria-live` ou `role`
de todo componente não interativo).

#### Scenario: Violação crítica
- **WHEN** uma view contém um botão sem rótulo acessível
- **THEN** o build falha com a regra, o arquivo e a linha

#### Scenario: Componente não interativo
- **WHEN** um layout sem papel interativo é validado
- **THEN** o validador não reporta violação de `role`/`aria-live`

### Requirement: Detecção de drift do design system implementado
O build MUST comparar o catálogo e os tokens documentados com o uso real no
código e MUST reportar o drift por módulo. Uso de componente proibido ou token
órfão MUST falhar.

#### Scenario: Componente fora do catálogo
- **WHEN** uma view instancia um componente fora do catálogo gratuito
- **THEN** o relatório de drift falha

#### Scenario: Token documentado sem uso
- **WHEN** um token do catálogo não é referenciado por nenhum CSS ou Java
- **THEN** o relatório lista o token como órfão

### Requirement: Gate de acessibilidade WCAG 2.2 AA
Views representativas MUST ser validadas automaticamente contra WCAG 2.2 AA
em testes Browserless (axe-core ou checker oficial da Vaadin), e violações
bloqueantes MUST falhar o build.

#### Scenario: Contraste insuficiente
- **WHEN** um par texto/fundo tem contraste menor que 4.5:1 para texto normal
- **THEN** o gate falha com o seletor e o ratio medido

#### Scenario: View acessível
- **WHEN** a view representativa não tem violações bloqueantes
- **THEN** o gate passa e registra o relatório de acessibilidade

### Requirement: Revisão humana de acessibilidade e UX
Além dos gates automatizados, a change MUST incluir uma revisão manual de
teclado e leitor de tela das views de referência e MUST NOT declarar
acessibilidade AA somente com base em ferramentas automatizadas.

#### Scenario: Gate automatizado verde
- **WHEN** o axe-core não reporta violações
- **THEN** a revisão manual de teclado e screen reader ainda é obrigatória antes do encerramento

### Requirement: Stack de testes gratuita
Os testes da camada view MUST executar sobre ferramentas gratuitas do Vaadin
(Browserless Testing) e MUST NOT exigir TestBench como dependência obrigatória.

#### Scenario: Dependência TestBench
- **WHEN** um módulo de teste de view declara TestBench como dependência obrigatória
- **THEN** a verificação de dependências falha (salvo aprovação explícita documentada)

#### Scenario: Teste Browserless
- **WHEN** um teste de view é executado
- **THEN** ele roda no Browserless Testing sem licença comercial

### Requirement: Documentação e rastreabilidade
A mudança MUST atualizar `docs/design-system/`, `docs/ui/`, `UC-085`,
`RN-VIEW-001` e `TC-CDU085` para o novo contrato, e cada task MUST rastrear ao
menos um UC, uma RN e um TC.

#### Scenario: Novo token
- **WHEN** um token `--ia-*` é adicionado
- **THEN** ele aparece em `docs/design-system/` e no CSS, com o UC/RN/TC vinculado

#### Scenario: Task sem rastreabilidade
- **WHEN** uma task de `tasks.md` não referencia UC, RN e TC
- **THEN** `validate_change_readiness.py` falha
