# TC-CDU085 - CDU085-MelhoriasVisuais

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: CDU085-MelhoriasVisuais (UC-085)
- **RN vinculado**: RN-VIEW-001-MelhoriasVisuais

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | CDU085-MelhoriasVisuais |
| Módulo | ia-core-view |
| Versão | 1.1 |
| Status | Approved |
| Aprovação | Aprovado pelo usuário em 2026-12-23 |
| Linked OpenSpec change | ia-core-view-ui-standardization |

## Identificadores de Casos de Teste

# TC-CDU085-001
# TC-CDU085-002
# TC-CDU085-003
# TC-CDU085-004
# TC-CDU085-005
# TC-CDU085-006
# TC-CDU085-007
# TC-CDU085-008
# TC-CDU085-009
# TC-CDU085-010
# TC-CDU085-011
# TC-CDU085-012
# TC-CDU085-013
# TC-CDU085-014
# TC-CDU085-015
# TC-CDU085-016
# TC-CDU085-017
# TC-CDU085-018
# TC-CDU085-019
# TC-CDU085-020
# TC-CDU085-021
# TC-CDU085-022
# TC-CDU085-023
# TC-CDU085-024
# TC-CDU085-025
# TC-CDU085-026
# TC-CDU085-027
# TC-CDU085-melhorias-visuais

## Cenários de Teste

### TC-CDU085-001: Identidade Visual Consistente

**Cenário:** Verificar que uma view Vaadin renderizada segue o design system padrão (cores, tipografia, espaçamento, componentes).

**Pré-condições:**
- Sistema ia-core em execução
- View Vaadin acessível via navegador
- Tema Vaadin configurado (Lumo ou Aura)

**Passos:**
1. Acessar uma view Vaadin do sistema (ex: página de listagem de entidades)
2. Verificar que cores usadas são variáveis CSS do tema (var(--lumo-*))
3. Verificar que tipografia segue breakpoints padrão (XS, S, M, L, XL)
4. Verificar que espaçamento usa var(--lumo-space-*)
5. Verificar que componentes têm bordas sutis e sombras leves

**Resultado Esperado:**
- View renderizada com identidade visual consistente com o design system
- Nenhuma cor hardcoded em CSS ou Java
- Tipografia responsiva funcionando em diferentes tamanhos de tela

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_001 - IdentidadeVisualConsistenteRule

### TC-CDU085-002: Acessibilidade WCAG 2.2 Nível AA

**Cenário:** Verificar conformidade com WCAG 2.2 nível AA em uma view Vaadin.

**Pré-condições:**
- Sistema ia-core em execução
- View Vaadin acessível via navegador
- Ferramenta de validação de acessibilidade (axe-core, Pa11y, etc.)

**Passos:**
1. Executar validação automatizada de acessibilidade na view
2. Verificar contraste de cores (mínimo 4.5:1 texto normal, 3:1 texto grande)
3. Verificar focus indicators visíveis em elementos interativos
4. Verificar navegação completa por teclado (Tab, Shift+Tab, Enter, Espaço, Escape)
5. Verificar suporte a high contrast mode
6. Verificar suporte a reduced motion
7. Verificar labels em todos os campos de formulário
8. Verificar estrutura semântica HTML5

**Resultado Esperado:**
- View atende todos os critérios WCAG 2.2 nível AA
- Relatório de validação de acessibilidade sem erros críticos
- Navegação por teclado funcional em todos os elementos interativos

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_002 - AcessibilidadeWCAG22Rule

### TC-CDU085-003: Responsividade Mobile-First

**Cenário:** Verificar que uma view Vaadin se adapta a diferentes tamanhos de tela.

**Pré-condições:**
- Sistema ia-core em execução
- View Vaadin acessível via navegador
- Dispositivo ou simulador de diferentes tamanhos de tela

**Passos:**
1. Acessar a view em tela mobile (< 640px)
2. Verificar que layout se adapta (1 coluna, componentes empilhados)
3. Acessar a view em tela tablet (>= 768px)
4. Verificar que layout se adapta (2-3 colunas quando aplicável)
5. Acessar a view em tela desktop (>= 1024px)
6. Verificar que layout se adapta (múltiplas colunas)
7. Verificar que FormLayout usa responsive steps adequados
8. Verificar que scroll funciona mesmo com barra oculta

**Resultado Esperado:**
- View responsiva em todos os tamanhos de tela
- Layout se adapta adequadamente a mobile, tablet e desktop
- Funcionalidade de scroll preservada em todas as resoluções

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_003 - ResponsividadeMobileFirstRule

### TC-CDU085-004: Internacionalização de Elementos Visuais

**Cenário:** Verificar que todo texto visível na UI é internacionalizado via Translator.

**Pré-condições:**
- Sistema ia-core em execução
- View Vaadin com formulário e botões
- Arquivo de propriedades de tradução (messages_pt_BR.properties)

**Passos:**
1. Alterar locale do sistema para pt-BR
2. Verificar que labels de campos são traduzidos via $(Translator.LABEL.*)
3. Verificar que help text é traduzido via $(Translator.HELP.*)
4. Verificar que mensagens de validação são traduzidas via $(Translator.VALIDATION.*)
5. Verificar que labels de botões são traduzidos via $(Translator.BOTAO.*)
6. Verificar que mensagens de negócio são traduzidas via $(Translator.MESSAGE.*)
7. Alterar locale para en-US
8. Verificar que textos mudam para o novo idioma
9. Acessar uma classe base (PageView, FormView, ExceptionDialogViewFactory) e verificar que descrições de ação, ajuda e nomes de tipo de exceção estão traduzidos
10. Executar `ViewI18nValidator` no build e verificar que um literal de UI injetado falha com arquivo e linha
11. Simular uma chave de tradução ausente e verificar o fallback documentado (chave exibida) com warning no log

**Resultado Esperado:**
- Nenhuma string hardcoded na UI
- Todos os textos visíveis são traduzidos corretamente
- Troca de idioma funciona sem erros
- Classes base sem literais de UI (incluindo nomes de tipo de exceção)
- Validador de i18n no build falha em literal de UI
- Chave ausente usa fallback documentado e registra warning

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_004 - InternacionalizacaoVisualRule

### TC-CDU085-005: Padronização de Componentes de View

**Cenário:** Verificar que componentes Vaadin seguem o padrão de 5 camadas e padronização de componentes.

**Pré-condições:**
- Sistema ia-core em execução
- View CRUD completa (PageView, FormView, ListView)

**Passos:**
1. Verificar que PageView estende PageView<T> com @Route em kebab-case
2. Verificar que FormView estende FormView<T> com binding via DTO.CAMPOS (ADR-040)
3. Verificar que ListView estende ListView<T> com colunas tipadas e ordenação
4. Verificar que CollectionPageView é usado para coleções em memória (ADR-099)
5. Verificar que subformulários são PageView embutido (ADR-101)
6. Verificar que abas (TabSheet) são usadas para formulários complexos (> 10 campos)
7. Verificar que nenhuma lógica de negócio está na View

**Resultado Esperado:**
- Componentes seguem padrão de 5 camadas (ADR-101)
- Binding via constantes CAMPOS do DTO (ADR-040)
- Nenhuma string hardcoded para labels ou validações
- Separação de responsabilidades respeitada (View sem lógica de negócio)

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_005 - PadronizacaoComponentesViewRule

### TC-CDU085-006: Tokens de Design

**Cenário:** Verificar que tokens de design estão definidos e documentados.

**Pré-condições:**
- Diretório docs/design-system/ existente
- Arquivos de tokens de design (cores, tipografia, espaçamento, temas)

**Passos:**
1. Verificar que cores primárias e secundárias estão definidas em docs/design-system/
2. Verificar que escala tipográfica está documentada
3. Verificar que espaçamento está padronizado
4. Verificar que temas Vaadin (Lumo/Aura) estão configurados
5. Verificar que cada token está vinculado ao UC correspondente

**Resultado Esperado:**
- Tokens de design documentados em docs/design-system/
- Cada token vinculado ao UC correspondente
- Cores, tipografia e espaçamento padronizados

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_006 - TokensDeDesignRule

### TC-CDU085-007: Fluxo de Exceção - Tradução Ausente

**Cenário:** Verificar comportamento quando uma chave de tradução não é encontrada.

**Pré-condições:**
- Sistema ia-core em execução
- View com campo sem tradução configurada

**Passos:**
1. Acessar a view com campo sem tradução
2. Verificar que o sistema exibe a chave como fallback
3. Verificar que um warning é registrado no log
4. Verificar que o sistema permanece em estado consistente

**Resultado Esperado:**
- Chave de tradução exibida como fallback
- Warning registrado no log
- Sistema permanece funcional sem erros

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_004 - InternacionalizacaoVisualRule

### TC-CDU085-008: Fluxo de Exceção - Erro de Renderização

**Cenário:** Verificar comportamento quando ocorre erro de renderização em uma view.

**Pré-condições:**
- Sistema ia-core em execução
- View com erro de renderização simulado

**Passos:**
1. Tentar renderizar a view com erro
2. Verificar que mensagem de erro internacionalizada é exibida
3. Verificar que o sistema permanece em estado consistente
4. Verificar que o usuário pode navegar para outra view

**Resultado Esperado:**
- Mensagem de erro internacionalizada exibida
- Sistema permanece consistente
- Usuário pode continuar usando outras funcionalidades

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_002 - AcessibilidadeWCAG22Rule

### TC-CDU085-009: Mensagem de Erro Sem Tags HTML

**Cenário:** Verificar que mensagens de validação não exibem tags HTML como texto cru.

**Pré-condições:**
- Sistema ia-core em execução
- View com formulário de cadastro de evento
- Dados inválidos que causam ValidationException com múltiplos erros

**Passos:**
1. Tentar salvar evento com campos obrigatórios preenchidos incorretamente
2. Verificar que diálogo de erro é exibido
3. Verificar que mensagem NÃO contém tags HTML como `<ol>`, `<li>`
4. Verificar que cada erro é exibido em linha separada de forma legível
5. Verificar que o texto é puro, sem markup HTML

**Resultado Esperado:**
- Mensagem de erro exibida como texto simples, sem tags HTML
- Cada erro de validação em linha separada
- Texto legível para o usuário final

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_007 - ErroSemTagsHtmlRule

### TC-CDU085-010: Código de Erro, Trace-ID e Informações de Suporte

**Cenário:** Verificar que diálogo de exceção exibe código de erro, trace-id e informações para investigação.

**Pré-condições:**
- Sistema ia-core em execução
- View que gera exceção com error code e correlation id

**Passos:**
1. Executar operação que gere exceção (ex: salvar evento com dados inválidos)
2. Verificar que diálogo de erro é exibido
3. Verificar que código de erro (errorCode) está visível no diálogo
4. Verificar que trace-id / correlation-id está visível quando disponível
5. Verificar que nome da classe da exceção está visível para identificação técnica
6. Verificar que informações são suficientes para um print de tela servir de subsídio à investigação

**Resultado Esperado:**
- Código de erro exibido no diálogo
- Trace-ID exibido quando disponível
- Nome da classe da exceção exibido
- Informações de suporte visíveis para print de tela

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_008 - CodigoErroTraceIdRule

### TC-CDU085-011: Diálogo de Impressão Exibe PDF com Dados

**Cenário:** Verificar que clicar em imprimir exibe PDF com listagem dos dados da tela.

**Pré-condições:**
- Sistema ia-core em execução
- PageView com listagem de dados visíveis
- Botão de impressão disponível na toolbar

**Passos:**
1. Navegar para uma página com dados listados (ex: listagem de eventos)
2. Clicar no botão de imprimir
3. Verificar que diálogo de impressão é aberto
4. Verificar que PDF é exibido com os dados da tela
5. Verificar que cabeçalhos de coluna estão presentes no PDF
6. Verificar que o conteúdo NÃO está em branco

**Resultado Esperado:**
- Diálogo de impressão aberto com PDF
- PDF contém dados da listagem da tela
- Cabeçalhos de coluna visíveis no PDF
- Conteúdo não está em branco

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_009 - ImpressaoPdfRule

### TC-CDU085-012: ViewFactory.help() Não Retorna Null

**Cenário:** Verificar que ViewFactory.help() nunca retorna null, evitando NullPointerException.

**Pré-condições:**
- Sistema ia-core em execução
- PageView ou FormView que usa viewFactory.help()
- ViewFactory injetado corretamente

**Passos:**
1. Acessar uma view que usa HelpOnlineComponent (PageView ou FormView)
2. Verificar que view é renderizada sem NullPointerException
3. Verificar que botão de ajuda funciona corretamente
4. Verificar que não há erro de "viewFactory is null" nos logs

**Resultado Esperado:**
- View renderizada sem NullPointerException
- viewFactory.help() retorna HelpDialogViewFactory válido
- Nenhum erro de null pointer nos logs

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_010 - ViewFactoryNaoNuloRule

### TC-CDU085-013: Tema MD3 Ativo em Runtime

**Cenário:** Verificar que `ia-core.view.theme=md3` ativa o tema MD3, que claro/escuro preserva o tema e que não há duplicação de estilos.

**Pré-condições:**
- Sistema ia-core em execução
- Propriedade `ia-core.view.theme=md3`
- View com `DesignSystemApplier` aplicado

**Passos:**
1. Iniciar a aplicação com `ia-core.view.theme=md3`
2. Inspecionar o `<html>`: deve conter `data-md3-theme="active"`
3. Verificar os 4 `<link>` MD3 (tokens, bridge, components, utilities) no `<head>`
4. Ler `getComputedStyle(document.documentElement).getPropertyValue('--md-sys-color-primary')`: deve ser o valor MD3, não o do Lumo
5. Alternar para escuro: `data-theme="dark"` e `theme="dark"` devem estar presentes, com tokens MD3 dark
6. Alternar de volta para claro e reaplicar o tema 3 vezes
7. Contar os `<link>` MD3: deve continuar 1 por arquivo

**Resultado Esperado:**
- MD3 ativo com `data-md3-theme="active"`
- 4 stylesheets MD3 carregados uma única vez
- Tokens MD3 prevalecem sobre Lumo
- Dark mode sincroniza `data-theme` e `theme`
- Nenhum `<link>`/`<style>` duplicado

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_011 - Md3AtivacaoRuntimeRule

### TC-CDU085-014: Mascaramento de Dados Pessoais Anotados com LGPD

**Cenário:** Verificar que campos anotados com `@LgpdPersonalData(mask != NONE)` são exibidos mascarados em listagens e logs, sem alterar detalhe, edição ou escrita.

**Pré-condições:**
- Sistema ia-core em execução
- DTO com campo anotado (ex.: `email` com `mask = EMAIL`) e campo não anotado
- `MaskType.NONE` como default nos demais DTOs

**Passos:**
1. Abrir uma listagem Vaadin que exiba o DTO e verificar que a coluna anotada mostra o valor mascarado e a não anotada o valor integral
2. Inspecionar o DOM e verificar que o valor completo do campo mascarado não está presente
3. Consultar o endpoint REST de listagem e verificar o campo mascarado no JSON
4. Consultar o endpoint REST de detalhe e verificar o campo completo
5. Enviar um DTO para criação/atualização e verificar que o valor enviado é usado como recebido
6. Reenviar um valor mascarado em uma atualização e verificar que o valor real persistido é preservado
7. Verificar `oldValue`/`newValue` da trilha de auditoria: apenas os campos anotados aparecem mascarados
8. Verificar um DTO sem `mask` explícito: exibição e log permanecem integrais

**Resultado Esperado:**
- Listagem e log mascaram apenas os campos anotados
- Detalhe/edição e escrita permanecem completos
- Valor mascarado nunca sobrescreve o valor real
- Nenhuma mudança de comportamento para DTOs sem `mask`

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_012 - MascaramentoDeDadosPessoaisRule

### TC-CDU085-015: Camada Semântica Única de Tokens

**Cenário:** Verificar que `--ia-*` é a única camada pública semântica de tokens, consistente entre documentação, CSS e Java, sem duplicação de valores de paleta em código Java.

**Pré-condições:**
- Repositório com `themes/core/ia-tokens.css` e documentação de tokens em `docs/design-system/`
- `scripts/validate_tokens.py` disponível e executável
- Temas Lumo e MD3 configurados (`data-md3-theme="active"` ativável)

**Passos:**
1. Executar `python3 scripts/validate_tokens.py` e verificar que todo token `--ia-*` documentado existe no CSS e todo token do CSS está documentado
2. Com Lumo ativo, inspecionar uma view de referência no navegador e verificar que cada `--ia-*` computa para o `--lumo-*` correspondente
3. Ativar `data-md3-theme="active"` e verificar que os mesmos `--ia-*` passam a referenciar `--md-sys-*`/`--md3-*`
4. Grepar valores de paleta (ex.: hexadecimais) nas classes Java do registry, da estratégia e da factory de tema e verificar que nenhum valor aparece duplicado em Java
5. Verificar que a precedência documentada é `--ia-*` (semântico) → tokens do tema → style properties `--vaadin-*`
6. Injetar temporariamente um token divergente (documentado e ausente no CSS) e rodar o script de novo: o build deve falhar listando o token divergente

**Resultado Esperado:**
- Documentação, CSS e Java consistentes para todos os tokens `--ia-*`
- `--ia-*` referencia `--lumo-*` em Lumo e `--md-sys-*`/`--md3-*` com MD3 ativo
- Nenhum valor de paleta repetido em Java
- Divergência injetada falha o build com a lista de tokens divergentes

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_013 - CamadaSemanticaTokensRule

### TC-CDU085-016: Especificação de Design Legível por Máquina

**Cenário:** Verificar que o design system possui representação legível por máquina (tokens W3C DTCG e catálogo de componentes com metadados), validada por linter contra CSS e código.

**Pré-condições:**
- `docs/design-system/` com tokens em JSON (W3C DTCG) e catálogo de componentes
- Linter da design spec configurado no build
- Decisão de formato registrada em OQ-VIEW-005

**Passos:**
1. Abrir o JSON de tokens e validar o formato W3C DTCG (`$value`, `$type`, agrupamento por categoria)
2. Verificar que o catálogo lista cada componente com categoria, fábrica e notas de acessibilidade
3. Executar o linter da design spec e verificar que ele compara especificação × CSS × código
4. Injetar um token divergente entre o JSON e o CSS: o linter deve apontar o token
5. Usar em uma view um componente fora do catálogo: o linter deve reportar o componente e a view
6. Verificar em `docs/design-system/` a documentação do formato e a referência a OQ-VIEW-005

**Resultado Esperado:**
- Tokens válidos em DTCG e catálogo completo com metadados
- Linter detecta divergência de token e componente fora do catálogo (com componente e view)
- Formato documentado e consumível por humano, agente de IA e validação automática

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_014 - DesignSpecLegivelPorMaquinaRule

### TC-CDU085-017: Catálogo Restrito a Componentes Gratuitos

**Cenário:** Verificar que a camada view usa apenas componentes do tier gratuito do Vaadin e que o catálogo documenta cada componente aprovado, com alternativa gratuita para cada componente Pro.

**Pré-condições:**
- `docs/design-system/components.md` existente
- `pom.xml` dos módulos view com dependências Vaadin
- Lista de componentes Pro conhecida (Charts, CRUD, Grid Pro, Dashboard, Map, Rich Text Editor, Spreadsheet, Board, PDF Viewer)

**Passos:**
1. Verificar que `components.md` lista cada componente usado com finalidade, fábrica preferida e notas de acessibilidade
2. Para cada componente Pro listado, verificar que há uma alternativa gratuita indicada
3. Executar `mvn dependency:tree` nos módulos view e verificar que nenhuma dependência comercial (Charts, CRUD, Grid Pro, Dashboard, Map, Rich Text Editor, Spreadsheet, Board, PDF Viewer) está declarada
4. Declarar temporariamente uma dependência Pro em um `pom.xml` de teste e rodar a verificação de dependências: deve falhar com a mensagem do catálogo
5. Usar um componente sem entrada no catálogo em uma view e rodar o linter: deve reportar o componente e a view

**Resultado Esperado:**
- Catálogo completo com alternativa gratuita para cada componente Pro
- Nenhum componente comercial declarado nos módulos view
- Verificação falha para dependência Pro declarada e para componente fora do catálogo

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_015 - CatalogoComponentesGratuitosRule

### TC-CDU085-018: Criação de Componentes via Fábricas

**Cenário:** Verificar que views concretas não instanciam componentes Vaadin diretamente e usam `Has*Creator`/fábricas, com a instanciação direta restrita ao pacote de fábricas/criadores.

**Pré-condições:**
- Módulo view compilado
- Regra ArchUnit de fábricas configurada no build
- Criadores para Button, DatePicker, NumberField, Grid column, Notification (agnóstica) e Badge

**Passos:**
1. Executar a regra ArchUnit e verificar que `new <Componente Vaadin>` em view concreta é violação reportada com classe e linha
2. Inspecionar o pacote de fábricas/criadores e verificar que é o único autorizado a instanciar componentes
3. Verificar a existência dos criadores: Button, DatePicker, NumberField, Grid column, Notification (agnóstica) e Badge
4. Para cada criador, verificar que label, help, largura, variante e acessibilidade são aplicados em um único ponto de criação
5. Injetar temporariamente um `new Button()` em uma view concreta e rodar o build: a regra deve falhar indicando classe e linha

**Resultado Esperado:**
- Nenhuma instanciação direta de componente em views concretas
- Instanciação restrita ao pacote de fábricas/criadores
- Criadores cobrem os componentes listados e centralizam a configuração
- Violação injetada falha com classe e linha

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_016 - CriacaoViaFabricasRule

### TC-CDU085-019: Variantes Agnósticas de Tema

**Cenário:** Verificar que classes base compartilhadas não referenciam variantes `LUMO_*` e que a abstração de variante mapeia a intenção semântica para a variante/classe do tema ativo (Lumo ou MD3).

**Pré-condições:**
- Classes base compartilhadas compiladas (ex.: fábricas de botão e de notificação)
- Testes de UI disponíveis para os temas Lumo e MD3
- Regra ArchUnit de variantes agnósticas configurada

**Passos:**
1. Executar a regra ArchUnit e verificar `LUMO_*` em classes base compartilhadas = 0
2. Verificar que as intenções erro, sucesso, aviso, primária e contraste estão mapeadas para a variante/classe do tema ativo
3. Rodar os testes de UI com Lumo e verificar a variante/classe aplicada para cada intenção
4. Rodar os testes de UI com MD3 e verificar a variante/classe aplicada para cada intenção
5. Verificar a documentação do fallback quando a variante não existe no tema

**Resultado Esperado:**
- Zero referências `LUMO_*` em classes base compartilhadas
- Intenções semânticas mapeadas corretamente em ambos os temas
- Fallback documentado quando a variante não existe no tema

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_017 - VariantesAgnosticasDeTemaRule

### TC-CDU085-020: CSS-first sem Estilo Inline

**Cenário:** Verificar que o código Java de view não altera estilos via `getStyle().set(...)` e que todo estilo é classe CSS em `themes/core/*.css`, aplicada via `addClassName`/`addClassNames`.

**Pré-condições:**
- `themes/core/` com as classes CSS utilitárias/semânticas
- Validador de conformidade e regra ArchUnit de estilo inline no build
- Testes de UI dos módulos view

**Passos:**
1. Grepar `getStyle().set(` nos módulos view e confirmar zero ocorrências
2. Executar o validador de conformidade e a regra ArchUnit: ambos devem reportar zero violações
3. Verificar que as classes utilitárias/semânticas de `themes/core/` têm nomes estáveis e estão documentadas
4. Inspecionar uma view de referência e verificar que `addClassName`/`addClassNames` é o único caminho de aplicação de estilo
5. Rodar os testes de UI dos módulos view e verificar que passam após a migração

**Resultado Esperado:**
- Zero `getStyle().set(...)` em views
- Estilos aplicados apenas por classe CSS via `addClassName`/`addClassNames`
- Classes CSS documentadas e testes de UI verdes

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_018 - CssFirstSemEstiloInlineRule

### TC-CDU085-021: Direcionalidade com Propriedades Lógicas e RTL

**Cenário:** Verificar que o CSS usa propriedades lógicas, que propriedades físicas direcionais são proibidas e que a renderização com `dir="rtl"` é verificada em teste Browserless.

**Pré-condições:**
- `themes/core/` com o CSS da camada view
- Lint de propriedades lógicas configurado
- Teste Browserless de RTL disponível

**Passos:**
1. Executar o lint e verificar `margin-left/right`, `padding-left/right`, `border-left/right`, `text-align: left/right` e `left/right` proibidos no tema, com falha contendo arquivo e linha
2. Verificar que o CSS usa `margin-inline-*`, `padding-inline-*`, `border-inline-*`, `text-align: start/end` e `inset-inline-*`
3. Rodar o teste Browserless que renderiza a view de referência com `dir="rtl"`
4. No teste, verificar ícones, alinhamento e espaçamento sob RTL
5. Confirmar que axe-core, Playwright ou o lint de propriedades lógicas sozinhos não são aceitos como cobertura: a verificação estrutural em runtime é obrigatória

**Resultado Esperado:**
- Nenhuma propriedade física direcional no tema
- Lint falha com arquivo e linha quando uma propriedade física é injetada
- Teste Browserless RTL verifica em runtime ícones, alinhamento e espaçamento

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_019 - PropriedadesLogicasRtlRule

### TC-CDU085-022: Hierarquia de Abas com Profundidade Máxima 2

**Cenário:** Verificar que uma jornada de UI tem no máximo dois níveis de abas de conteúdo, um eixo de agrupamento por nível, e que o `TabSheet` de toolbar não conta como nível.

**Pré-condições:**
- View de referência com abas (ex.: formulário complexo com `TabSheet`)
- Regra ArchUnit de profundidade de abas configurada
- Navegador com viewport ajustável

**Passos:**
1. Inspecionar a hierarquia de abas da view: no máximo nível 1 (contêiner principal) e nível 2 (detalhe)
2. Tentar adicionar um terceiro nível de abas de conteúdo: a regra ArchUnit deve falhar (substituir por Accordion/Details, seções com título, master-detail ou sub-rota)
3. Verificar que o `TabSheet` de toolbar é visualmente distinto, único por página e sem conteúdo de formulário
4. Contar abas por nível: no máximo 7; rótulos via Translator, 1-2 palavras, sem caixa alta; ícone apenas acompanhado de texto
5. Verificar conteúdo crítico na primeira aba, alta frequência primeiro e selecionada por padrão; trocar de aba e voltar: seleção preservada; aba pesada com lazy-load
6. Abrir um formulário curto (menos de 10 campos, sem coleções) e verificar que não usa abas
7. Em viewports de 320, 360 e 640 px: scroll horizontal nas abas e aninhamento substituído por Accordion
8. Navegar por teclado: setas, Home/End, Enter/Espaço com foco visível, rótulos únicos e painel associado

**Resultado Esperado:**
- Máximo 2 níveis de abas, um eixo por nível
- Toolbar visualmente distinta e sem formulário
- Máximo 7 abas por nível, com rótulos i18n curtos
- Primeira aba crítica e selecionada por padrão; seleção preservada; lazy-load de abas pesadas
- Formulário curto sem abas
- Em 320/360/640 px: scroll horizontal e Accordion
- Navegação por teclado e acessibilidade completas

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_020 - HierarquiaAbasProfundidadeMaximaRule

### TC-CDU085-023: Breakpoints Canônicos e Matriz de Viewports

**Cenário:** Verificar que os breakpoints canônicos do Lumo são a fonte única e que a responsividade é validada na matriz 320/360/640/768/1024/1440 px, 200% de zoom e RTL.

**Pré-condições:**
- `ScreenSize` e documentação do design system
- Teste Browserless com a matriz de viewports
- View de referência com FormLayout, diálogo, editor e Grid

**Passos:**
1. Verificar que `ScreenSize` reflete XS < 640, S 640, M 768, L 1024, XL 1440 px e que a documentação aponta para a mesma fonte
2. Verificar `FormLayout` progressivo 1/2/4/6/6 colunas e que nenhum override força uma única coluna sempre
3. Verificar que larguras de diálogo, editor e painéis usam `clamp()`/`min()`/`max()` e que não há overflow em 320px
4. Executar a matriz de teste no build com viewports 320, 360, 640, 768, 1024 e 1440 px
5. Repetir a matriz com 200% de zoom e com `dir="rtl"`
6. Medir alvos de toque: mínimo 24x24 px (WCAG 2.5.8); verificar reflow sem scroll bidimensional (WCAG 1.4.10/1.4.4)
7. Em tela pequena, verificar que o Grid prioriza colunas ou modo Card, sem colunas espremidas

**Resultado Esperado:**
- Breakpoints canônicos como fonte única
- FormLayout progressivo e larguras fluidas sem overflow em 320px
- Matriz completa (6 viewports + 200% zoom + RTL) executando no build
- Alvos de toque e reflow conformes com WCAG
- Grid adaptado em tela pequena

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_021 - BreakpointsCanonicosMatrizViewportsRule

### TC-CDU085-024: Gate Automatizado de Conformidade no Build

**Cenário:** Verificar que os validadores de acessibilidade, i18n, responsividade e componentes rodam no build Maven e no CI, falham em severidade ERROR e não produzem falsos positivos conhecidos.

**Pré-condições:**
- Profile Maven `view-conformance` configurado
- Pipeline de CI executando o profile
- Baseline atual documentado

**Passos:**
1. Executar `mvn -Pview-conformance verify` e verificar que os validadores de acessibilidade, i18n, responsividade e componentes rodam
2. Verificar que o CI executa o mesmo profile
3. Injetar uma violação (ex.: string hardcoded na UI) e verificar que o build falha em ERROR reportando regra, arquivo e linha
4. Verificar os casos de ruído: `aria-live` somente para live regions; `role` somente para componentes interativos; comentários/constantes ignorados; erros deduplicados
5. Para cada falso positivo conhecido, verificar que há teste de caso positivo e negativo
6. Comparar o resultado com o baseline documentado

**Resultado Esperado:**
- Profile Maven e CI executam os validadores
- Severidade ERROR bloqueia o build com regra, arquivo e linha
- Casos de ruído tratados e falsos positivos cobertos por testes
- Baseline consistente e violação injetada detectada

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_022 - GateValidadoresBuildRule

### TC-CDU085-025: Detecção de Drift do Design System Implementado

**Cenário:** Verificar que o build compara catálogo e tokens documentados com o uso real no código e reporta o drift por módulo.

**Pré-condições:**
- Catálogo (`components.md`) e tokens documentados
- Relatório de drift configurado no build
- Periodicidade definida em OQ-VIEW-006

**Passos:**
1. Gerar o relatório de drift e verificar, por módulo, os componentes instanciados, tokens referenciados e classes CSS usadas
2. Usar um componente proibido em uma view: o build deve falhar
3. Referenciar um token órfão (sem uso por nenhum componente): o build deve falhar
4. Introduzir uma divergência menor (ex.: classe CSS documentada e não usada): deve virar item de relatório, não falha
5. Verificar que o relatório é publicado como evidência da revisão
6. Verificar a periodicidade de publicação conforme OQ-VIEW-006

**Resultado Esperado:**
- Relatório por módulo com componentes, tokens e classes CSS
- Componente proibido e token órfão falham o build
- Divergências menores registradas no relatório
- Relatório publicado como evidência

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_023 - DriftDesignSystemRule

### TC-CDU085-026: Revisão Humana de Acessibilidade e UX

**Cenário:** Verificar que, além dos gates automatizados, a change inclui revisão manual de teclado, foco, leitor de tela e UX das views de referência, com registro e aprovação.

**Pré-condições:**
- Views de referência definidas
- Checklist manual disponível (teclado, foco, leitor de tela, UX)
- Gate automatizado verde

**Passos:**
1. Preencher o checklist por view: navegação apenas por teclado, ordem e visibilidade de foco, leitor de tela (NVDA/VoiceOver ou equivalente) e UX
2. Registrar achados e correções; justificar pendências
3. Confirmar que gate automatizado verde NÃO dispensa a revisão manual antes do encerramento
4. Verificar que a revisão aprovada está registrada antes de declarar acessibilidade AA

**Resultado Esperado:**
- Checklist preenchido por view
- Achados e correções registrados, pendências justificadas
- Revisão manual obrigatória mesmo com gate verde
- Aprovação registrada antes da declaração de conformidade AA

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_024 - RevisaoHumanaAcessibilidadeUxRule

### TC-CDU085-027: Stack de Testes Gratuita (Browserless Testing)

**Cenário:** Verificar que os testes da camada view executam sobre ferramentas gratuitas do Vaadin (Browserless Testing), sem TestBench como dependência obrigatória.

**Pré-condições:**
- Módulos de teste view configurados
- Inventário de testes TestBench existente
- Ambiente sem licença comercial

**Passos:**
1. Executar `mvn dependency:tree` nos módulos de teste view e verificar a ausência de TestBench (salvo licença válida documentada em OQ-VIEW-002 e aprovação explícita)
2. Verificar que cada teste TestBench inventariado está mapeado para Browserless/Playwright antes da remoção
3. Rodar a suíte migrada e comparar a cobertura com a anterior: cobertura equivalente comprovada
4. Executar a suíte sem licença comercial e verificar que passa

**Resultado Esperado:**
- Nenhuma dependência obrigatória de TestBench
- Inventário mapeado antes da remoção
- Cobertura equivalente comprovada
- Suíte verde sem licença comercial

**Referência CDU:** CDU085-MelhoriasVisuais
**Referência RN:** VIW_025 - StackTestesGratuitaRule

---
*Este documento segue o padrão AI Unified Process (AIUP).*