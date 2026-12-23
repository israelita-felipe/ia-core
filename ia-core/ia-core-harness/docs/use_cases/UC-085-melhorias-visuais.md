# UC-085 - Melhorias Visuais

## Identificador
UC-085

## Título
Melhorias Visuais

## Objetivo
Aprimorar a aparência, usabilidade e acessibilidade das views Vaadin no ecossistema ia-core, aplicando o design system padrão (ADR-056), conformidade com WCAG 2.2 (ADR-057), e padronização de componentes de view (ADR-100, ADR-101).

## Rastreabilidade
- Fonte: Requisição de melhorias visuais na camada Vaadin view
- Artefato OpenSpec: change `2026-12-16-melhorias-visuais`
- Documento AUP: este arquivo
- RN vinculados: RN-VIEW-001
- TC vinculados: TC-CDU085
- ADRs relacionados: ADR-008, ADR-056, ADR-057, ADR-100, ADR-101

## Atores
- Usuário Final (interage com as views)
- Engenheiro de Software (implementa as melhorias visuais)
- Designer UX (valida tokens de design e specs de UI)

## Pré-condições
- Sistema ia-core em execução com módulos view instalados
- Views Vaadin existentes seguindo padrão MVVM (ADR-008)
- Tema Vaadin configurado (Lumo ou Aura)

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

## Fluxo principal
1. Usuário acessa uma view Vaadin do sistema
2. View é renderizada com design system consistente (cores, tipografia, espaçamento)
3. Componentes são acessíveis por teclado e screen readers (WCAG 2.2 AA)
4. Layout se adapta a diferentes tamanhos de tela (mobile-first, responsivo)
5. Mensagens de erro e validação são internacionais via Translator (ADR-003)
6. Focus indicators visíveis em todos os elementos interativos
7. Usuário conclui operação com sucesso e feedback visual claro

## Fluxos alternativos
- AF-1 (View com coleções em cascata): Cada coleção é exibida em sua própria aba usando CollectionPageView (ADR-099)
- AF-2 (View com subformulários): Subformulários são exibidos como PageView embutido (ADR-101)
- AF-3 (Modo alto contraste): View se adapta automaticamente quando prefers-contrast: high está ativo
- AF-4 (Movimento reduzido): Animações e transições são desabilitadas quando prefers-reduced-motion: reduce está ativo
- AF-5 (Impressão de página): Diálogo de impressão exibe PDF com listagem dos dados da tela
- AF-6 (Tema MD3 ativo): Com `ia-core.view.theme=md3`, os tokens MD3 prevalecem e o bridge espelha `--lumo-*` a partir de `--md-sys-*`; alternar claro/escuro preserva o tema ativo e sincroniza `data-theme`/`theme`

## Fluxos de exceção
- EX-1 (Token de design ausente): Componente usa fallback do tema Vaadin padrão com aviso no log
- EX-2 (Tradução ausente): Chave de tradução não encontrada exibe a chave como fallback com log de warning
- EX-3 (Erro de renderização): View exibe mensagem de erro internacionalizada e permanece em estado consistente
- EX-4 (Tags HTML em mensagem de erro): Validação exibe mensagens com tags HTML como texto cru; sistema deve remover tags e exibir texto formatado
- EX-5 (Erro genérico sem código de erro): Diálogo exibe nome da classe Java em vez de código de erro, trace-id e informações de suporte
- EX-6 (Impressão em branco): Diálogo de impressão exibe conteúdo em branco em vez do PDF com dados da tela
- EX-7 (ViewFactory.help() nulo): NullPointerException ao acessar ajuda online quando viewFactory não está injetado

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

## Nível de confiança
🟢 CONFIRMED (baseado em ADRs existentes e requisitos da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-view |
| Linked OpenSpec change | 2026-12-16-melhorias-visuais |

---
*Este documento segue o padrão AI Unified Process (AIUP).*