# ADR-210: Padrão de DTO e Mapper (BaseDTO/Mapper)

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma abordagem padronizada para transferência de dados entre camadas (DTO) e conversão entre entidades e DTOs (Mapper), evitando expor entidades JPA diretamente nas camadas REST e service.

## Drivers de Decisão

- Não expor entidades JPA diretamente em endpoints REST
- Separação entre camada de domínio e camada de apresentação
- Conversão padronizada entre entidades e DTOs
- Suporte a diferentes tipos de DTO (entrada, saída, resposta)

## Opções Consideradas

### Opção A: Expor entidades JPA diretamente

**Prós:** Simples, menos código
**Contras:** Acoplamento entre camadas, exposição de dados internos, dificuldade de versionamento

### Opção B: DTO e Mapper padronizados (ESCOLHIDA)

**Prós:** Separação de camadas, controle de dados expostos, suporte a versionamento, reutilização
**Contras:** Código adicional para DTOs e mappers

## Resultado da Decisão

Adotar padrão de DTO e Mapper com interfaces `DTO`, `Mapper`, `HasMapper`, `HasSearchRequestMapper` para conversão padronizada entre entidades e DTOs.

## Consequências

### Positivas

- Separação clara entre camada de domínio e apresentação
- Controle de dados expostos nas APIs
- Suporte a versionamento de APIs independente do modelo de domínio
- Reutilização de mappers entre diferentes serviços
- Não expor entidades JPA diretamente em endpoints REST

### Negativas

- Código adicional para DTOs e mappers
- Necessidade de manter sincronia entre entidades e DTOs

## Confirmação de Implementação

- Interface `DTO` em `ia-core-service/src/main/java/com/ia/core/service/dto/DTO.java`
- Interface `Mapper` em `ia-core-service/src/main/java/com/ia/core/service/mapper/Mapper.java`
- Interface `HasMapper` em `ia-core-service/src/main/java/com/ia/core/service/contract/HasMapper.java`
- Interface `HasSearchRequestMapper` em `ia-core-service/src/main/java/com/ia/core/service/contract/HasSearchRequestMapper.java`
- Classe `BaseEntityMapper` em `ia-core-service/src/main/java/com/ia/core/service/mapper/BaseEntityMapper.java`

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-service`)