# RN - Contexto Imutável Após Persistência

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CTX_001 |
| Nome | Contexto Imutável Após Persistência |
| Código | CTX_001 |
| Severidade | ERRO |
| Referência CDU | CDU001-ExtracaoConceitosEngenharia |
| Versão | 1.0.0 |
| Fonte | `ContextoImutavelAposPersistenciaRule.java` |

## Descrição

Garante que o contexto de execução não possa ser modificado após a persistência da entidade. Após o salvamento, o modelo e a entidade salva devem manter os mesmos identificador e versão.

## Contexto

Esta regra se aplica a todas as operações de serviço que utilizam `ServiceExecutionContext`. Após uma operação de persistência (save ou update), o contexto deve imutabilizar seus dados principais para evitar inconsistências.

## Regras de Negócio

1. **CTX_001.1**: Se `savedEntity` e `model` estão ambos presentes, o ID do model deve ser igual ao ID da savedEntity.
2. **CTX_001.2**: Se `savedEntity` e `model` estão ambos presentes, a versão do model deve ser igual à versão da savedEntity.
3. **CTX_001.3**: Qualquer modificação no model após a persistência deve ser detectada e reportada como erro.

## Implementação

| Campo | Valor |
|-------|-------|
| Classe | `ContextoImutavelAposPersistenciaRule` |
| Pacote | `com.ia.core.service.context.rules` |
| Módulo | `ia-core-service` |
| Arquivo | `ia-core-service/src/main/java/com/ia/core/service/context/rules/ContextoImutavelAposPersistenciaRule.java` |

## Casos de Teste

| ID | Descrição | Referência |
|----|-----------|------------|
| TC-CTX_001-01 | Verifica que modelo não pode ser modificado após persistência | TC-ExtracaoConceitos-Engenharia |

## Rastreabilidade

- **CDU**: CDU001-ExtracaoConceitosEngenharia
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Nível de Confiança**: 🟢 CONFIRMED (código existente)
- **Change**: adaptacao-conceitos-engenharia-harware

## Histórico de Atualizações

| Data | Versão | Descrição |
|------|--------|-----------|
| 2026-12-05 | 1.0.0 | Extraída do código existente durante a fase de extração de conhecimento |