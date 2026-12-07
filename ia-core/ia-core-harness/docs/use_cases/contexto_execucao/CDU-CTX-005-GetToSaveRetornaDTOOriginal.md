# CDU-CTX-005 - GetToSave Retorna DTO Original

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-CTX-005 |
| Nome | GetToSave Retorna DTO Original |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-CTX_005 |

## Descrição do Caso de Uso

Garante que o método `getToSave()` retorne o DTO original fornecido ao contexto. É uma regra informativa que verifica se o DTO original de entrada está disponível no contexto.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa operações que precisam do DTO original | Primário |
| ServiceExecutionContext | Contém o DTO original (toSave) | Secundário |

## Pré-condições

1. O contexto de execução foi criado com um DTO de entrada (toSave)

## Pós-condições

### Sucesso

- O DTO original está disponível via getToSave()

### Falha

- O DTO original não foi fornecido (toSave é nulo)

## Fluxo Principal

**Given**: Um contexto de execução com toSave definido

**When**: O sistema verifica se toSave não é nulo

**Then**:
- Se toSave não é nulo → consistente
- Se toSave é nulo → aviso de validação

## Regras de Negócio

| ID | Regra |
|----|-------|
| CTX_005 | GetToSave Retorna DTO Original |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| toSave | D | DTO original de entrada |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| validate | void validate(T object, ValidationResult result) |
| getCode | String getCode() → "CTX_005" |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Severidade**: AVISO (não bloqueante)
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-CTX_005

## Rastreabilidade

- **CDU**: CDU-CTX-005
- **RN**: RN-CTX_005
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/GetToSaveRetornaDTOOriginalRule.java:47`