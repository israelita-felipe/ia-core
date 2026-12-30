# TC-TAB-001

## Identificador
TC-TAB-001

## Título
Título obrigatório de TabSheet de conteúdo

## CDU Relacionado
UC-112 - Política de Criação de Tabs em Formulários

## RN Relacionada
RN-TAB-001 - Título obrigatório de TabSheet; RN-TAB-002; RN-TAB-003; RN-TAB-004; RN-TAB-005

## Descrição
Verificar que `HasTabSheetCreator.createTabSheet(String title)` exige título válido e que `IaTabSheet` expõe `title` e construtor com `TabSheetLevel`.

## Pré-condições
- Módulo `ia-core-view` compilado
- `IaTabSheet` e `TabSheetLevel` disponíveis

## Dados de Teste
- `title = "Cadastro de Usuario"`
- `title = null`, `title = ""`, `title = "Tab 1"`

## Cenários de Teste

### Cenário de Sucesso - Criação com título do domínio
**Dado** uma implementação de `HasTabSheetCreator`
**Quando** `createTabSheet("Cadastro de Usuario")` é invocado
**Então** uma `IaTabSheet` é retornada
**E** `getTitle()` retorna `"Cadastro de Usuario"`

### Cenário de Exceção - Título nulo ou vazio
**Dado** uma implementação de `HasTabSheetCreator`
**Quando** `createTabSheet(null)` ou `createTabSheet("")` é invocado
**Então** `IllegalArgumentException` é lançada

### Cenário de Exceção - Título genérico
**Dado** uma implementação de `HasTabSheetCreator`
**Quando** `createTabSheet("Tab 1")` é invocado
**Então** `IllegalArgumentException` é lançada

## Validações Esperadas
- [ ] `createTabSheet(String)` existe e retorna `IaTabSheet` com `title` (RN-TAB-001)
- [ ] `IaTabSheet(TabSheetLevel, String)` preserva construtores existentes (RN-TAB-001)
- [ ] Títulos nulos, vazios ou genéricos são rejeitados (RN-TAB-003)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-112** e valida **RN-TAB-001**, **RN-TAB-002**, **RN-TAB-003**, **RN-TAB-004** e **RN-TAB-005**.

## Nível de confiança
🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-view |
| Linked OpenSpec change | ia-core-tab-policy |
