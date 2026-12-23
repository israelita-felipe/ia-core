# Spec Delta: Anotação LGPD das classes de DTO

## ADDED Requirements

### Requirement: Cobertura de anotações LGPD nos DTOs de serviço

O sistema SHALL declarar as anotações LGPD (`@LgpdPersonalData`, `@LgpdLegalBasis`, `@LgpdConsentAnnotation`, `@LgpdErasable`, `@LgpdRetention`, `@LgpdDataSubjects`, `@LgpdInternationalTransfer`, `@LgpdAutomatedDecision`, `@LgpdDpo`) nos campos dos DTOs de serviço (`ia-core-*-service-model`) que expõem dados pessoais, e SHALL usar entidades JPA apenas como fallback quando o dado não for exposto por DTO.

#### Scenario: DTO de resposta com dado pessoal
- **WHEN** um DTO de resposta expõe um dado pessoal (ex.: `ConsentResponseDTO.personalData`)
- **THEN** o campo é anotado com `@LgpdPersonalData` (e `@LgpdLegalBasis`/demais anotações aplicáveis)
- **AND** `LgpdAnnotationScanner.scan(dtoClass)` detecta a anotação

#### Scenario: DTO de requisição ou filtro com dado pessoal
- **WHEN** um DTO de entrada ou de busca carrega dado pessoal (ex.: filtro por CPF)
- **THEN** o campo correspondente é anotado
- **AND** a consulta é tratada como acesso a dado pessoal pela auditoria

#### Scenario: Fallback em entidade JPA
- **WHEN** o dado pessoal não é exposto por nenhum DTO
- **THEN** a entidade JPA correspondente é anotada
- **AND** o motivo do fallback fica documentado no inventário

#### Scenario: Sem duplicidade DTO/entidade
- **WHEN** o DTO já expõe e anota o dado pessoal
- **THEN** a entidade JPA não repete a mesma anotação
- **AND** apenas um registro LGPD é gerado por tratamento

#### Scenario: Herança de DTO
- **WHEN** o campo anotado é declarado em uma superclasse do DTO
- **THEN** `LgpdAnnotationScanner` detecta a anotação percorrendo a hierarquia
