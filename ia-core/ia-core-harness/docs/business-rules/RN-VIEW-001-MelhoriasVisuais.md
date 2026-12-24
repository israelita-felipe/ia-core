# RN: VIW-001 Melhorias Visuais

# Regras de Negócio - Módulo Melhorias Visuais (Views Vaadin)

## Metadados

| Campo | Valor |
|-------|-------|
| ID | RN-VIEW-001-MelhoriasVisuais |
| Nome | Regras de Melhorias Visuais para Views Vaadin |
| Descrição | Define regras de negócio para identidade visual consistente, acessibilidade WCAG 2.2 AA, responsividade mobile-first, internacionalização de elementos visuais, padronização de componentes e tokens de design na camada Vaadin view |
| Módulo | ia-core-view |
| Versão | 1.1 |
| Status | Approved |
| Aprovação | Aprovado pelo usuário em 2026-12-23 |
| Linked OpenSpec change | ia-core-view-ui-standardization |

## Visão Geral

Este documento define as regras de negócio para melhorias visuais na camada de apresentação Vaadin do projeto ia-core, garantindo identidade visual consistente, acessibilidade WCAG 2.2 nível AA, responsividade mobile-first e padronização de componentes.

## Entidades

### View
Representa uma interface de usuário Vaadin que segue o padrão IView e o design system do projeto.

### ViewModel
Representa o modelo de dados de uma view que segue o padrão IViewModel.

### DesignToken
Representa um token de design (cor, tipografia, espaçamento, tema) definido no design system.

#### Regras Implementadas

##### VIW_001 - IdentidadeVisualConsistenteRule
- **Nome**: Identidade Visual Consistente
- **Descrição**: Todas as views Vaadin devem seguir o design system padrão definido em ADR-056 e ADR-100.
- **Critérios**:
  - Views devem usar CSS custom properties do tema Vaadin (Lumo/Aura)
  - Cores devem ser definidas via variáveis CSS do design system
  - Tipografia deve seguir breakpoints padrão (XS, S, M, L, XL)
  - Espaçamento deve usar var(--lumo-space-*)
  - Componentes devem ter bordas sutis e sombras leves
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_002 - AcessibilidadeWCAG22Rule
- **Nome**: Acessibilidade WCAG 2.2 Nível AA
- **Descrição**: Todas as views devem ser acessíveis conforme WCAG 2.2 nível AA (ADR-057).
- **Critérios**:
  - Contraste de cores mínimo 4.5:1 para texto normal, 3:1 para texto grande
  - Focus indicators visíveis em todos os elementos interativos
  - Navegação completa por teclado
  - Suporte a high contrast mode (prefers-contrast: high)
  - Suporte a reduced motion (prefers-reduced-motion: reduce)
  - Labels em todos os campos de formulário
  - Skip links para conteúdo principal
  - Estrutura semântica HTML5
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_003 - ResponsividadeMobileFirstRule
- **Nome**: Responsividade Mobile-First
- **Descrição**: Todas as views devem ser responsivas seguindo abordagem mobile-first (ADR-056).
- **Critérios**:
  - Layout base para mobile (< 640px)
  - Media queries para telas maiores (S, M, L, XL)
  - FormLayout com responsive steps adequados
  - Componentes se adaptam a diferentes tamanhos de tela
  - Scroll funcional mesmo com barra ocultada
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_004 - InternacionalizacaoVisualRule
- **Nome**: Internacionalização de Elementos Visuais
- **Descrição**: Todo texto visível na UI deve ser internacionalizado via Translator (ADR-003).
- **Critérios**:
  - Labels de campos via $(Translator.LABEL.*)
  - Help text via $(Translator.HELP.*)
  - Mensagens de validação via $(Translator.VALIDATION.*)
  - Labels de botões via $(Translator.BOTAO.*)
  - Mensagens de negócio via $(Translator.MESSAGE.*)
  - Nenhuma string hardcoded na UI
  - Textos de classes base (`PageView`, `FormView`, `ExceptionDialogViewFactory`) via Translator, incluindo descrições de ação, ajuda e nomes de tipo de exceção
  - `ViewI18nValidator` executado no build, falhando em severidade ERRO com arquivo e linha do literal
  - Chave de tradução ausente usa o fallback documentado (exibir a chave) e registra warning no log
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_005 - PadronizacaoComponentesViewRule
- **Nome**: Padronização de Componentes de View
- **Descrição**: Componentes Vaadin devem seguir o padrão de 5 camadas (ADR-101) e padronização de componentes (ADR-100).
- **Critérios**:
  - PageView estende PageView<T> com @Route em kebab-case
  - FormView estende FormView<T> com binding via DTO.CAMPOS (ADR-040)
  - ListView estende ListView<T> com colunas tipadas
  - CollectionPageView para coleções em memória (ADR-099)
  - Subformulários como PageView embutido (ADR-101)
  - Abas (TabSheet) para formulários complexos (> 10 campos)
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_006 - TokensDeDesignRule
- **Nome**: Tokens de Design
- **Descrição**: Tokens de design (cores, tipografia, espaçamento) devem ser definidos e documentados em docs/design-system/.
- **Critérios**:
  - Cores primárias e secundárias definidas
  - Escala tipográfica documentada
  - Espaçamento padronizado
  - Temas (Lumo/Aura) configurados
  - Cada token vinculado ao UC correspondente em docs/use_cases/
- **Severidade**: AVISO
- **Referência CDU**: CDU085-MelhoriasVisuais

## Regra

Todas as regras VIW_001 a VIW_025 são obrigatórias para qualquer view Vaadin no ecossistema ia-core. Violação de regras com severidade ERRO bloqueia a liberação da view. Violação de regras com severidade AVISO requer justificativa documentada. As regras VIW_013 a VIW_025 consolidam o contrato da change `ia-core-view-ui-standardization` (padronização sobre os componentes gratuitos do Vaadin) e complementam, sem substituir, VIW_001 a VIW_012.

## Critérios

- [ ] Todas as views usam CSS custom properties do tema Vaadin (VIW_001)
- [ ] Contraste de cores atende WCAG 2.2 AA (mínimo 4.5:1 texto normal, 3:1 texto grande) (VIW_002)
- [ ] Focus indicators visíveis em todos os elementos interativos (VIW_002)
- [ ] Navegação completa por teclado (VIW_002)
- [ ] Layout responsivo mobile-first (VIW_003)
- [ ] Nenhuma string hardcoded na UI (VIW_004)
- [ ] PageView/FormView/ListView seguem padrão de 5 camadas (VIW_005)
- [ ] Tokens de design documentados em docs/design-system/ (VIW_006)
- [ ] Mensagens de erro sem tags HTML (VIW_007)
- [ ] Código de erro e trace-id exibidos no diálogo de exceção (VIW_008)
- [ ] Diálogo de impressão exibe PDF com dados da tela (VIW_009)
- [ ] ViewFactory.help() nunca retorna null (VIW_010)
- [ ] Tema MD3 ativável por configuração, com Lumo como padrão, tokens na direção correta, dark mode sincronizado e carregamento idempotente (VIW_011)
- [ ] Campos anotados com `@LgpdPersonalData(mask != NONE)` exibidos mascarados em listagens e logs, mantendo detalhe/edição completos (VIW_012)
- [ ] Camada semântica única `--ia-*` validada entre documentação, CSS e Java, sem duplicação de valores em Java (VIW_013)
- [ ] Design spec legível por máquina (tokens DTCG + catálogo) validada por linter contra CSS e código (VIW_014)
- [ ] Apenas componentes gratuitos do Vaadin; cada componente Pro tem alternativa gratuita e nenhum Pro é declarado (VIW_015)
- [ ] Componentes criados via fábricas/`Has*Creator`; nenhuma view concreta instancia componente cru (VIW_016)
- [ ] Variantes agnósticas de tema; nenhum `LUMO_*` em classes base compartilhadas (VIW_017)
- [ ] Nenhum `getStyle().set(...)` em views; estilos em classes CSS de `themes/core/` (VIW_018)
- [ ] Propriedades lógicas no CSS e renderização RTL verificada em teste Browserless (VIW_019)
- [ ] Abas com no máximo 2 níveis de conteúdo, um eixo por nível e toolbar distinta e sem formulário (VIW_020)
- [ ] Breakpoints canônicos (640/768/1024/1440) e matriz 320/360/640/768/1024/1440 px + 200% zoom + RTL validados (VIW_021)
- [ ] Validadores de acessibilidade, i18n, responsividade e componentes no build/CI, falhando em ERROR (VIW_022)
- [ ] Drift entre catálogo/tokens e uso real reportado; componente proibido ou token órfão falha (VIW_023)
- [ ] Revisão humana de acessibilidade e UX registrada antes do encerramento (VIW_024)
- [ ] Testes da camada view em Browserless Testing, sem TestBench obrigatório (VIW_025)

##### VIW_007 - ErroSemTagsHtmlRule
- **Nome**: Mensagem de Erro Sem Tags HTML
- **Descrição**: Mensagens de erro de validação não devem exibir tags HTML como texto cru; devem ser formatadas como texto legível para o usuário final.
- **Critérios**:
  - Mensagens de validação com múltiplos erros devem ser exibidas como lista de texto simples, não como HTML
  - Tags HTML (`<ol>`, `<li>`, etc.) não devem aparecer na interface do usuário
  - Cada erro deve ser exibido em linha separada com bullet ou numeração textual
  - Quebras de linha devem ser preservadas para leitura clara
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_008 - CodigoErroTraceIdRule
- **Nome**: Código de Erro e Trace-ID no Diálogo de Exceção
- **Descrição**: Diálogos de erro devem exibir código de erro, trace-id e informações relevantes para suporte e investigação.
- **Critérios**:
  - Código de erro (errorCode) deve ser exibido no cabeçalho do diálogo
  - Trace-ID / Correlation-ID deve ser exibido quando disponível para rastreamento
  - Nome da classe da exceção deve ser exibido para identificação técnica
  - Informações de suporte devem estar visíveis para print de tela
  - Stack trace deve estar disponível em seção colapsível (detalhes)
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_009 - ImpressaoPdfRule
- **Nome**: Impressão PDF com Dados da Tela
- **Descrição**: Diálogo de impressão deve exibir PDF com listagem dos dados da tela, não conteúdo em branco.
- **Critérios**:
  - Clicar em imprimir deve abrir diálogo com PDF contendo os dados do grid/listagem
  - PDF deve incluir cabeçalhos de coluna e dados visíveis na tela
  - Título do relatório deve ser informativo
  - Em caso de erro, diálogo deve exibir mensagem de erro clara, não conteúdo em branco
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_010 - ViewFactoryNaoNuloRule
- **Nome**: ViewFactory Nunca Retorna Null
- **Descrição**: ViewFactory.help() e outros métodos da fábrica nunca devem retornar null, evitando NullPointerException.
- **Critérios**:
  - helpDialogViewFactory deve ser inicializado com instância válida ou fallback
  - Qualquer chamada a viewFactory.help() deve retornar HelpDialogViewFactory válido
  - Construtor de ViewFactory deve validar dependências não-nulas
  - Pages e Forms que usam viewFactory.help() devem estar protegidos contra null
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_011 - Md3AtivacaoRuntimeRule
- **Nome**: Ativação do Tema MD3 em Runtime
- **Descrição**: O tema MD3 deve ser ativável por configuração sem quebrar o Lumo padrão, com precedência de tokens correta, dark mode sincronizado e carregamento idempotente.
- **Critérios**:
  - `ia-core.view.theme` aceita `lumo` (default) e `md3`; valor inválido falha no startup
  - Com MD3 ativo, `--md-sys-color-*` é a fonte dos tokens e `--lumo-*` espelha os valores MD3
  - Alternar claro/escuro preserva a estratégia MD3 ativa e sincroniza `data-theme` e `theme`
  - Aplicar o tema repetidamente não duplica `<link>`/`<style>`
  - A classe `md3-theme` só altera componentes quando MD3 está ativo
  - Pares de cor usados atendem WCAG 2.2 AA
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_012 - MascaramentoDeDadosPessoaisRule
- **Nome**: Mascaramento de Dados Pessoais Anotados com LGPD
- **Descrição**: Campos anotados com `@LgpdPersonalData(mask != NONE)` devem ser exibidos mascarados nas bordas de saída, sem alterar o dado persistido, o formulário de edição ou requisições de escrita.
- **Critérios**:
  - Colunas de listagem cujo campo está anotado exibem o valor mascarado; colunas não anotadas permanecem integrais
  - O valor completo não trafega para o DOM (mascaramento no servidor)
  - Respostas REST de listagem mascaram; respostas de detalhe/edição permanecem completas
  - `oldValue`/`newValue` da trilha de auditoria mascaram apenas os campos anotados
  - `MaskType.NONE` (default) mantém o comportamento anterior
  - Um valor mascarado reenviado em uma operação de escrita não sobrescreve o valor real persistido
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_013 - CamadaSemanticaTokensRule
- **Nome**: Camada Semântica Única de Tokens
- **Descrição**: `--ia-*` é a única camada pública semântica de tokens, definida em `themes/core/ia-tokens.css`, documentada em `docs/design-system/` e sem duplicação de valores em código Java.
- **Critérios**:
  - Todo token `--ia-*` documentado existe no CSS e todo token do CSS está documentado (script de tokens)
  - Em Lumo, cada `--ia-*` referencia o `--lumo-*` correspondente; com `data-md3-theme="active"`, referencia `--md-sys-*`/`--md3-*`
  - Nenhum valor de paleta é repetido em Java: registry, estratégia e factory leem os tokens do CSS
  - A precedência documentada é `--ia-*` (semântico) → tokens do tema → style properties `--vaadin-*`
  - Divergência entre documentação, CSS e Java falha o build com a lista de tokens divergentes
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_014 - DesignSpecLegivelPorMaquinaRule
- **Nome**: Especificação de Design Legível por Máquina
- **Descrição**: O design system deve ter representação legível por máquina - tokens no formato W3C DTCG e catálogo de componentes com metadados - além da documentação em prosa, validada por linter.
- **Critérios**:
  - Tokens em JSON no formato W3C DTCG e catálogo com categoria, fábrica e notas de acessibilidade
  - Linter valida a consistência entre especificação, CSS e código, apontando token/componente divergente
  - Componente usado fora do catálogo é reportado com o componente e a view
  - O formato é documentado em `docs/design-system/` (decisão registrada em OQ-VIEW-005)
  - A especificação é consumível por humano, agente de IA e validação automática
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_015 - CatalogoComponentesGratuitosRule
- **Nome**: Catálogo Restrito a Componentes Gratuitos
- **Descrição**: A camada view usa apenas componentes do tier gratuito do Vaadin; o catálogo documenta cada componente aprovado e uma alternativa gratuita para cada componente Pro.
- **Critérios**:
  - `docs/design-system/components.md` lista cada componente usado com finalidade, fábrica preferida e notas de acessibilidade
  - Cada componente Pro (Charts, CRUD, Grid Pro, Dashboard, Map, Rich Text Editor, Spreadsheet, Board, PDF Viewer) tem alternativa gratuita indicada
  - Nenhum `pom.xml` de módulo view declara componente comercial; a verificação de dependências falha com a mensagem do catálogo
  - Componente sem entrada no catálogo é reportado com o componente e a view
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_016 - CriacaoViaFabricasRule
- **Nome**: Criação de Componentes via Fábricas
- **Descrição**: Views concretas não instanciam componentes Vaadin diretamente; usam os criadores `Has*Creator` ou as fábricas do módulo. A instanciação direta fica restrita ao pacote de fábricas/criadores.
- **Critérios**:
  - `new <Componente Vaadin>` em view concreta é violação ArchUnit, com classe e linha
  - O pacote de fábricas/criadores é o único autorizado a instanciar componentes
  - Existem criadores para Button, DatePicker, NumberField, Grid column, Notification (agnóstica) e Badge
  - Cada criador aplica label, help, largura, variante e acessibilidade em um único ponto de criação
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_017 - VariantesAgnosticasDeTemaRule
- **Nome**: Variantes Agnósticas de Tema
- **Descrição**: Classes base compartilhadas não referenciam variantes `LUMO_*`; uma abstração de variante mapeia a intenção semântica para a variante do tema ativo (Lumo ou MD3).
- **Critérios**:
  - `LUMO_*` em classes base compartilhadas = 0 (ArchUnit)
  - Intenções de erro, sucesso, aviso, primária e contraste mapeadas para a variante/classe do tema ativo
  - Testes em ambos os temas verificam a variante/classe aplicada
  - Fallback documentado quando a variante não existe no tema
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_018 - CssFirstSemEstiloInlineRule
- **Nome**: CSS-first sem Estilo Inline
- **Descrição**: O código Java de view não altera estilos via `getStyle().set(...)`; todo estilo é uma classe CSS em `themes/core/*.css`, aplicada via `addClassName`/`addClassNames` (ADR-056).
- **Critérios**:
  - `getStyle().set(` em views = 0 (validador de conformidade e ArchUnit)
  - Classes utilitárias/semânticas em `themes/core/` com nomes estáveis e documentadas
  - `addClassName`/`addClassNames` é o único caminho de aplicação de estilo
  - Testes de UI dos módulos view verdes após a migração
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_019 - PropriedadesLogicasRtlRule
- **Nome**: Direcionalidade com Propriedades Lógicas e RTL
- **Descrição**: O CSS da camada view usa propriedades lógicas para direção; propriedades físicas direcionais são proibidas e a renderização com `dir="rtl"` é verificada em teste Browserless.
- **Critérios**:
  - `margin-left/right`, `padding-left/right`, `border-left/right`, `text-align: left/right` e `left/right` proibidos no tema; lint falha com arquivo e linha
  - Preferir `margin-inline-*`, `padding-inline-*`, `border-inline-*`, `text-align: start/end` e `inset-inline-*`
  - Teste Browserless renderiza view de referência com `dir="rtl"` e verifica ícones, alinhamento e espaçamento
  - Defeitos de RTL não são considerados cobertos apenas por axe-core, Playwright ou lint de propriedades lógicas: a verificação estrutural em runtime é obrigatória
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_020 - HierarquiaAbasProfundidadeMaximaRule
- **Nome**: Hierarquia de Abas com Profundidade Máxima 2
- **Descrição**: Uma jornada de UI tem no máximo dois níveis de abas de conteúdo (contêiner principal e detalhe), um eixo de agrupamento por nível, e o `TabSheet` de toolbar não conta como nível.
- **Critérios**:
  - Terceiro nível de abas de conteúdo é proibido; substituir por Accordion/Details, seções com título, master-detail ou sub-rota
  - `TabSheet` de toolbar é visualmente distinto, único por página e não contém conteúdo de formulário
  - No máximo 7 abas por nível; acima disso agrupar ou usar navegação lateral/seções
  - Rótulos via Translator, 1-2 palavras, sem caixa alta; ícone apenas acompanhado de texto
  - Conteúdo crítico na primeira aba; alta frequência primeiro e selecionada por padrão; seleção preservada e lazy-load de abas pesadas
  - Formulário curto (menos de 10 campos, sem coleções) não usa abas
  - Em viewport menor que 640px: scroll horizontal nas abas e aninhamento substituído por Accordion
  - Acessibilidade: teclado (setas, Home/End, Enter/Espaço), foco visível, rótulos únicos e painel associado
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_021 - BreakpointsCanonicosMatrizViewportsRule
- **Nome**: Breakpoints Canônicos e Matriz de Viewports
- **Descrição**: Os breakpoints canônicos do Lumo (XS < 640, S 640, M 768, L 1024, XL 1440 px) são a fonte única, e a responsividade é validada na matriz 320/360/640/768/1024/1440 px, 200% de zoom e RTL.
- **Critérios**:
  - `ScreenSize` reflete os breakpoints canônicos e a documentação de design system aponta para a mesma fonte
  - `FormLayout` progressivo 1/2/4/6/6 colunas; nenhum override força uma única coluna sempre
  - Larguras de diálogo, editor e painéis fluidas (`clamp()`/`min()`/`max()`), sem overflow em 320px
  - Matriz de teste executa no build: 320, 360, 640, 768, 1024 e 1440 px, 200% de zoom e `dir="rtl"`
  - Alvo de toque mínimo de 24x24 px (WCAG 2.5.8) e reflow sem scroll bidimensional (WCAG 1.4.10/1.4.4)
  - Grid em tela pequena prioriza colunas ou modo Card, sem colunas espremidas
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_022 - GateValidadoresBuildRule
- **Nome**: Gate Automatizado de Conformidade no Build
- **Descrição**: Os validadores de acessibilidade, i18n, responsividade e componentes executam no build Maven e no CI, falham em severidade ERROR e não produzem falsos positivos conhecidos.
- **Critérios**:
  - Profile Maven `view-conformance` e CI executam os validadores
  - Severidade ERROR bloqueia o build; cada violação reporta regra, arquivo e linha
  - `aria-live` somente para live regions; `role` somente para componentes interativos; comentários/constantes ignorados; erros deduplicados
  - Cada falso positivo conhecido tem teste de caso positivo e negativo
  - Baseline atual documentado; uma violação injetada faz o build falhar
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_023 - DriftDesignSystemRule
- **Nome**: Detecção de Drift do Design System Implementado
- **Descrição**: O build compara catálogo e tokens documentados com o uso real no código e reporta o drift por módulo.
- **Critérios**:
  - Relatório por módulo dos componentes instanciados, tokens referenciados e classes CSS usadas
  - Componente proibido usado ou token órfão falha o build
  - Divergências menores viram relatório (periodicidade decidida em OQ-VIEW-006)
  - O relatório é publicado como evidência da revisão
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_024 - RevisaoHumanaAcessibilidadeUxRule
- **Nome**: Revisão Humana de Acessibilidade e UX
- **Descrição**: Além dos gates automatizados, a change inclui revisão manual de teclado, foco, leitor de tela e UX das views de referência; conformidade AA nunca é declarada apenas por ferramenta.
- **Critérios**:
  - Checklist preenchido por view com teclado, foco, leitor de tela e UX
  - Achados e correções registrados; pendências justificadas
  - Gate automatizado verde não dispensa a revisão manual antes do encerramento
  - Revisão aprovada registrada antes de declarar acessibilidade AA
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_025 - StackTestesGratuitaRule
- **Nome**: Stack de Testes Gratuita (Browserless Testing)
- **Descrição**: Os testes da camada view executam sobre ferramentas gratuitas do Vaadin (Browserless Testing) e não exigem TestBench como dependência obrigatória.
- **Critérios**:
  - `mvn dependency:tree` dos módulos de teste view sem TestBench (salvo licença válida documentada em OQ-VIEW-002 e aprovação explícita)
  - Cada teste TestBench inventariado e mapeado para Browserless/Playwright antes da remoção
  - Cobertura equivalente comprovada após a migração
  - Os testes executam sem licença comercial
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

## Validadores

- `ViewVisualValidator` - Orquestra regras de identidade visual, acessibilidade e responsividade
- `ViewAccessibilityValidator` - Valida conformidade WCAG 2.2 AA
- `ViewI18nValidator` - Valida internacionalização de elementos visuais
- `ViewErrorDialogValidator` - Valida formatação de mensagens de erro, código de erro e trace-id
- `ViewPrintValidator` - Valida funcionamento do diálogo de impressão PDF
- `ViewNullSafetyValidator` - Valida ausência de NullPointerException em ViewFactory

### Scripts e gates da padronização (change ia-core-view-ui-standardization)

- `scripts/validate_tokens.py` - Valida tokens `--ia-*` entre documentação, CSS e Java e o contraste dos pares semânticos nos temas Lumo/MD3, claro/escuro
- Linter da design spec - Valida tokens no formato W3C DTCG e catálogo de componentes contra o CSS e o código
- Relatório de drift - Compara catálogo/tokens documentados com o uso real por módulo
- Regras ArchUnit - Fábricas, variantes agnósticas, ausência de estilo inline e profundidade de abas
- Testes Browserless - Matriz de viewports, RTL, abas, axe-core e migração de TestBench

## Padrão de Implementação

As regras de negócio seguem o padrão `BusinessRule<T>` do módulo ia-core-service:

```java
public class IdentidadeVisualConsistenteRule implements BusinessRule<ViewDTO> {
    @Override
    public String getCode() {
        return "VIW_001";
    }

    @Override
    public String getName() {
        return "Identidade Visual Consistente";
    }

    @Override
    public String getDescription() {
        return "View deve seguir o design system padrão (ADR-056, ADR-100)";
    }

    @Override
    public void validate(ViewDTO entity, ValidationResult result) {
        // Lógica de validação visual
    }
}
```

## Referências

- ADR-008: Arquitetura MVVM com ViewModel e ViewModelConfig
- ADR-056: Padrão de Customização de Componentes Vaadin com CSS
- ADR-057: Implementar WCAG 2.2 para Acessibilidade em Aplicações Vaadin
- ADR-100: Padrão de Padronização de Componentes de View
- ADR-101: Padrão de Construção de Views CRUD (Client, Manager, Config, ViewModel, View)
- ADR-003: Usar Translator para Internacionalização
- ADR-040: Usar Classe CAMPOS Aninhada para Constantes de DTO
- ADR-099: Padrão de Coleções em Formulários via CollectionPageView
- ADR-039: Testes de Interface (E2E) para Aplicações Vaadin (a decisão de TestBench é revisada pela migração para Browserless Testing, com aprovação)
- Service Base: `com.ia.core.service.rules.BusinessRule`

## Referências da padronização

- Change OpenSpec `ia-core-view-ui-standardization` (`proposal.md`, `design.md`, `specs/view-ui-standardization/spec.md`, `literature-review.md`)
- W3C Design Tokens Community Group: Design Tokens Format Module (DTCG)
- WCAG 2.2: 1.4.10 Reflow, 1.4.4 Resize text, 2.5.8 Target size (mínimo)
- Vaadin: Components, Themes (Aura/Lumo), Responsiveness e Pricing (tier gratuito)
- NN/g: Tabs, Used Right
- Yadav: Runtime BiDi Structural Verification (arXiv:2610.32934)
- Wiener, Ekholm & Haller: Modular Responsive Web Design using Element Queries (arXiv:1511.01223)