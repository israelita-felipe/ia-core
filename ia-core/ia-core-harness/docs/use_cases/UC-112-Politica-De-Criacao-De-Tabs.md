# UC-112 - Política de Criação de Tabs em Formulários

## Identificador
UC-112

## Título
Política de Criação de Tabs em Formulários

## Objetivo

Estabelecer uma política centralizada para criação de `TabSheet` e abas em formulários da camada View: título obrigatório derivado do domínio da entidade, rótulos semânticos e traduzidos, ícone adequado e agrupamento de abas de um mesmo domínio sob uma única `TabSheet` de conteúdo.

## Rastreabilidade
- Artefato OpenSpec: change `ia-core-tab-policy`
- RN vinculados: RN-TAB-001, RN-TAB-002, RN-TAB-003, RN-TAB-004, RN-TAB-005
- TC vinculados: TC-TAB-001, TC-TAB-002, TC-TAB-003, TC-TAB-005
- Alinhamento: requisito "Hierarquia e organização de abas" de `view-ui-standardization` e `docs/design-system/tabs.md`

## Atores
- Desenvolvedor de View (cria formulários e abas via `HasTabSheetCreator`)
- Usuário final (consome abas com título e rótulos compreensíveis)

## Pré-condições
- `HasTabSheetCreator` e `IaTabSheet` disponíveis em `ia-core-view`
- Translators de domínio disponíveis para os rótulos visíveis

## Pós-condições
- Toda `TabSheet` de conteúdo possui `title` definido via `createTabSheet(String title)`
- Todo `label` de aba passa pela validação semântica antes da criação
- Abas do mesmo `@TabDomain` ficam agrupadas na mesma `TabSheet`
- Campos de `UserFormView` e `RoleFormView` mantêm as chaves de seleção existentes quando os rótulos são válidos

## Fluxo principal
1. O formulário solicita `createTabSheet(title)` informando o título do domínio da entidade
2. O criador valida `title` (não nulo, não vazio, não genérico) e retorna `IaTabSheet` com `title`
3. O formulário cria cada aba com `createTab(...)` informando ícone, `label` traduzido e componente
4. O criador valida o `label` (não nulo/vazio, sem padrões genéricos) e normaliza trim/capitalização
5. A aba é adicionada à `TabSheet` do domínio declarado por `@TabDomain`

## Fluxos alternativos
- AF-1: `title` nulo, vazio ou genérico — lança `IllegalArgumentException`
- AF-2: `label` genérico ("Tab de ...", "Tab 1", "Aba 1", "Tab") — lança `IllegalArgumentException`
- AF-3: aba sem ícone e sem justificativa documentada — rejeitada pela revisão de conformidade
- AF-4: domínio sem abas (ex.: `PrivilegeFormView`, com campo único) — nenhuma `TabSheet` de conteúdo criada

## Fluxos de exceção
- EX-1: `@TabDomain` com valores distintos para o mesmo domínio semântico — agrupamento inconsistente detectado na revisão

## Regras de negócio
- RN-TAB-001: Toda `TabSheet` de conteúdo deve ter título definido via `createTabSheet(String title)`
- RN-TAB-002: Todo `label` de tab deve ser semântico e traduzido
- RN-TAB-003: Labels genéricos são proibidos
- RN-TAB-004: Toda tab deve ter ícone associado, salvo justificativa
- RN-TAB-005: Tabs de mesmo `@TabDomain` devem pertencer à mesma `TabSheet`

## Casos de teste
- TC-TAB-001: Título obrigatório de `TabSheet`
- TC-TAB-002: Labels semânticos e normalização
- TC-TAB-003: Rejeição de labels genéricos
- TC-TAB-005: Agrupamento por domínio

## Nível de confiança
🟡 INFERRED (política proposta a partir de `HasTabSheetCreator.java` L24-170, `IaTabSheet.java` L100-252 e `docs/design-system/tabs.md` A-10; validação ainda não implementada no código)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-view, ia-core-security-view |
| Linked OpenSpec change | ia-core-tab-policy |
