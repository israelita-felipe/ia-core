# RN - Dados do Contexto Consistentes

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CTX_004 |
| Nome | Dados do Contexto Consistentes |
| Código | CTX_004 |
| Severidade | ERRO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |
| Versão | 1.0.0 |
| Fonte | `DadosContextoConsistentesRule.java` |

## Descrição

Garante que todos os dados do contexto de execução sejam consistentes entre si. Se existe uma `savedEntity`, deve existir um `model`. Se existe um `result`, deve existir um `toSave`.

## Contexto

Esta regra valida a consistência interna do `ServiceExecutionContext`, garantindo que não haja estados órfãos (entidade salva sem modelo, resultado sem DTO original).

## Regras de Negócio

1. **CTX_004.1**: Se `savedEntity` não é nulo, `model` também não deve ser nulo.
2. **CTX_004.2**: Se `result` não é nulo, `toSave` também não deve ser nulo.

## Implementação

| Campo | Valor |
|-------|-------|
| Classe | `DadosContextoConsistentesRule` |
| Pacote | `com.ia.core.service.context.rules` |
| Módulo | `ia-core-service` |
| Arquivo | `ia-core-service/src/main/java/com/ia/core/service/context/rules/DadosContextoConsistentesRule.java` |

## Casos de Teste

| ID | Descrição | Referência |
|----|-----------|------------|
| TC-CTX_004-01 | Verifica que dados do contexto são consistentes | TC-ExtracaoConceitos-Engenharia |

## Rastreabilidade

- **CDU**: CDU001-ExtracaoConceitosEngenharia
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Nível de Confiança**: 🟢 CONFIRMED (código existente)
- **Change**: adaptacao-conceitos-engenharia-harware

## Histórico de Atualizações

| Data | Versão | Descrição |
|------|--------|-----------|
| 2026-12-05 | 1.0.0 | Extraída do código existente durante a fase de extração de conhecimento |