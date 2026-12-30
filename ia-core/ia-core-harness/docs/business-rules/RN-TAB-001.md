# RN-TAB-001

## Visão Geral
Toda `TabSheet` de conteúdo criada em formulários MUST ter um título explícito, derivado do domínio da entidade, definido por `createTabSheet(String title)`.

## Referência
- **CDU**: UC-112 (Política de Criação de Tabs em Formulários)
- **Módulo**: ia-core-view, ia-core-security-view
- **Regra**: TAB-001

## Regra

### TAB-001 - Título obrigatório de TabSheet
- **Nome**: Título obrigatório de `TabSheet`
- **Descrição**: O método `createTabSheet(String title)` deve validar que o título não é nulo, não está vazio e não contém padrões genéricos, retornando uma `IaTabSheet` com o título definido. O método `createTabSheet()` sem título permanece apenas para `TabSheet` de toolbar ou compatibilidade controlada, nunca para conteúdo de formulário.
- **Severidade**: MEDIA
- **Referência CDU**: UC-112-Politica-De-Criacao-De-Tabs

## Critérios
- `HasTabSheetCreator` expõe `default IaTabSheet createTabSheet(String title)`
- `IaTabSheet` expõe campo `title` e `getTitle()`
- `IaTabSheet` expõe construtor `IaTabSheet(TabSheetLevel level, String title)` sem quebrar os construtores existentes
- `title` nulo, vazio ou genérico lança `IllegalArgumentException`
- Formulários de conteúdo (`UserFormView`, `RoleFormView`) usam `createTabSheet(title)` com título do domínio

## Padrão de implementação
Adicionar sobrecarga aditiva em `HasTabSheetCreator` e construtor sobrecarregado em `IaTabSheet`; validar antes de delegar para `createTabSheet()`.

## Referências
- `ia-core-view/src/main/java/com/ia/core/view/properties/HasTabSheetCreator.java` L123
- `ia-core-view/src/main/java/com/ia/core/view/properties/IaTabSheet.java` L100-130
- Nível de confiança: 🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-view |
| Linked OpenSpec change | ia-core-tab-policy |
