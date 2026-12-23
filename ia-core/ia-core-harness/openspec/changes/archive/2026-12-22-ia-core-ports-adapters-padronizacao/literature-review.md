# Literature Review: Ports and Adapters (Hexagonal Architecture) no ia-core

## Resumo Executivo

Este documento revisa a literatura aplicável à padronização de Ports and Adapters (Hexagonal Architecture) no framework ia-core, com foco na criação de Driving Ports (`*UseCase`), Driven Ports (`*RepositoryPort`), Driving Adapters (controllers, Feign clients) e Driven Adapters (JPA adapters), além da camada intermediária de adapters de entrada na view.

## Fontes Consultadas

### Artigos arXiv (salvos em docs/references/)

| Artigo | arXiv ID | Relevância |
|--------|----------|------------|
| Quantitative Analysis of Technical Debt and Pattern Violation in LLM Architectures | 2512.04273 | Demonstra que, sem linting arquitetural automatizado, 80% dos microserviços violam Ports and Adapters, criando dependências circulares entre Domain e Infrastructure. Justifica a necessidade de ArchUnit para enforçar a regra de dependência inward no ia-core. |
| Reusability in MLOps: Leveraging Ports and Adapters to Build a Microservices Architecture for the Maritime Domain | 2512.08657 | Demonstra que Ports devem ser **específicos e agnósticos**, fornecendo apenas o necessário ao core. Adapters devem ser **finais, sem lógica de negócio**. Aplica-se diretamente aos `RepositoryPort` genéricos atuais do ia-core, que expõem apenas CRUD básico sem métodos de negócio. |
| Domain-Driven Design in Practice: A Large-Scale Empirical Characterisation | 2607.06471 | Hexagonal Architecture aparece em 11.91% dos repositórios DDD open-source — padrão maduro mas subutilizado. Oportunidade de diferenciação para o ia-core ao aprofundar Ports and Adapters além do básico de persistência. |

### ADRs do ia-core relevantes

| ADR | Título | Relevância para a change |
|-----|--------|-------------------------|
| ADR-067 | Adotar Clean Architecture | Estabelece regra de dependência inward e separação em camadas. Não menciona Ports/Adapters explicitamente. |
| ADR-092 | Usar Data Mapper para Persistência de Dados | Define Data Mapper para separar persistência de negócio. |
| ADR-093 | Usar Repository para Abstração de Coleção | Define Repository como interface orientada a coleção. Base para `RepositoryPort`. |
| ADR-074 | Usar Adapter para Integração de Interfaces Incompatíveis | Define Adapter como intermediário para interfaces incompatíveis. Base para adapters de entrada na view. |

### Documentação oficial consultada

- Spring Data JPA Reference Documentation (repository abstraction)
- Spring Cloud OpenFeign Reference (declarative REST clients)
- Baeldung - Hexagonal Architecture in Java

## Achados Principais

1. **GAP: Não há ADR dedicado a Ports and Adapters.** ADR-067 adota Clean Architecture e menciona Hexagonal como alternativa rejeitada por "Complexidade adicional", sem justificativa aprofundada.

2. **GAP: RepositoryPorts são vazios.** Os 17 `*RepositoryPort` existentes estendem `RepositoryPort<T, ID>` mas não adicionam métodos de negócio específicos por domínio (ex: `findByEmail`, `findAtivos`).

3. **GAP: Services injetam Repository JPA diretamente.** 14 serviços em `ia-core-security-service`, `ia-core-communication-service` e `ia-core-llm-service` injetam `*Repository` (Spring Data JPA) em vez de `*RepositoryPort`, violando a regra de dependência inward.

4. **GAP: View Managers implementam UseCase incorretamente.** `UserManager implements UserUseCase` acopla a view ao contrato de negócio sem executá-lo. O correto é o Manager consumir o UseCase via injeção.

5. **GAP: Não há adapter de entrada intermediário na view.** O `UserClient` (@FeignClient) não pode implementar `UserUseCase` diretamente devido a incompatibilidades de assinatura (exceções verificadas, anotações HTTP, tipos genéricos). É necessário um adapter de entrada intermediário (`*UseCaseFeignAdapter`).

6. **GAP: Não há verificação automatizada de dependências.** Não existem testes ArchUnit para enforçar que services não importem classes de infraestrutura (JPA, Spring MVC, Vaadin).

## Gaps Identificados

| ID | Gap | Severidade | Artefato relacionado |
|----|-----|------------|---------------------|
| G-001 | Ausência de ADR dedicado a Ports and Adapters | Alta | ADR-104 a criar |
| G-002 | RepositoryPorts sem métodos de negócio | Média | `*RepositoryPort` interfaces |
| G-003 | 14 services injetam Repository JPA diretamente | Alta | security-service, communication-service, llm-service |
| G-004 | View Managers implementam UseCase incorretamente | Alta | security-view, communication-view, quartz-view, llm-view |
| G-005 | Ausência de adapter de entrada intermediário na view | Alta | `*UseCaseFeignAdapter` a criar |
| G-006 | Nenhum teste ArchUnit de dependência inward | Média | Testes de arquitetura a criar |

## Recomendações para a Spec

1. Criar ADR-104 dedicado a Ports and Adapters (Hexagonal Architecture), documentando Driving Ports, Driven Ports, Driving Adapters e Driven Adapters.
2. Especificar `*RepositoryPort` com métodos de negócio por domínio (não apenas CRUD genérico).
3. Substituir injeção de `*Repository` por `*RepositoryPort` nos 14 services identificados.
4. Corrigir View Managers para consumir `*UseCase` via injeção, não implementá-lo.
5. Criar adapters de entrada intermediários (`*UseCaseFeignAdapter`) que implementem `*UseCase` delegando para `@FeignClient`.
6. Adicionar testes ArchUnit para enforçar regra de dependência inward.
7. Manter interface `*UseCase` como contrato comum entre view e API (caixa preta).

## Referências

- `docs/references/arxiv-2025-hexagonal-arch-2512.04273.md`
- `docs/references/arxiv-2025-ports-adapters-monorepo-2512.08657.md`
- `docs/references/arxiv-2026-ddd-hexagonal-2607.06471.md`
- `docs/architecture/decisions/ADR-067-adr-067-adotar-clean-architecture.md`
- `docs/architecture/decisions/ADR-092-adr-092-usar-data-mapper-para-persistncia-de-dados.md`
- `docs/architecture/decisions/ADR-093-adr-093-usar-repository-para-abstrao-de-coleo.md`
- `docs/architecture/decisions/ADR-074-adr-074-usar-adapter-para-integrao-de-interfaces-incompatveis.md`
