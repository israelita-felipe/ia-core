# TC-TAB-002

## Identificador
TC-TAB-002

## Título
Labels semânticos e normalização

## CDU Relacionado
UC-112 - Política de Criação de Tabs em Formulários

## RN Relacionada
RN-TAB-002 - Label semântico de tab; RN-TAB-001; RN-TAB-003; RN-TAB-004; RN-TAB-005

## Descrição
Verificar que todos os métodos `createTab(...)` que recebem `String label` aceitam apenas labels semânticos e aplicam normalização de trim/capitalização sem alterar chaves derivadas existentes.

## Pré-condições
- Módulo `ia-core-view` compilado
- `UserFormView` e `RoleFormView` disponíveis para verificação de regressão

## Dados de Teste
- `label = "  dados pessoais  "` (válido após normalização)
- `label = null`, `label = ""`, `label = "ab"` (inválidos)

## Cenários de Teste

### Cenário de Sucesso - Label semântico normalizado
**Dado** uma `IaTabSheet` criada com título válido
**Quando** `createTab(tabSheet, VaadinIcon.USER.create(), "  dados pessoais  ", component)` é invocado
**Então** a aba é criada com o rótulo normalizado
**E** a chave derivada da aba permanece estável

### Cenário de Exceção - Label nulo ou curto
**Dado** uma `IaTabSheet` válida
**Quando** `createTab` é invocado com `label` nulo, vazio ou de 2 caracteres
**Então** `IllegalArgumentException` é lançada

### Cenário de Regressão - Formulários de segurança
**Dado** `UserFormView` e `RoleFormView` com rótulos do Translator
**Quando** as views são inicializadas
**Então** `getSelectedKey()` mantém `"user"`, `"roles"` e `"privileges"`

## Validações Esperadas
- [ ] Rótulos válidos são normalizados com trim e capitalização (RN-TAB-002)
- [ ] Rótulos nulos, vazios ou com menos de 3 caracteres são rejeitados (RN-TAB-002)
- [ ] Chaves de seleção de `UserPageViewTest` e `RolePageViewTest` não regressam (RN-TAB-002)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-112** e valida **RN-TAB-002**, **RN-TAB-001**, **RN-TAB-003**, **RN-TAB-004** e **RN-TAB-005**.

## Nível de confiança
🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-view, ia-core-security-view |
| Linked OpenSpec change | ia-core-tab-policy |
