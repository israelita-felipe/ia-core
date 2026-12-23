# Revisão da Stack — módulos `ia-core-llm-*`

- Data: 2026-12-21
- Escopo: 177 classes Java em `ia-core-llm-model`, `ia-core-llm-service-model`, `ia-core-llm-service`, `ia-core-llm-rest` e `ia-core-llm-view`.
- Convenções verificadas: entidade, DTO, service, serviceconfig, repository, port, adapter, mapper, controller, manager, managerconfig, viewmodel, viewmodelconfig, pageview, listview, formview, usecase, client.

## Inventário por camada

| Camada | Qtd |
|---|---:|
| Outros (regras, validators, handlers, translators, enums, exceções, utils) | 64 |
| DTO | 26 |
| Service | 15 |
| ViewModel | 10 |
| Client | 9 |
| Manager | 8 |
| ViewModelConfig | 7 |
| Controller | 6 |
| Mapper | 5 |
| ManagerConfig | 5 |
| PageView | 5 |
| Repository / RepositoryPort / Adapter | 4 / 3 / 3 |
| UseCase | 2 |
| ListView / FormView | 2 / 2 |
| ServiceConfig | 1 |

## Validações que passaram
- **Entidades** (`Agente`, `LlmSession`, `Ontologia`, `Skill`, `Axioma`): estendem `BaseEntity`, têm `TABLE_NAME`/`SCHEMA_NAME`, `@SuperBuilder(toBuilder)`, `@NoArgsConstructor`, `callSuper`, sem `@Id` próprio e associações `LAZY`.
- **DTOs de entidade**: implementam `DTO<T>` (direto ou via `AbstractBaseEntityDTO`), usam `CAMPOS` (ADR-040) e ficam nos módulos `*-service-model`.
- **Controllers**: `@RestController` + `@RequestMapping` + `@Tag` (6/6).
- **PageView/ListView/FormView**: estendem as bases de view do `ia-core-view`.
- **ManagerConfig**: estendem as bases de configuração de manager.
- **Usecase**: `AgenteUseCase`, `AgentSessionUseCase` são interfaces nos módulos de modelo.

## Desvios encontrados

| Severidade | Classe(s) | Problema | Ação |
|---|---|---|---|
| Alta | `AgenteClient`, `ChatClient`, `AgentSessionClient` | interfaces Feign sem `@FeignClient` (as demais têm) | **Corrigido** nesta revisão |
| Média | `AgenteServiceConfig` | sem `@Component` e sem consumidor - configuração morta | Reportado |
| Média | `ChatDialogViewModelConfig` | sem bean Spring; `ChatDialog`/`ChatManager` sem uso por view roteada | Reportado (pacote de chat provável legado) |
| Média | `DefaultOwlService`, `OpenlletReasonerService` | classes concretas sem `@Service`, instanciadas com `new` | Reportado (padrão inconsistente com ADR-004) |
| Baixa | `LlmSessionMapper`, `OwlAxiomToFatoradoMapper` | mappers manuais em vez de MapStruct (ADR-001) | Reportado |
| Baixa | `ChatManager`, `AgentSessionManager`, `ViewChatMemoryManager` | não estendem `DefaultBaseManager` (o segundo implementa um use case) | Reportado |

## Falsos positivos do detector
- `AcpClient`/`AcpSdkClient`: não são Feign; são a porta/adapter do protocolo ACP.
- `CoreOWLService`: interface de serviço, não bean.
- `AxiomaSearchRequestDTO`: estende `SearchRequestDTO`, que já implementa `DTO<SearchRequest>`.
- `CossenoEscalarService`/`OWLReasoningService`: utilitários/interfaces do subsistema OWL.

## Recomendações
1. Remover ou anotar `AgenteServiceConfig` e o pacote de chat legado (`ChatDialog`, `ChatManager`, `ChatClient`) após validação de uso.
2. Padronizar os serviços OWL como beans Spring (`@Service`) e injetá-los, eliminando `new DefaultOwlService()`.
3. Migrar mappers manuais para MapStruct quando houver mais de uma conversão a manter.
4. Padronizar a configuração de view models em `@Component` (como `ValidacaoPageViewModelConfig`).

## Resoluções (2026-12-21)

| Item | Resolução |
|---|---|
| `AgenteClient`, `ChatClient`, `AgentSessionClient` sem `@FeignClient` | **Corrigido** - anotações adicionadas |
| `AgenteServiceConfig` morto | **Removido** (sem consumidor) |
| Pacote de chat legado (`chat/ChatDialog`, `ChatDialogViewModel`, `ChatDialogViewModelConfig`, `ChatManager`, `ChatClient`, `dialog/ChatDialog`, `memory/ViewChatMemoryManager`) | **Removido** - sem view roteada nem consumidor externo |
| `DefaultOwlService` sem `@Service` | **Corrigido** - virou bean e é injetado em `OntologiaSessaoService` |
| `OpenlletReasonerService` | **Mantido não-bean** como colaborador interno do `DefaultOwlService` (a anotação criaria ciclo de construção `DefaultOwlService ↔ OpenlletReasonerService`) |
| Mappers manuais (`LlmSessionMapper`, `OwlAxiomToFatoradoMapper`) | **Mantidos** como exceção justificada: conversão estática/pura e mapeamento específico de OWL |
| `ChatManager`, `ViewChatMemoryManager` | Resolvidos com a remoção do pacote de chat |
| `AgentSessionManager` | **Mantido** - implementa `AgentSessionUseCase` diretamente (não é um manager CRUD) |

## Segunda rodada (2026-12-21)

Após as resoluções, a auditoria ficou com **169 classes** e apenas as exceções justificadas:

| Classe | Motivo |
|---|---|
| `AgentSessionManager` | implementa `AgentSessionUseCase` (não é manager CRUD) |
| `OpenlletReasonerService` | colaborador interno do `DefaultOwlService` (ciclo de construção se virar bean) |
| `LlmSessionMapper`, `OwlAxiomToFatoradoMapper` | conversão estática pura / mapeamento OWL específico |
| `OntologiaFormViewModelConfig`, `AgenteFormViewModelConfig` | value objects criados pelo `PageViewModelConfig` (`config.cast()`), não são beans |
| `AxiomaSearchRequestDTO` | falso positivo: estende `SearchRequestDTO`, que implementa `DTO<SearchRequest>` |

Removidos nesta rodada por estarem mortos: `AgentDialogViewModel` + `AgentDialogViewModelConfig` e `CossenoEscalarService` (sem consumidor e sem teste).

## Validação
- `./mvnw clean install`: sucesso.
- Gate Checkstyle: sucesso.
