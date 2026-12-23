# Proposal: Padronização de Ports and Adapters no ia-core

## Why

O ia-core já possui implementação parcial de Ports and Adapters limitada ao eixo de persistência (17 `*RepositoryPort` + 16 `*JpaRepositoryAdapter`). No entanto, os conceitos estão subexplorados:

- Não há Driving Ports para casos de uso de negócio específicos (apenas `CrudUseCase`/`ReadOnlyUseCase` genéricos).
- Services injetam Repository JPA diretamente, violando a regra de dependência inward.
- View Managers implementam `*UseCase` incorretamente (acoplam UI ao contrato sem executá-lo).
- Não há adapter de entrada intermediário entre Manager e Feign Client.
- Não há verificação automatizada de dependências (ArchUnit) para prevenir erosão arquitetural.

## What Changes

### 1. ADR dedicado a Ports and Adapters (Hexagonal Architecture)
Criar `ADR-104` documentando Driving Ports, Driven Ports, Driving Adapters, Driven Adapters e a regra de dependência inward.

### 2. Especificar RepositoryPorts por domínio
Adicionar métodos de negócio aos `*RepositoryPort` existentes (ex: `UserRepositoryPort.findByUserCode`, `findByEmail`, `findAtivos`).

### 3. Substituir Repository JPA por RepositoryPort nos services
Migrar os services que injetam `*Repository` diretamente para injetar `*RepositoryPort` (23 pontos de injeção mapeados em services, configs e regras):
- `ia-core-security-service`: CoreJwtAuthenticationService, DefaultFunctionalityManager, LgpdErasureService, LgpdAccessService, LgpdConsentService, LgpdRetentionScheduler, RevocationPropagationService
- `ia-core-communication-service`: MensagemBatchProcessor, MensagemServiceConfig, WebhookEventListener
- `ia-core-llm-service`: LlmSessionService, LlmAgentService, OntologiaSessaoService

### 4. Corrigir View Managers (consumir, não implementar UseCase)
Alterar Managers das views para injetar `*UseCase` em vez de implementá-lo:
- `ia-core-security-view`: UserManager, RoleManager, PrivilegeManager
- `ia-core-communication-view`: MensagemManager, GrupoContatoManager, ModeloMensagemManager, ContatoMensagemManager
- `ia-core-quartz-view`: QuartzJobManager
- `ia-core-llm-view`: AgentSessionManager

### 5. Criar adapters de entrada intermediários na view
Criar `*UseCaseFeignAdapter` (implementa `*UseCase`, delega para `@FeignClient`) para cada domínio:
- `UserUseCaseFeignAdapter`, `RoleUseCaseFeignAdapter`, `PrivilegeUseCaseFeignAdapter`
- `MensagemUseCaseFeignAdapter`, `GrupoContatoUseCaseFeignAdapter`, `ModeloMensagemUseCaseFeignAdapter`, `ContatoMensagemUseCaseFeignAdapter`
- `QuartzJobUseCaseFeignAdapter`, `AgentSessionUseCaseFeignAdapter`

### 6. Verificação automatizada (ArchUnit)
Adicionar testes de arquitetura para enforçar regra de dependência inward.

## Scope Guards

### IN SCOPE
- ✅ ADR-104: Ports and Adapters
- ✅ RepositoryPorts com métodos de negócio
- ✅ Substituição de Repository JPA por RepositoryPort em 14 services
- ✅ Correção de View Managers para consumir UseCase
- ✅ Criação de `*UseCaseFeignAdapter` para cada domínio
- ✅ Testes ArchUnit de dependência inward

### OUT OF SCOPE
- ❌ Criação de novos módulos
- ❌ Novos casos de uso de negócio além do CRUD existente
- ❌ Flyway migrations
- ❌ Novos provedores LLM (Ollama/OpenAI já existem via ia-core-llm-service)

## Acceptance Criteria

1. **ADR-104 criado e aprovado** documentando Ports and Adapters.
2. **Todos os services mapeados** injetam `*RepositoryPort` em vez de `*Repository`.
3. **Todos os `*RepositoryPort`** têm pelo menos 2 métodos de negócio específicos por domínio.
4. **Nenhum View Manager** declara `implements *UseCase`.
5. **Cada domínio tem um `*UseCaseFeignAdapter`** que implementa `*UseCase` delegando para `@FeignClient`.
6. **Testes ArchUnit passam** verificando que services não importam classes de infraestrutura (dependência `archunit-junit5` adicionada).
7. **`mvn test -pl <modulo>` passa** em todos os módulos afetados.
8. **Cobertura JaCoCo ≥85%** nos módulos alterados.
