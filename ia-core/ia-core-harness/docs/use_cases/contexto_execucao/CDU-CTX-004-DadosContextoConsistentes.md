# CDU-CTX-004 - Dados do Contexto Consistentes

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-CTX-004 |
| Nome | Dados do Contexto Consistentes |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-CTX_004 |

## Descrição do Caso de Uso

Garante que todos os dados do contexto de execução sejam consistentes entre si. Se existe uma savedEntity, deve existir um model. Se existe um result, deve existir um toSave.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Executa operações que geram contexto | Primário |
| ServiceExecutionContext | Contém os dados do contexto | Secundário |

## Pré-condições

1. O contexto de execução foi criado com dados parciais ou completos

## Pós-condições

### Sucesso

- Todos os dados do contexto são consistentes
- Não há estados órfãos (entidade salva sem modelo, resultado sem DTO original)

### Falha

- Dados inconsistentes são detectados e reportados como erro

## Fluxo Principal

**Given**: Um contexto de execução com dados parciais

**When**: O sistema verifica a consistência entre savedEntity/model e result/toSave

**Then**:
- Se savedEntity não é nulo, model também não deve ser nulo
- Se result não é nulo, toSave também não deve ser nulo
- Caso contrário → erro de validação

## Regras de Negócio

| ID | Regra |
|----|-------|
| CTX_004 | Dados do Contexto Consistentes |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| savedEntity | T | Entidade salva no banco |
| model | T | Modelo da entidade |
| result | D | DTO resultado |
| toSave | D | DTO original de entrada |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| validate | void validate(T object, ValidationResult result) |
| getCode | String getCode() → "CTX_004" |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-CTX_004

## Rastreabilidade

- **CDU**: CDU-CTX-004
- **RN**: RN-CTX_004
- **ADR**: ADR-205-padrao-contexto-execucao.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/context/rules/DadosContextoConsistentesRule.java:46`