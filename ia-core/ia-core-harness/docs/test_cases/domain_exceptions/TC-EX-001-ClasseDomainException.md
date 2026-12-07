# TC-EX-001 - Classe DomainException

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-EX-001 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-EX-001 |
| RN Referência | RN-EX_001 |
| Status | Aprovado |

## Cenário de Teste

Validar que a exceção de domínio gera código de erro automaticamente a partir do nome da classe.

## Pré-condições

1. Uma classe estende DomainException

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Criar uma subclasse de DomainException | Classe abstrata estendida |
| 2 | Instanciar a exceção com uma mensagem | Exceção criada com código de erro |
| 3 | Verificar getErrorCode() | Retorna código no formato SNAKE_CASE |
| 4 | Verificar getMessage() | Retorna a mensagem fornecida |
| 5 | Instanciar com causa | Exceção encadeada com causa original |

## Dados de Teste

| Campo | Valor |
|-------|-------|
| message | "Erro de negócio" |
| expectedErrorCode | "MINHA_EXCECAO" (derivado do nome da classe) |

## Resultado Esperado

- O código de erro é derivado automaticamente do nome da classe (CamelCase → SNAKE_CASE)
- A mensagem é armazenada corretamente
- A causa original é preservada para debugging

## Rastreabilidade

- **CDU**: CDU-EX-001
- **RN**: RN-EX_001
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/exception/DomainException.java:45`
- **Nível de confiança**: 🟢 CONFIRMED