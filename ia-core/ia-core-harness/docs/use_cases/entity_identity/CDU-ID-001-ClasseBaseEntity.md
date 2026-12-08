# CDU-ID-001 - Classe BaseEntity

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-ID-001 |
| Nome | Classe BaseEntity |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-model |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-ID_001 |

## Descrição do Caso de Uso

Definir a classe base abstrata para todas as entidades do sistema. Fornece a estrutura comum para persistência no banco de dados, incluindo identificação única (TSID), controle de versão para lock otimista e ordenação natural.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Entidade de Domínio | Estende BaseEntity para herdar comportamento comum | Primário |
| BaseEntity | Classe base abstrata para entidades | Primário |

## Pré-condições

1. Uma entidade de domínio precisa ser criada
2. O identificador único (TSID) precisa ser gerado automaticamente

## Pós-condições

### Sucesso

- A entidade tem um ID único (TSID) gerado automaticamente
- A entidade tem controle de versão para lock otimista (@Version)
- A entidade implementa Comparable para ordenação natural

## Fluxo Principal

**Given**: Uma classe de entidade estende BaseEntity

**When**: A entidade é persistida pela primeira vez

**Then**:
- O método @PrePersist generateIdIfAbsent() é chamado
- Se o ID for nulo, um TSID é gerado automaticamente via TSID.Factory.getTsid4096()
- O método compareTo() ordena entidades pelo ID
- O método equals() compara apenas pelo ID
- O método hashCode() é baseado apenas no ID

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-ID_001 | Classe BaseEntity |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| id | Long | Identificador único da entidade (TSID) |
| version | Long | Versão para lock otimista |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| generateIdIfAbsent | void generateIdIfAbsent() (@PrePersist) |
| compareTo | int compareTo(BaseEntity o) |
| equals | boolean equals(Object obj) |
| hashCode | int hashCode() |
| getId | Long getId() |
| getVersion | Long getVersion() |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-ID_001

## Rastreabilidade

- **CDU**: CDU-ID-001
- **RN**: RN-ID_001
- **ADR**: ADR-200-padrao-entidade-base-tsid.md
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/BaseEntity.java:87`