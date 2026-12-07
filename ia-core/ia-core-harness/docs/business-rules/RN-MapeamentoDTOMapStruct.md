# RN: MapeamentoDTOMapStruct

## Visão Geral
Define a regra de negócio para mapeamento bidirecional entre DTOs e entidades de domínio utilizando MapStruct com `componentModel=spring`, garantindo conversões consistentes e tipadas.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Regra | RN-MAPPER |
| ID | RN-MAPPER |
| CDU vinculada | UC-047-dtos-mappers-llm |
| Caso de teste vinculado | TC-CDU047-dtos-mappers-llm |

## Regra
RN-MAPPER - Mapeamento DTO<->Entidade via MapStruct (componentModel=spring)

## Critérios
- Mappers devem ser interfaces anotadas com `@Mapper(componentModel = "spring")`
- A conversão deve ser bidirecional (DTO -> Entidade e Entidade -> DTO)
- Os mappers devem ser gerados pelo annotation processor no tempo de compilação

## Referência
- **CDU**: UC-025 (GerenciamentoDTOs) / UC-047 (DTOs e Mappers LLM)
- **Service**: ia-core-service-model / ia-core-model
- **Módulo**: ia-core-service-model
- **Regra**: RN-MAPPER

## Regras Implementadas

### RN-MAPPER - Mapeamento DTO<->Entidade via MapStruct
- **Nome**: Mapeamento DTO<->Entidade via MapStruct (componentModel=spring)
- **Descrição**: Garante que o mapeamento entre DTOs e entidades de domínio seja realizado via MapStruct com `componentModel=spring`, gerando implementações de mapper beans gerenciadas pelo Spring, com conversões consistentes e tipo seguras.
- **Critérios**:
  - Mappers devem ser interfaces anotadas com `@Mapper(componentModel = "spring")`
  - A conversão deve ser bidirecional (DTO -> Entidade e Entidade -> DTO)
  - Os mappers devem ser gerados pelo annotation processor no tempo de compilação
  - Campos ausentes ou null devem ser tratados de acordo com a estratégia configurada
  - O mapeamento deve ser tipo seguro (sem uso de reflection em runtime)
- **Severidade**: INFO
- **Referência CDU**: UC-025-GerenciamentoDTOs

## Padrão de Implementação
Os mappers são definidos como interfaces MapStruct em cada módulo (service-model, model), com processamento de anotações configurado no `pom.xml` pai via `annotationProcessorPaths`.

## Referências
- ADR-210: Padrão DTO Mapper
- ADR-001: Usar MapStruct para Mapeamento DTO-Entidade
- Configuracao: `pom.xml` pai (annotationProcessorPaths)
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)
