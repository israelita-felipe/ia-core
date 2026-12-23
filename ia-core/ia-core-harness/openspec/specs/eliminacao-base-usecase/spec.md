# eliminacao-base-usecase Specification

## Purpose

Contratos de caso de uso do ia-core expressam capacidade (leitura ou escrita) em vez de carregar o tipo da entidade: `ReadOnlyUseCase<D>` para consulta, `CrudUseCase<D>` para CRUD, sem `BaseUseCase<T,D>`.

## Requirements

### Requirement: Os contratos de caso de uso expressam apenas capacidade
O sistema MUST NOT declarar `BaseUseCase`; os ports de caso de uso MUST estender `CrudUseCase<D>` quando expõem escrita e `ReadOnlyUseCase<D>` quando expõem apenas leitura.

#### Scenario: Port com escrita
- **WHEN** um caso de uso expõe `save`/`delete`
- **THEN** ele estende `CrudUseCase<DTO>`

#### Scenario: Port somente leitura
- **WHEN** um caso de uso expõe apenas `count`/`find`/`findAll`
- **THEN** ele estende `ReadOnlyUseCase<DTO>`

#### Scenario: Nenhum BaseUseCase
- **WHEN** o código-fonte é pesquisado por `BaseUseCase`
- **THEN** não há nenhuma ocorrência em arquivos Java ativos

### Requirement: O tipo da entidade não é parâmetro dos contratos de caso de uso
`ReadOnlyUseCase` e `CrudUseCase` MUST ter apenas o parâmetro `D`; o tipo da entidade MUST permanecer apenas em componentes que o usam estruturalmente (`CrudService<T,D>`, `BaseController<T,D>`, mappers, repositórios e DTOs).

#### Scenario: Port de domínio
- **WHEN** `UserUseCase` é declarado
- **THEN** ele estende `CrudUseCase<UserDTO>` sem referenciar a entidade `User` no contrato

#### Scenario: Serviço de CRUD
- **WHEN** `CrudService` é declarado
- **THEN** ele mantém `T extends BaseEntity` para repositório/mapper e estende `CrudUseCase<D>`

### Requirement: Os consumidores genéricos usam as capacidades
Controllers, managers, configs e `CrudService` MUST depender de `CrudUseCase<D>` (ou `ReadOnlyUseCase<D>` quando só consultam), preservando a inferência de tipo do `getService()` dos controllers.

#### Scenario: Controller base
- **WHEN** um controller concreto chama `getService()`
- **THEN** o tipo retornado é inferido como o `CrudUseCase<DTO>` concreto, sem cast manual

#### Scenario: Manager de listagem
- **WHEN** um manager executa `findAll`
- **THEN** ele o faz via `CrudUseCase<DTO>` (ou `ReadOnlyUseCase<DTO>`)

### Requirement: A remoção não altera comportamento em runtime
A remoção MUST ser apenas de tipos: os testes existentes dos módulos afetados MUST permanecer verdes, sem enfraquecimento de asserções.

#### Scenario: Suíte de testes
- **WHEN** os módulos afetados são testados
- **THEN** a suíte passa com a mesma contagem de falhas de antes (zero)

#### Scenario: Compilação do reactor
- **WHEN** o reactor completo é compilado
- **THEN** não há erro de tipo nem referência pendente
