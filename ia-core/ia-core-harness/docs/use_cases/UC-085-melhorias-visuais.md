# UC-085 - Melhorias Visuais

## Identificador
UC-085

## Título
Melhorias Visuais

## Objetivo
Aprimorar a aparência, usabilidade e acessibilidade das views Vaadin no ecossistema ia-core, aplicando o design system padrão (ADR-056), conformidade com WCAG 2.2 (ADR-057), e padronização de componentes de view (ADR-100, ADR-101). A padronização é verificável: uma camada semântica única de tokens `--ia-*`, um catálogo restrito aos componentes gratuitos do Vaadin, fábricas obrigatórias, variantes agnósticas de tema, CSS-first sem estilo inline, i18n, propriedades lógicas para RTL, hierarquia de abas com profundidade máxima 2 e responsividade mobile-first validada em matriz de viewports.

## Rastreabilidade
- Fonte: Requisição de melhorias visuais na camada Vaadin view
- Artefato OpenSpec: change `2026-12-16-melhorias-visuais`
- Artefato OpenSpec complementar: change `ia-core-view-ui-standardization` (padronização de view/UI sobre componentes gratuitos do Vaadin)
- Documento AUP: este arquivo
- RN vinculados: RN-VIEW-001
- TC vinculados: TC-CDU085
- ADRs relacionados: ADR-008, ADR-056, ADR-057, ADR-100, ADR-101
- Referências da padronização: `docs/design-system/`, W3C Design Tokens Format Module (DTCG), WCAG 2.2, catálogo de componentes gratuitos do Vaadin

## Atores
- Usuário Final (interage com as views)
- Engenheiro de Software (implementa as melhorias visuais)
- Designer UX (valida tokens de design e specs de UI)

## Pré-condições
- Sistema ia-core em execução com módulos view instalados
- Views Vaadin existentes seguindo padrão MVVM (ADR-008)
- Tema Vaadin configurado (Lumo ou Aura)
- Change `ia-core-view-ui-standardization` aprovada e artefatos AIUP (`UC-085`, `RN-VIEW-001`, `TC-CDU085`) revisados
- Catálogo de componentes gratuitos e design spec legível por máquina definidos (ou em elaboração) em `docs/design-system/`
- Tema Lumo ativo por padrão, com MD3 opt-in (`data-md3-theme="active"`)
- Browserless Testing disponível no ambiente de testes da camada view

## Pós-condições
- Views Vaadin com identidade visual consistente e profissional
- Conformidade com WCAG 2.2 nível AA
- Tokens de design documentados em docs/design-system/
- Specs de UI criadas em docs/ui/ vinculadas aos UC correspondentes
- Componentes Vaadin customizados com CSS padrão (ADR-056)
- Mensagens de erro exibidas sem tags HTML, formatadas como texto legível
- Diálogos de erro exibem código de erro, trace-id e informações relevantes para investigação
- Diálogo de impressão exibe PDF com listagem dos dados da tela corretamente
- ViewFactory.help() nunca retorna null, evitando NullPointerException
- Tema MD3 ativável por `ia-core.view.theme=md3` (Lumo permanece padrão), com precedência MD3 → Lumo, dark mode sincronizado e carregamento idempotente de estilos
- Campos sensíveis anotados com LGPD exibidos mascarados em listagens e logs, mantendo detalhe/edição e escrita completos
- Camada semântica única `--ia-*` implementada e validada entre documentação, CSS e Java, sem duplicação de valores em código Java
- Design spec legível por máquina (tokens W3C DTCG + catálogo de componentes) validada por linter contra o CSS e o código
- Catálogo de componentes gratuitos documentado; nenhum componente Pro adicionado e cada Pro com alternativa gratuita indicada
- Componentes de view criados exclusivamente por fábricas/`Has*Creator`, sem instanciação crua em views concretas
- Variantes agnósticas de tema (Lumo/MD3), sem `LUMO_*` em classes base compartilhadas
- Nenhum estilo inline (`getStyle().set`) nas views; estilos em classes CSS de `themes/core/`
- Textos de UI das classes base internacionalizados via Translator (ADR-003)
- Propriedades lógicas no CSS e renderização verificada com `dir="rtl"`
- Hierarquia de abas limitada a 2 níveis de conteúdo, com toolbar de ações visualmente distinta
- Breakpoints canônicos (640/768/1024/1440) como fonte única e matriz de viewports (320/360/640/768/1024/1440 px + 200% zoom + RTL) validada
- Validadores de acessibilidade, i18n, responsividade e componentes executando no build/CI em severidade ERROR
- Relatório de drift entre catálogo/tokens documentados e uso real no código
- Revisão humana de acessibilidade (teclado, foco, leitor de tela) e UX registrada
- Testes da camada view executando sobre Browserless Testing (gratuito), sem TestBench obrigatório

## Fluxo principal
1. Usuário acessa uma view Vaadin do sistema
2. View é renderizada com design system consistente (cores, tipografia, espaçamento)
3. Componentes são acessíveis por teclado e screen readers (WCAG 2.2 AA)
4. Layout se adapta a diferentes tamanhos de tela (mobile-first, responsivo)
5. Mensagens de erro e validação são internacionais via Translator (ADR-003)
6. Focus indicators visíveis em todos os elementos interativos
7. Usuário conclui operação com sucesso e feedback visual claro
8. Componentes são criados por fábricas/`Has*Creator`, com variantes agnósticas do tema ativo (Lumo ou MD3)
9. Estilos vêm de classes CSS (sem inline), com propriedades lógicas corretas quando a direção é RTL
10. Abas respeitam no máximo 2 níveis de conteúdo e a toolbar de ações é visualmente distinta
11. A view é validada na matriz de viewports (320/360/640/768/1024/1440 px), com 200% de zoom e `dir="rtl"`
12. O build executa os gates de tokens, catálogo, conformidade estrutural, drift e acessibilidade
13. Revisor humano confirma acessibilidade (teclado, foco, leitor de tela) e UX das views de referência

## Fluxos alternativos
- AF-1 (View com coleções em cascata): Cada coleção é exibida em sua própria aba usando CollectionPageView (ADR-099)
- AF-2 (View com subformulários): Subformulários são exibidos como PageView embutido (ADR-101)
- AF-3 (Modo alto contraste): View se adapta automaticamente quando prefers-contrast: high está ativo
- AF-4 (Movimento reduzido): Animações e transições são desabilitadas quando prefers-reduced-motion: reduce está ativo
- AF-5 (Impressão de página): Diálogo de impressão exibe PDF com listagem dos dados da tela
- AF-6 (Tema MD3 ativo): Com `ia-core.view.theme=md3`, os tokens MD3 prevalecem e o bridge espelha `--lumo-*` a partir de `--md-sys-*`; alternar claro/escuro preserva o tema ativo e sincroniza `data-theme`/`theme`
- AF-7 (Direção RTL): Com `dir="rtl"`, o layout usa propriedades lógicas; ícones, alinhamento e espaçamento permanecem corretos no teste Browserless
- AF-8 (Viewport menor que 640px): Abas usam scroll horizontal e o aninhamento é substituído por Accordion; diálogos ocupam no máximo a largura disponível (~95vw) e o formulário usa uma coluna
- AF-9 (Consumo por agente de IA): A design spec legível por máquina (tokens DTCG + catálogo) é consumida por agentes e validada pelo linter contra o CSS e o código
- AF-10 (Componente Pro necessário): O catálogo indica a alternativa gratuita aprovada (ex.: gráfico → relatório Jasper/`ReportUtils`); nenhum componente Pro é adicionado
- AF-11 (Migração de testes): Testes TestBench são inventariados e mapeados para Browserless/Playwright antes da remoção da dependência comercial
- AF-12 (Revisão humana): Gate automatizado (axe-core) verde não dispensa a revisão manual de teclado e leitor de tela antes do encerramento

## Fluxos de exceção
- EX-1 (Token de design ausente): Componente usa fallback do tema Vaadin padrão com aviso no log
- EX-2 (Tradução ausente): Chave de tradução não encontrada exibe a chave como fallback com log de warning
- EX-3 (Erro de renderização): View exibe mensagem de erro internacionalizada e permanece em estado consistente
- EX-4 (Tags HTML em mensagem de erro): Validação exibe mensagens com tags HTML como texto cru; sistema deve remover tags e exibir texto formatado
- EX-5 (Erro genérico sem código de erro): Diálogo exibe nome da classe Java em vez de código de erro, trace-id e informações de suporte
- EX-6 (Impressão em branco): Diálogo de impressão exibe conteúdo em branco em vez do PDF com dados da tela
- EX-7 (ViewFactory.help() nulo): NullPointerException ao acessar ajuda online quando viewFactory não está injetado
- EX-8 (Token divergente entre documentação, CSS e Java): O script de tokens falha o build com a lista de divergências e a view não é liberada
- EX-9 (Componente fora do catálogo ou Pro): O validador reporta o componente e a view e falha o build
- EX-10 (Estilo inline ou propriedade física): O validador/lint reporta arquivo e linha e falha o build
- EX-11 (Terceiro nível de abas): O validador de hierarquia falha apontando o caminho das três abas
- EX-12 (Overflow em 320px ou com 200% de zoom): O teste da matriz de viewports falha com viewport, largura real e overflow identificados
- EX-13 (Falso positivo de validador): O validador é corrigido com teste de regressão; nunca é suprimido sem justificativa documentada

## Regras de negócio
- RN-VIEW-001-MelhoriasVisuais: Regras de melhorias visuais para views Vaadin

## Casos de teste
- TC-CDU085-001: Identidade Visual Consistente
- TC-CDU085-002: Acessibilidade WCAG 2.2 Nível AA
- TC-CDU085-003: Responsividade Mobile-First
- TC-CDU085-004: Internacionalização de Elementos Visuais
- TC-CDU085-005: Padronização de Componentes de View
- TC-CDU085-006: Tokens de Design
- TC-CDU085-007: Fluxo de Exceção - Tradução Ausente
- TC-CDU085-008: Fluxo de Exceção - Erro de Renderização
- TC-CDU085-009: Mensagem de erro sem tags HTML (formatação de texto)
- TC-CDU085-010: Código de erro, trace-id e informações de suporte no diálogo de erro
- TC-CDU085-011: Diálogo de impressão exibe PDF com dados da tela
- TC-CDU085-012: ViewFactory.help() não retorna null (sem NPE)
- TC-CDU085-013: Tema MD3 ativo em runtime (ativação por configuração, dark mode e idempotência)
- TC-CDU085-014: Mascaramento de dados pessoais anotados com LGPD
- TC-CDU085-015: Camada semântica única de tokens (docs ↔ CSS ↔ Java)
- TC-CDU085-016: Design spec legível por máquina e linter
- TC-CDU085-017: Catálogo de componentes gratuitos e proibição de componentes Pro
- TC-CDU085-018: Criação de componentes via fábricas
- TC-CDU085-019: Variantes agnósticas de tema (Lumo/MD3)
- TC-CDU085-020: CSS-first sem estilo inline
- TC-CDU085-021: Propriedades lógicas e renderização RTL
- TC-CDU085-022: Profundidade máxima de 2 níveis de abas e toolbar distinta
- TC-CDU085-023: Breakpoints canônicos e matriz de viewports
- TC-CDU085-024: Gate automatizado de conformidade no build
- TC-CDU085-025: Detecção de drift do design system implementado
- TC-CDU085-026: Revisão humana de acessibilidade e UX
- TC-CDU085-027: Stack de testes gratuita (Browserless Testing no lugar de TestBench)

## Nível de confiança
🟢 CONFIRMED (baseado em ADRs existentes e requisitos da change)

🟡 INFERRED para os critérios da change `ia-core-view-ui-standardization` ainda não implementados no código (ausências verificadas em 2026-12-23: tokens `--ia-*` sem CSS/Java, validadores sem uso, TestBench na stack de teste).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Aprovação | Aprovado pelo usuário em 2026-12-23 |
| Versão | 1.1 |
| Módulo | ia-core-view |
| Linked OpenSpec change | 2026-12-16-melhorias-visuais |
| Linked OpenSpec change (padronização) | ia-core-view-ui-standardization |

---
*Este documento segue o padrão AI Unified Process (AIUP).*