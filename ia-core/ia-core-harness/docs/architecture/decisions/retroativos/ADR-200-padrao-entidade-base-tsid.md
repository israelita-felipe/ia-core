# ADR-200: Padrão de Entidade Base com TSID e Lock Otimista

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma abordagem padronizada para identidade de entidades e controle de concorrência no banco de dados. Todas as entidades JPA devem ter:
- Identificador único e ordenável temporalmente (TSID)
- Controle de versão para lock otimista (evitar lost updates)
- Ordem natural baseada no identificador
- Suporte a comparação e hash baseados apenas no ID

## Drivers de Decisão

- Necessidade de identificadores únicos e ordenados por tempo
- Controle de concorrência em ambientes com múltiplas transações simultâneas
- Redução de código duplicado nas classes de entidade
- Consistência na abordagem de identidade em todo o domínio

## Opções Consideradas

### Opção A: UUID gerado pelo banco de dados

**Prós:** Simples, padrão da indústria
**Contras:** Não ordenável temporalmente, não suporta ordenação natural

### Opção B: Sequência do banco de dados

**Prós:** Simples, ordenável
**Contras:** Não distribuído, dependência do banco, gaps na sequência

### Opção C: TSID (Time-Sorted Unique Identifier) com lock otimista (ESCOLHIDA)

**Prós:** Ordenável temporalmente, distribuído, suporte a múltiplos nós, controle de versão integrado
**Contras:** Requer implementação customizada, complexidade adicional

## Resultado da Decisão

Adotar TSID (Time-Sorted Unique Identifier) como identificador de entidade com lock otimista via @Version, implementado na classe abstrata `BaseEntity`.

## Consequências

### Positivas

- Identificadores ordenados temporalmente (útil para indexação e ordenação)
- Controle de concorrência otimista integrado
- Redução significativa de código duplicado
- Suporte a múltiplos nós sem colisão (via configuração de node ID)
- Comparação e hash baseados apenas no ID (identidade do domínio)

### Negativas

- Complexidade adicional na implementação do gerador TSID
- Dependência de biblioteca customizada para TSID
- Necessidade de configurar node ID em ambiente distribuído

## Confirmação de Implementação

- Classe `BaseEntity` em `ia-core-model/src/main/java/com/ia/core/model/BaseEntity.java` implementa `@MappedSuperclass`, `@SuperBuilder`, `HasVersion<Long>`, `Comparable<BaseEntity>`
- Classe `TSID` em `ia-core-model/src/main/java/com/ia/core/model/TSID.java` implementa algoritmo completo com suporte a 256/1024/4096 nós
- Anotação `@PrePersist` gera automaticamente o TSID se não fornecido
- Métodos `equals()` e `hashCode()` baseados exclusivamente no ID

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-model`)