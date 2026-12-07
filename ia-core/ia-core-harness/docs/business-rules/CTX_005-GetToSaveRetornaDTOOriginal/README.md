# RN - GetToSave Retorna DTO Original

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CTX_005 |
| Nome | GetToSave Retorna DTO Original |
| Código | CTX_005 |
| Severidade | AVISO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |
| Versão | 1.0.0 |
| Fonte | `GetToSaveRetornaDTOOriginalRule.java` |

## Descrição

Garante que o método `getToSave()` retorne o DTO original fornecido ao contexto. Esta regra é informativa e verifica se o DTO original foi fornecido ao contexto de execução.

## Contexto

Esta regra é usada para garantir que o DTO original esteja disponível no contexto para operações que precisam acessar os dados originais de entrada.

## Regras de Negócio

1. **CTX_005.1**: O `toSave` (DTO original) não deve ser nulo no contexto de execução.

## Implementação

| Campo | Valor |
|-------|-------|
| Classe | `GetToSaveRetornaDTOOriginalRule` |
| Pacote | `com.ia.core.service.context.rules` |
| Módulo | `ia-core-service` |
| Arquivo | `ia-core-service/src/main/java/com/ia/core/service/context/rules/GetToSaveRetornaDTOOriginalRule.java` |

## Casos de Teste

| ID | Descrição | Referência |
|----|-----------|------------|
| TC-CTX_005-01 | Verifica que getToSave retorna o DTO original | TC-ExtracaoConceitos-Engenharia |

## Rastreabilidade

- **CDU**: CDU001-ExtracaoConceitosEngenharia
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Nível de Confiança**: 🟢 CONFIRMED (código existente)
- **Change**: adaptacao-conceitos-engenharia-harware

## Histórico de Atualizações

| Data | Versão | Descrição |
|------|--------|-----------|
| 2026-12-05 | 1.0.0 | Extraída do código existente durante a fase de extração de conhecimento |