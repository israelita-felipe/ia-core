# RN: VersaoEntidadeHasVersion

## Visão Geral
Define a regra de negócio para controle de versão otimista de entidades JPA via interface `HasVersion` e anotação `@Version`, prevenindo atualizações concorrentes perdidas.

## Referência
- **CDU**: CDU-ID-001 (ClasseBaseEntity)
- **Service**: ia-core-model
- **Módulo**: ia-core-model
- **Regra**: RN-BASE-VERSION

## Regras Implementadas

### RN-BASE-VERSION - Lock otimista via @Version (HasVersion)
- **Nome**: Lock otimista via @Version (HasVersion)
- **Descrição**: Garante que todas as entidades de domínio implementem controle de versão otimista usando o padrão `HasVersion<T>` e anotação `@Version` do JPA/Hibernate.
- **Critérios**:
  - Toda entidade que estende `BaseEntity` deve possuir um campo de versão
  - O campo de versão deve ser anotado com `@Version`
  - A entidade deve implementar a interface `HasVersion<T>` (T = Long ou Integer)
  - Atualizações concorrentes que visem versões desatualizadas devem ser rejeitadas
  - O valor padrão da versão deve ser consistente entre tipos Long e Integer
- **Severidade**: ERRO
- **Referência CDU**: CDU-ID-001-ClasseBaseEntity

## Padrão de Implementação
O controle de versão é implementado na classe `BaseEntity` (ia-core-model) através da interface `HasVersion` e anotação `@Version`, com suporte a diferentes tipos de versão (Long, Integer).

## Referências
- ADR-026: Usar HasVersion para Controle de Versão de Entidades
- ADR-200: Padrão Entidade Base + TSID
- Interface: `com.ia.core.model.HasVersion<T>`
- Classe base: `com.ia.core.model.BaseEntity`
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)
