# Proposal: Redução de boilerplate com Lombok no ia-core

## Why

A revisão geral do reactor `ia-core` em 2026-12-30 encontrou adoção parcial de Lombok e ainda muito boilerplate manual em fontes mantidas:

- **1.285 arquivos Java** em `src/main/java` (excluindo `ia-core-harness`, `target/`, `target.old/`, `node_modules/`, `generated/` e `.git/`), dos quais **319 já importam Lombok** e **966 não**.
- **143 arquivos com declaração de logger manual** (`LoggerFactory.getLogger`), incluindo **137 declarações seguras** que podem virar `@Slf4j` sem mudar nome/categoria do logger: 77 arquivos sem Lombok e 60 arquivos que já usam Lombok.
- **88 arquivos sem Lombok com getters/setters simples** (154 getters e 29 setters), dos quais **14 classes** de metadados, value objects, eventos e viewmodels têm alto valor para `@Getter`/`@Setter` seletivos.
- **75 classes com construtor único de atribuição pura de campos finais**, das quais **74** podem usar `@RequiredArgsConstructor` sem mudar assinatura/ordem/superclasse (uma está fora por sobreposição com change ativa).
- **34 entidades/mapped superclasses JPA já usam Lombok**; nenhuma precisa migrar.
- **2 builders manuais** (`TSID`, `TSIDConfig`) exigem semântica/licença própria e ficam fora do escopo.
- `equals`/`hashCode`/`toString` manuais existem em **9 arquivos** sensíveis ou com formato próprio (eventos, `JwtToken`, `TokenValidationResult`, `TSID`, exceções); a substituição automática mudaria comportamento ou exposição de segredo e não será feita.

Os ADRs 020, 021 e 023 já determinam o uso de Lombok no projeto; o `pom.xml` raiz já configura Lombok `1.18.48` com MapStruct e `lombok.config` habilita `lombok.addLombokGeneratedAnnotation = true`. A mudança é, portanto, uma refatoração interna incremental para alinhar o legado ao padrão aceito, sem alterar funcionalidades.

## What Changes

- **Logging (`@Slf4j`)**: substituir 137 declarações manuais seguras `private static final Logger log = LoggerFactory.getLogger(Classe.class)` por `@Slf4j`, em dois lotes (77 arquivos sem Lombok e 60 arquivos já com Lombok), preservando o nome/categoria do logger e excluindo categorias divergentes.
- **Acessores (`@Getter`/`@Setter`)**: aplicar anotações seletivas em 14 classes de alto valor:
  - `FieldMetadata`, `HelpMetadata`, `SearchRequestViewModel` e `IaCoreViewThemeProperties` em `ia-core-view`;
  - `TokenIssuedEvent`, `TokenRotatedEvent`, `TokenRevokedEvent` e `BaseServiceEvent` (apenas `@Getter`, preservando construtores e `toString` manuais);
  - `JwtCacheProperties`, `ServiceExecutionContext` (apenas `@Getter`; setters fluentes mantidos), `JwtToken` (apenas `@Getter`; `equals`/`hashCode`/`toString` com redação mantidos), `LgpdTransferService.TransferRecord`, `SubjectDataProvider.SubjectData` e `ConstrucaoPageViewModel` (apenas getters de estado).
  - Preservar validação/normalização (`IaCoreViewThemeProperties.setTheme`), setters fluentes e lógica de `ServiceExecutionContext`, `Objects.requireNonNull` de construtores e overrides de `readOnly` nos viewmodels.
- **Injeção (`@RequiredArgsConstructor`)**: converter **74 construtores puros de campos finais** (75 candidatos menos `PageViewModelConfig`, fora por sobreposição com change ativa), agrupados por módulo, com ordem de parâmetros idêntica e sem `super(...)` com argumentos, validação ou efeitos colaterais. Inclui classes aninhadas `TransferRecord` e `SubjectData` no lote de valor quando o construtor for de atribuição pura.
- **Guardrails explícitos**: não aplicar `@Data` em entidades JPA; não mexer nas 34 entidades já Lombok; não converter `TSID`/`TSIDConfig`; não usar `@ToString`/`@EqualsAndHashCode` em tipos sensíveis; não alterar builders manuais; não editar arquivos das changes ativas sem coordenação.
- **Coordenação**: o change é `HARD` e exige aprovação humana explícita antes de qualquer edição Java; arquivos compartilhados com `refactor-token-management-controller`, `ia-core-serviceconfig-superbuilder-factory` e `fix-corrupted-unicode-characters` devem ser confirmados como estáveis antes das tasks.

## Capabilities

### New Capabilities
- (none)

### Modified Capabilities
- (none — refatoração interna de redução de boilerplate, sem alteração de requisito funcional ou contrato externo; `skip_specs: true`)

Rastreabilidade canônica: `docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md`, `docs/business-rules/RN-LOMBOK-001.md`, `docs/test_cases/TC-LOMBOK-001.md`; ADRs `ADR-021`, `ADR-020` e `ADR-023`.

## Inventário resumido

| Categoria | Candidatos seguros | Exclusões / revisão manual |
|-----------|-------------------:|----------------------------|
| `@Slf4j` | 137 arquivos (77 sem Lombok + 60 com Lombok) | `NullResilienceContextPropagator` (categoria `SecurityContextPropagator`), `AbstractJob` (`MeuJob`), `FieldType` (variável `logger`), 3 serviços `*SecuredBaseService`/`BaseSecuredService` com logger não `static final`, `JwtTokenExpirationJob` (logger inline) |
| `@Getter`/`@Setter` | 14 classes de alto valor | Restantes ~74 arquivos com acessores simples/únicos em adapters, regras, exceções e views (baixo ganho ou herança/override) ficam para revisão posterior; `PageViewModelConfig` fora por sobreposição; `TokenValidationResult` mantido manual |
| `@RequiredArgsConstructor` | 74 classes (75 top-level menos `PageViewModelConfig`) + 2 aninhadas (`TransferRecord`, `SubjectData`) | Classes com `super(...)` com argumentos, validação, `Objects.requireNonNull`, múltiplos construtores ou lógica aberta |
| `@EqualsAndHashCode`/`@ToString` | 0 automáticos | Eventos com `toString` em formato próprio; `JwtToken` (redação), `TokenValidationResult`, `ValidationError`/record, `TSID`, exceções |
| `@Builder`/`@SuperBuilder` | 0 novos | 34 entidades JPA já usam Lombok; `TSID`/`TSIDConfig` builders manuais preservados |

Contagens por módulo do lote seguro de construtores: `ia-core-view` 18; `ia-core-security-service` 10 + `ia-core-security-view` 8; `ia-core-service` 9 + `ia-core-service-model` 1; `ia-core-communication-service` 4 + `ia-core-communication-view` 4 + `ia-core-flyway-service` 1 + `ia-core-flyway-view` 1; `ia-core-llm-service` 3 + `ia-core-llm-view` 8 + `ia-core-quartz-model` 1 + `ia-core-quartz-service` 2 + `ia-core-quartz-view` 2 + `ia-core-rest` 2.

## Impact

- Código afetado: somente fontes Java dos lotes acima; nenhuma entidade JPA, DTO REST, assinatura pública ou configuração de build é alterada.
- Build/dependências: nenhuma dependência nova; Lombok/MapStruct já configurados no reactor.
- Harness: novos artefatos AIUP `UC-118`, `RN-LOMBOK-001`, `TC-LOMBOK-001`, change OpenSpec e registros em `state.json`.
- Riscos: colisão de getters/setters com interfaces/overrides; construtor gerado mudar ordem/visibilidade; `@Slf4j` trocar categoria do logger; redação de token em `JwtToken`; conflito com changes ativas em JWT/configurações.
- Mitigação: lotes pequenos com critérios mecânicos, auditoria de exclusões, compilação/testes por módulo e suíte completa do reactor ao final.
- Blast radius classificado como `HARD` (referências a ADRs, segurança/JWT e alteração de construtores/DTOs); aprovação humana explícita pendente em `state.json.change_tracking.reduce-boilerplate-with-lombok.blast_radius_gates`.
