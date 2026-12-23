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
| Versão | 1.0 |
| Status | Approved |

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

**Resultado Esperado:**
- Nenhuma string hardcoded na UI
- Todos os textos visíveis são traduzidos corretamente
- Troca de idioma funciona sem erros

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

---
*Este documento segue o padrão AI Unified Process (AIUP).*