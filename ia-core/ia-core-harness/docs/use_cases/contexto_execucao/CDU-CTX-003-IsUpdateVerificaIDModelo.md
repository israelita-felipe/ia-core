# CDU-CTX-003 - IsUpdate Verifica ID do Modelo

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-CTX-003 |
| Nome | IsUpdate Verifica ID do Modelo |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-CTX_003 |

## Descrição do Caso de Uso

Garante que o método `isUpdate()` identifique corretamente operações de atualização. Se `isUpdate()` retornar true, o model deve possuir um ID não nulo. Se retornar false, o model não deve possuir ID.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa operações de atualização e inserção | Primário |
| ServiceExecutionContext | Contém o estado de isUpdate e model | Secundário |

## Pré-condições

1. O contexto de execução foi criado com um model
2. A flag isUpdate foi definida (explicitamente ou automaticamente)

## Pós-condições

### Sucesso

- A flag isUpdate está consistente com a presença de ID no model

### Falha

- Inconsistência entre isUpdate e o ID do model é detectada

## Fluxo Principal

**Given**: Um contexto com model e flag isUpdate definidos

**When**: O sistema verifica a consistência entre isUpdate e o ID do model

**Then**:
- Se isUpdate=true e model tem ID não nulo → consistente
- Se isUpdate=false e model não tem ID (ou é nulo) → consistente
- Caso contrário → erro de validação

## Regras de Negócio

| ID | Regra |
|----|-------|
| CTX_003 | IsUpdate Verifica ID do Modelo |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| isUpdate | boolean | Indica se é operação de atualização |
| model | T | Modelo da entidade |
| model.id | Long | Identificador da entidade |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| validate | void validate(T object, ValidationResult result) |
| getCode | String getCode() → "CTX_003" |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-CTX_003

## Rastreabilidade

- **CDU**: CDU-CTX-003
- **RN**: RN-CTX_003
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/IsUpdateVerificaIDModeloRule.java:46`