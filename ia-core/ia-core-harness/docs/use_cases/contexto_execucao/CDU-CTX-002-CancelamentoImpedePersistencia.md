# CDU-CTX-002 - Cancelamento Impede Persistência

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-CTX-002 |
| Nome | Cancelamento Impede Persistência |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-CTX_002 |

## Descrição do Caso de Uso

Garantir que operações canceladas não sejam persistidas no banco de dados. Se o contexto foi cancelado e uma entidade já foi salva, isso é considerado uma inconsistência.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa operações que podem ser canceladas | Primário |
| ServiceExecutionContext | Contém o estado de cancelamento | Secundário |

## Pré-condições

1. O contexto de execução foi criado
2. A operação pode ser cancelada durante a execução
3. Uma entidade pode ter sido persistida antes do cancelamento

## Pós-condições

### Sucesso

- Operações canceladas não são persistidas
- Qualquer tentativa de persistir entidade cancelada é detectada e bloqueada

### Falha

- Uma entidade cancelada é persistida, causando dados inconsistentes no banco

## Fluxo Principal

**Given**: Um contexto de execução foi cancelado e uma entidade foi persistida

**When**: O sistema verifica se o contexto está cancelado e existe uma savedEntity

**Then**:
- O sistema detecta que savedEntity não é nulo mas o contexto está cancelado
- Um erro de validação é adicionado com o motivo do cancelamento
- A operação de persistência é bloqueada

## Regras de Negócio

| ID | Regra |
|----|-------|
| CTX_002 | Cancelamento Impede Persistência |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| cancelled | boolean | Indica se a operação foi cancelada |
| savedEntity | T | Entidade salva no banco |
| cancelReason | String | Motivo do cancelamento |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| validate | void validate(T object, ValidationResult result) |
| getCode | String getCode() → "CTX_002" |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-CTX_002

## Rastreabilidade

- **CDU**: CDU-CTX-002
- **RN**: RN-CTX_002
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/CancelamentoImpedePersistenciaRule.java:46`