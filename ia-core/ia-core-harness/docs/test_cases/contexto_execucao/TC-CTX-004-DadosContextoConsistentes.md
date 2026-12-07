# TC-CTX-004 - Dados do Contexto Consistentes

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-CTX-004 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-CTX-004 |
| RN Referência | RN-CTX_004 |
| Status | Aprovado |

## Cenário de Teste

Validar que todos os dados do contexto de execução sejam consistentes entre si.

## Pré-condições

1. Um ServiceExecutionContext foi criado com dados parciais ou completos

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Criar contexto com savedEntity e model não nulos | Consistente |
| 2 | Criar contexto com savedEntity não nulo e model nulo | Erro: "savedEntity presente mas model ausente" |
| 3 | Criar contexto com result e toSave não nulos | Consistente |
| 4 | Criar contexto com result não nulo e toSave nulo | Erro: "result presente mas toSave ausente" |

## Dados de Teste

| Caso | savedEntity | model | result | toSave | Resultado Esperado |
|------|-------------|-------|--------|--------|-------------------|
| 1 | Entidade | Modelo | DTO | DTO | Consistente |
| 2 | Entidade | null | null | null | Erro ERROR |
| 3 | null | null | DTO | DTO | Consistente |
| 4 | null | null | DTO | null | Erro ERROR |

## Resultado Esperado

- A consistência entre savedEntity/model e result/toSave é verificada
- Estados órfãos são detectados e reportados como erro

## Rastreabilidade

- **CDU**: CDU-CTX-004
- **RN**: RN-CTX_004
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/DadosContextoConsistentesRule.java:46`
- **Nível de confiança**: 🟢 CONFIRMED