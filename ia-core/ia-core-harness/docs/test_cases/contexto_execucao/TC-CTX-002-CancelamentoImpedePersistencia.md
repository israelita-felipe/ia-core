# TC-CTX-002 - Cancelamento Impede Persistência

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-CTX-002 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-CTX-002 |
| RN Referência | RN-CTX_002 |
| Status | Aprovado |

## Cenário de Teste

Validar que operações canceladas não são persistidas no banco de dados.

## Pré-condições

1. Um ServiceExecutionContext foi criado
2. A operação foi cancelada (cancelled = true)
3. Uma entidade foi persistida (savedEntity não é nulo)

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Criar um contexto com cancelled = true | Contexto cancelado |
| 2 | Definir savedEntity com uma entidade | Entidade persistida no contexto |
| 3 | Executar a validação da regra CTX_002 | Erro de validação adicionado |
| 4 | Verificar se o erro menciona "Operação cancelada não deve ser persistida" | Mensagem de erro correta |
| 5 | Verificar se o cancelReason está incluído na mensagem | Motivo do cancelamento incluído |

## Dados de Teste

| Campo | Valor |
|-------|-------|
| cancelled | true |
| savedEntity | Entidade persistida (não nulo) |
| cancelReason | "Usuário solicitou cancelamento" |
| expectedError | "Operação cancelada não deve ser persistida. Motivo: Usuário solicitou cancelamento" |
| expectedSeverity | ERROR |

## Resultado Esperado

- O sistema detecta que uma entidade foi persistida apesar do cancelamento
- Um erro de validação é adicionado com o motivo do cancelamento
- A operação de persistência é bloqueada

## Rastreabilidade

- **CDU**: CDU-CTX-002
- **RN**: RN-CTX_002
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/CancelamentoImpedePersistenciaRule.java:46`
- **Nível de confiança**: 🟢 CONFIRMED