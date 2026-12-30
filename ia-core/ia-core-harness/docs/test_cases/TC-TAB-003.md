# TC-TAB-003

## Identificador
TC-TAB-003

## Título
Rejeição de labels genéricos

## CDU Relacionado
UC-112 - Política de Criação de Tabs em Formulários

## RN Relacionada
RN-TAB-003 - Proibição de labels genéricos; RN-TAB-001; RN-TAB-002; RN-TAB-004; RN-TAB-005

## Descrição
Verificar que padrões genéricos são rejeitados de forma case-insensitive em `title` e `label`, enquanto rótulos semânticos do domínio são aceitos.

## Pré-condições
- Módulo `ia-core-view` compilado

## Dados de Teste
- Rejeitados: `"Tab de Usuario"`, `"Tab 1"`, `"Aba de Role"`, `"Aba 2"`, `"Tab"`, `"Aba"`
- Aceitos: `"Dados Pessoais"`, `"Enderecos"`, `"Contas Bancarias"`, `"Cadastro de Usuario"`

## Cenários de Teste

### Cenário de Exceção - Padrões genéricos
**Dado** uma `IaTabSheet` válida
**Quando** `createTab` é invocado com cada um dos labels genéricos da lista de dados de teste
**Então** `IllegalArgumentException` é lançada para cada caso

### Cenário de Sucesso - Rótulos semânticos
**Dado** uma `IaTabSheet` válida
**Quando** `createTab` é invocado com `"Dados Pessoais"` ou `"Enderecos"`
**Então** a aba é criada sem exceção

## Validações Esperadas
- [ ] "Tab de", "Aba de", "Tab N", "Aba N" e termos isolados são rejeitados (RN-TAB-003)
- [ ] Comparação ignora caixa e aplica trim (RN-TAB-003)
- [ ] Rótulos semânticos são aceitos (RN-TAB-002)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-112** e valida **RN-TAB-003**, **RN-TAB-001**, **RN-TAB-002**, **RN-TAB-004** e **RN-TAB-005**.

## Nível de confiança
🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-view |
| Linked OpenSpec change | ia-core-tab-policy |
