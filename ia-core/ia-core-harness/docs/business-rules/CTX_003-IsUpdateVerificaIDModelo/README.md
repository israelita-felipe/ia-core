# RN - IsUpdate Verifica ID do Modelo

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CTX_003 |
| Nome | IsUpdate Verifica ID do Modelo |
| Código | CTX_003 |
| Severidade | ERRO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |
| Versão | 1.0.0 |
| Fonte | `IsUpdateVerificaIDModeloRule.java` |

## Descrição

Garante que o método `isUpdate()` identifique corretamente operações de atualização. Se `isUpdate()` retornar true, o model deve possuir um ID não nulo. Se retornar false, o model não deve possuir ID (ou ser nulo).

## Contexto

Esta regra valida a consistência entre a flag `isUpdate` e o estado do model no contexto de execução. É usada para detectar inconsistências entre a intenção de operação e o estado real do modelo.

## Regras de Negócio

1. **CTX_003.1**: Se `isUpdate()` retornar true, o model não pode ser nulo e deve possuir um ID não nulo.
2. **CTX_003.2**: Se `isUpdate()` retornar false e o model não for nulo, o model não deve possuir ID (warning).

## Implementação

| Campo | Valor |
|-------|-------|
| Classe | `IsUpdateVerificaIDModeloRule` |
| Pacote | `com.ia.core.service.context.rules` |
| Módulo | `ia-core-service` |
| Arquivo | `ia-core-service/src/main/java/com/ia/core/service/context/rules/IsUpdateVerificaIDModeloRule.java` |

## Casos de Teste

| ID | Descrição | Referência |
|----|-----------|------------|
| TC-CTX_003-01 | Verifica que isUpdate() identifica corretamente operações de atualização | TC-ExtracaoConceitos-Engenharia |

## Rastreabilidade

- **CDU**: CDU001-ExtracaoConceitosEngenharia
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Nível de Confiança**: 🟢 CONFIRMED (código existente)
- **Change**: adaptacao-conceitos-engenharia-harware

## Histórico de Atualizações

| Data | Versão | Descrição |
|------|--------|-----------|
| 2026-12-05 | 1.0.0 | Extraída do código existente durante a fase de extração de conhecimento |