# Especificação: Melhorias nos componentes visuais Vaadin do ia-core-view

## Requisitos Funcionais

### RF-001: Padrões de composição padronizados
Componentes reutilizáveis DEVEM seguir diretrizes claras (Composite quando encapsular API, componentes one-off em views, evitar expor APIs internas).

### RF-002: Diálogos padronizados
Dialogs DEVEM seguir padrões consistentes (header/footer/content, callbacks para ações, fechamento controlado, acessibilidade).

### RF-003: Formulários responsivos
FormView/FormLayout DEVEM ser responsivos, com binding consistente, validação e reutilização em dialogs/drawers.

### RF-004: Listas/Grid padronizadas
ListView/Grid DEVEM ter empty state, tratamento de seleção, paginação/lazy loading conforme necessidade.

### RF-005: Cards e layouts reutilizáveis
Componentes de apresentação (Card) e layouts DEVEM ser padronizados e reutilizáveis.

### RF-006: Acessibilidade
Componentes base DEVEM considerar WCAG 2.1 AA onde aplicável (foco, navegação por teclado, ARIA quando necessário).

## Requisitos Não-Funcionais
- Compatibilidade com Vaadin 25
- Manter compatibilidade com arquitetura MVVM existente
- Baixo acoplamento, alta coesão
- Baseado em evidências (documentação Vaadin, melhores práticas)

## Descobertas da análise

### Estado atual
- **PageView**: Orquestra toolbar, filtros, ListView, editor. PageLayout extraído mas integração parcial.
- **FormView**: Estende CustomField<T> com FormLayout responsivo e Binder. Bom padrão.
- **ListView**: Estende Grid<T> com configuração padrão. Simples.
- **Dialogs**: DialogHeaderBar customizado + factories padronizadas. ExceptionDialogViewFactory já propaga correlation-id.
- **Cards**: Não existem no ia-core-view base; implementações no Biblia usam FormLayout com estilos inline.

### Melhorias propostas (incrementais)

#### RF-007: Padrão de Card reutilizável (opcional)
DEVE ser possível criar cards padronizados com header/body/footer sem duplicar estilos inline. Implementação opcional, sem forçar migração.

#### RF-008: Hooks para estado vazio em ListView
ListView DEVE permitir customização de empty state (texto/ícone/componente) via hooks protegidos.

#### RF-009: Diretrizes de composição documentadas
DEVE existir documentação clara sobre quando usar Composite vs herança vs CustomField, com exemplos práticos.

#### RF-010: Checklist de acessibilidade
Componentes base DEVEM seguir checklist de acessibilidade (foco, teclado, rótulos, ARIA).

#### RF-011: Redução de estilos inline
Recomenda-se migrar estilos inline para classes CSS com variáveis Lumo quando possível, mantendo compatibilidade.

### RF-012: Aplicação de padrões e Clean Code
Refatorações DEVEM seguir princípios SOLID, favorecer composição sobre herança quando adequado e manter APIs públicas compatíveis.

#### Cenário: Refatoração incremental
- **QUANDO** extrair responsabilidades de PageView
- **ENTÃO** deve manter compatibilidade com subclasses existentes

### RF-013: Card base reutilizável
DEVE existir componente Card base (Composite) no ia-core-view com header/body/footer/actions para padronizar uso (reduz duplicação com implementações do Biblia).

#### Cenário: Uso de Card padronizado
- **QUANDO** criar card de apresentação
- **ENTÃO** usar Card base com API consistente e estilos centralizados

### RF-014: Migração gradual de estilos inline
Estilos inline DEVEM ser migrados para classes CSS com variáveis Lumo de forma incremental, sem quebrar aparência.

#### Cenário: Novo componente
- **QUANDO** adicionar estilos
- **ENTÃO** preferir addClassName() + CSS ao invés de getStyle().set()
