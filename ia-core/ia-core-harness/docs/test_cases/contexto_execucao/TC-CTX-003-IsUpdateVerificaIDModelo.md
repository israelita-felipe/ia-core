# TC-CTX-003 - IsUpdate Verifica ID do Modelo

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-CTX-003 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-CTX-003 |
| RN Referência | RN-CTX_003 |
| Status | Aprovado |

## Cenário de Teste

Validar que isUpdate() identifica corretamente operações de atualização.

## Pré-condições

1. Um ServiceExecutionContext foi criado com um model
2. A flag isUpdate foi definida

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Criar contexto com isUpdate=true e model com ID | isUpdate=true, model.id não nulo → consistente |
| 2 | Criar contexto com isUpdate=false e model sem ID | isUpdate=false, model.id nulo → consistente |
| 3 | Criar contexto com isUpdate=true e model sem ID | Erro: "isUpdate() retornou true mas model não possui ID" |
| 4 | Criar contexto com isUpdate=false e model com ID | Aviso: "isUpdate() retornou false mas model possui ID" |

## Dados de Teste

| Caso | isUpdate | model.id | Resultado Esperado |
|------|----------|----------|-------------------|
| 1 | true | 12345 | Consistente |
| 2 | false | null | Consistente |
| 3 | true | null | Erro ERROR |
| 4 | false | 12345 | Aviso WARNING |

## Resultado Esperado

- A consistência entre isUpdate e o ID do model é verificada corretamente
- Inconsistências são detectadas e reportadas como erro ou aviso

## Rastreabilidade

- **CDU**: CDU-CTX-003
- **RN**: RN-CTX_003
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/IsUpdateVerificaIDModeloRule.java:46`
- **Nível de confiança**: 🟢 CONFIRMED