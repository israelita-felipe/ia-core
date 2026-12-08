# CDU-ID-002 - Classe TSID

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-ID-002 |
| Nome | Classe TSID |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-model |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-ID_002 |

## Descrição do Caso de Uso

Definir uma classe que representa um Time-Sorted Unique Identifier (TSID). Um TSID é um valor de 64 bits com 2 componentes: componente de tempo (42 bits) e componente aleatório (22 bits). Instâncias são imutáveis.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| BaseEntity | Usa TSID como identificador de entidade | Primário |
| TSID.Factory | Gera TSIDs com diferentes configurações de nó | Primário |

## Pré-condições

1. Um número longo ou array de bytes está disponível
2. Opcionalmente, um nó e configurações de bits estão disponíveis

## Pós-condições

### Sucesso

- Um TSID é criado com valor único e ordenável temporalmente
- O TSID pode ser convertido para string, array de bytes, número longo

## Fluxo Principal

**Given**: Um número longo representando um TSID

**When**: Uma instância TSID é criada

**Then**:
- O valor é armazenado como número longo
- O TSID pode ser convertido para string (base 32 de Crockford)
- O TSID pode ser convertido para array de bytes (8 bytes)
- O instant de criação pode ser extraído do componente de tempo

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-ID_002 | Classe TSID |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| number | long | Número do TSID (64 bits) |
| TSID_EPOCH | long | Época do TSID (2020-01-01T00:00:00.000Z) |
| RANDOM_BITS | int | Número de bits aleatórios (22) |
| TSID_BYTES | int | Número de bytes (8) |
| TSID_CHARS | int | Número de caracteres (13) |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| TSID | TSID(long number) |
| from | static TSID from(long number) |
| from | static TSID from(byte[] bytes) |
| from | static TSID from(String string) |
| toLong | long toLong() |
| toBytes | byte[] toBytes() |
| toString | String toString() |
| getInstant | Instant getInstant() |
| getUnixMilliseconds | long getUnixMilliseconds() |
| compareTo | int compareTo(TSID that) |
| equals | boolean equals(Object other) |
| hashCode | int hashCode() |
| getTsid | static TSID getTsid() (via Factory) |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-ID_002

## Rastreabilidade

- **CDU**: CDU-ID-002
- **RN**: RN-ID_002
- **ADR**: ADR-200-padrao-entidade-base-tsid.md
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/TSID.java:993`