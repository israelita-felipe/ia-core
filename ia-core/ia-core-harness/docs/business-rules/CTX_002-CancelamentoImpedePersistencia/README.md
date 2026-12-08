# RN - Cancelamento Impede Persistência

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CTX_002 |
| Nome | Cancelamento Impede Persistência |
| Código | CTX_002 |
| Severidade | ERRO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |
| Versão | 1.0.0 |
| Fonte | `CancelamentoImpedePersistenciaRule.java` |

## Descrição

Garante que operações canceladas não sejam persistidas no banco de dados. Se o contexto foi cancelado e uma entidade já foi salva, isso é considerado uma inconsistência.

## Contexto

Esta regra se aplica a operações de serviço que podem ser canceladas durante a execução. Se uma operação foi cancelada (campo `cancelled` = true), nenhuma entidade deve ter sido persistida.

## Regras de Negócio

1. **CTX_002.1**: Se o contexto está cancelado e `savedEntity` não é nulo, deve ser reportado como erro.
2. **CTX_002.2**: O motivo do cancelamento deve estar disponível para debugging.

## Implementação

| Campo | Valor |
|-------|-------|
| Classe | `CancelamentoImpedePersistenciaRule` |
| Pacote | `com.ia.core.service.context.rules` |
| Módulo | `ia-core-service` |
| Arquivo | `ia-core-service/src/main/java/com/ia/core/service/context/rules/CancelamentoImpedePersistenciaRule.java` |

## Casos de Teste

| ID | Descrição | Referência |
|----|-----------|------------|
| TC-CTX_002-01 | Verifica que operação cancelada não pode ter entidade persistida | TC-ExtracaoConceitos-Engenharia |

## Rastreabilidade

- **CDU**: CDU001-ExtracaoConceitosEngenharia
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Nível de Confiança**: 🟢 CONFIRMED (código existente)
- **Change**: adaptacao-conceitos-engenharia-harware

## Histórico de Atualizações

| Data | Versão | Descrição |
|------|--------|-----------|
| 2026-12-05 | 1.0.0 | Extraída do código existente durante a fase de extração de conhecimento |