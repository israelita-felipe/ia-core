# TC-TAB-005

## Identificador
TC-TAB-005

## Título
Agrupamento de tabs por domínio

## CDU Relacionado
UC-112 - Política de Criação de Tabs em Formulários

## RN Relacionada
RN-TAB-005 - Agrupamento por domínio de tab; RN-TAB-001; RN-TAB-002; RN-TAB-003; RN-TAB-004

## Descrição
Verificar que `@TabDomain` está disponível e que abas de um mesmo domínio são agrupadas em uma única `TabSheet` de conteúdo, sem aninhamento proibido.

## Pré-condições
- Módulos `ia-core-view` e `ia-core-security-view` compilados

## Dados de Teste
- `UserFormView`: domínio `"Usuario"` com abas de identificação, roles e privileges
- `RoleFormView`: domínio `"Role"` com abas de dados, users e privileges
- `PrivilegeFormView`: domínio sem abas de conteúdo

## Cenários de Teste

### Cenário de Sucesso - Domínio anotado em formulário
**Dado** `UserFormView` e `RoleFormView`
**Quando** as anotações `@TabDomain` de suas abas são inspecionadas
**Então** todas as abas de um formulário compartilham o mesmo valor de domínio
**E** pertencem à mesma `TabSheet` de conteúdo

### Cenário de Sucesso - Sem abas de conteúdo
**Dado** `PrivilegeFormView` e `PrivilegePageView`
**Quando** a hierarquia de componentes é verificada
**Então** nenhuma `TabSheet` de conteúdo é criada

## Validações Esperadas
- [ ] `@TabDomain` possui alvos TYPE, FIELD e METHOD e retenção RUNTIME (RN-TAB-005)
- [ ] Abas do mesmo domínio pertencem à mesma `TabSheet` (RN-TAB-005)
- [ ] Nenhuma `TabSheet` de conteúdo é aninhada além de `MAX_CONTENT_DEPTH` (RN-TAB-005)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-112** e valida **RN-TAB-005**, **RN-TAB-001**, **RN-TAB-002**, **RN-TAB-003** e **RN-TAB-004**.

## Nível de confiança
🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-view, ia-core-security-view |
| Linked OpenSpec change | ia-core-tab-policy |
