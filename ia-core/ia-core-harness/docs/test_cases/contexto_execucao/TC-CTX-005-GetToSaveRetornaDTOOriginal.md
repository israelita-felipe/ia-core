# TC-CTX-005 - GetToSave Retorna DTO Original

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-CTX-005 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-CTX-005 |
| RN Referência | RN-CTX_005 |
| Status | Aprovado |

## Cenário de Teste

Validar que o método getToSave() retorna o DTO original fornecido ao contexto.

## Pré-condições

1. Um ServiceExecutionContext foi criado com um DTO de entrada (toSave)

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Criar contexto com toSave definido | toSave não é nulo → consistente |
| 2 | Criar contexto com toSave nulo | Erro: "DTO original não foi fornecido ao contexto" |

## Dados de Teste

| Caso | toSave | Resultado Esperado |
|------|--------|-------------------|
| 1 | DTO válido | Consistente |
| 2 | null | Aviso WARNING |

## Resultado Esperado

- O DTO original está disponível via getToSave() quando fornecido
- Quando toSave é nulo, um aviso é gerado

## Rastreabilidade

- **CDU**: CDU-CTX-005
- **RN**: RN-CTX_005
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/GetToSaveRetornaDTOOriginalRule.java:47`
- **Nível de confiança**: 🟢 CONFIRMED