# RN: IdentidadeEntidadeTSID

## Visão Geral
Define a regra de negócio para geração de identidade de entidades via TSID (Time-Sorted Unique Identifier) no método `PrePersist`, garantindo unicidade em ambiente distribuído e ordenação temporal.

## Referência
- **CDU**: UC-ID-002 (ClasseTSID) / UC-053 (Infraestrutura de Testes)
- **Service**: ia-core-model
- **Módulo**: ia-core-model
- **Regra**: RN-BASE-TSID

## Regras Implementadas

### RN-BASE-TSID - Identidade por TSID gerada no PrePersist
- **Nome**: Identidade por TSID gerada no PrePersist
- **Descrição**: Garante que todas as entidades JPA tenham um ID gerado via TSID no ciclo de vida PrePersist, em vez de IDs sequenciais ou UUIDs aleatórios.
- **Critérios**:
  - O ID da entidade deve ser gerado automaticamente no método `@PrePersist` (`generateIdIfAbsent`)
  - O identificador deve ser do tipo TSID (ordenado temporalmente)
  - IDs sequenciais não são permitidos para entidades de domínio
  - A geração deve ser determinística e única em ambiente distribuído
- **Severidade**: ERRO
- **Referência CDU**: CDU-ID-002-ClasseTSID

## Padrão de Implementação
A geração de ID é implementada na classe `BaseEntity` (ia-core-model) através do método `generateIdIfAbsent` anotado com `@PrePersist`, utilizando a biblioteca de TSID do ia-core.

## Referências
- ADR-200: Padrão Entidade Base + TSID
- ADR-015: Usar TSID para Identidade de Entidades
- Classe base: `com.ia.core.model.BaseEntity#generateIdIfAbsent`
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)
