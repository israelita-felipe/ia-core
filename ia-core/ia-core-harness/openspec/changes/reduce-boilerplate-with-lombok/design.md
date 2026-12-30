# Design

## Context

A exploração read-only do reactor `ia-core` em 2026-12-30 (excluindo `target/`, `target.old/`, `node_modules/`, `.git/`, `generated/` e `ia-core-harness/`) levantou o baseline de Lombok:

- **1.285** arquivos Java em `src/main/java`; **319** importam Lombok e **966** não.
- Uso Lombok já existente por arquivo: `@Getter` 183, `@Setter` 60, `@Data` 75, `@Builder` 41, `@SuperBuilder` 89, `@NoArgsConstructor` 114, `@AllArgsConstructor` 113, `@RequiredArgsConstructor` 58, `@EqualsAndHashCode` 62, `@ToString` 16, `@Slf4j` 12.
- **34/34** entidades/mapped superclasses JPA já usam Lombok.
- O `pom.xml` raiz fixa `lombok.version=1.18.48` e `mapstruct-lombok.version=0.2.0` com annotation processors configurados; `lombok.config` tem `lombok.addLombokGeneratedAnnotation = true`.
- ADRs aceitos: `ADR-021` (Lombok para boilerplate), `ADR-020` (`@SuperBuilder` em entidades JPA), `ADR-023` (Builder com Lombok).

### Varredura qualitativa

1. **Loggers manuais**: 140 arquivos com declaração `static final Logger` correspondente a `LoggerFactory.getLogger`; após exigir variável `log`, categoria igual à classe, declaração única e ausência de casos especiais, restam **137 arquivos seguros** (77 sem import Lombok, 60 já com Lombok).
2. **Acessores simples**: 88 arquivos sem Lombok com getters/setters padrão (154 getters, 29 setters). Muitos são adapters, regras ou exceções com apenas 1 getter/override; 14 classes de alto valor foram selecionadas para `@Getter`/`@Setter` seletivos.
3. **Construtores puros**: 75 classes top-level com um único construtor público cujo corpo apenas atribui `this.campo = campo` para todos os campos `private final`, na mesma ordem dos parâmetros, sem `super(...)` com argumentos. Excluindo `PageViewModelConfig` por sobreposição com change ativa, restam **74**. Casos aninhados `TransferRecord` e `SubjectData` são tratados no lote de valor.
4. **Igualdade/formatação/builders**: 9 arquivos com `equals`/`hashCode`/`toString` manuais; 2 builders manuais (`TSID`, `TSIDConfig`). Nenhuma conversão automática é segura.

## Goals / Non-Goals

**Goals:**
- Reduzir boilerplate com `@Slf4j`, `@Getter`/`@Setter` e `@RequiredArgsConstructor` em lotes semanticamente equivalentes.
- Preservar 100% de APIs públicas, assinaturas, comportamento, validação, segurança e formato de logs/eventos.
- Manter rastreabilidade reproduzível do inventário e exclusões explícitas.
- Deixar a base de código alinhada aos ADRs 020/021/023 sem tocar entidades JPA já migradas.

**Non-Goals:**
- Aplicar `@Data` em entidades JPA ou DTOs de forma indiscriminada.
- Converter builders manuais, `TSID`, `TSIDConfig`, `JwtTokenServiceConfig` ou classes de configuração de `*ViewModelConfig`/`*PageViewModelConfig`.
- Substituir `equals`/`hashCode`/`toString` de tipos sensíveis ou com formato próprio.
- Reformatar arquivos inteiros, renomear classes, alterar contratos REST/banco, editar ADRs ou dependências.
- Editar as changes ativas concorrentes ou seus arquivos em andamento sem coordenação.

## Decisões

1. **Lotes separados para `@Slf4j`.**
   - *Decisão:* dois lotes (77 arquivos sem Lombok e 60 que já usam Lombok), aplicando apenas em classes com declaração única `static final Logger log = LoggerFactory.getLogger(PrópriaClasse.class)`.
   - *Rationale:* `@Slf4j` gera o campo `log` no nome da própria classe; arquivos com categoria divergente ou variável `logger` exigiriam mudar semântica ou referências. Separar arquivos que já importam Lombok reduz risco de import/ordem.

2. **Exclusões de logging explícitas.**
   - *Decisão:* não alterar `NullResilienceContextPropagator` (uma das declarações usa `SecurityContextPropagator.class`), `AbstractJob` (`MeuJob.class`), `FieldType` (variável `logger`, múltiplas referências), `FindSecuredBaseService`/`BaseSecuredService`/`ListSecuredBaseService` (logger não `static final`) e `JwtTokenExpirationJob` (logger inline sem declaração).
   - *Rationale:* cada caso altera nome/categoria ou estrutura do logger; revisão manual separada evita regressão em observabilidade.

3. **Acessores por campo quando houver risco de expandir API ou remover lógica.**
   - *Decisão:* usar `@Getter` de classe apenas quando todos os campos têm getter simples equivalente. Usar anotação de campo quando a classe tiver campos sem acessor público ou métodos customizados.
   - *Rationale:* `@Getter`/`@Setter` de classe podem gerar métodos para campos que hoje não são expostos. Exemplos: `SearchRequestViewModel` recebe `@Setter` só em `readOnly`/`model` (não gerar `setObjectType`/`setFiltersViewModel`); `IaCoreViewThemeProperties` mantém `setTheme` manual com validação e recebe `@Setter` só em `darkMode`; `ConstrucaoPageViewModel` recebe `@Getter` só em `jobId`/`status`/`ultimoResultado` (não gerar `getManager`).

4. **`@RequiredArgsConstructor` somente para construtores de atribuição pura.**
   - *Decisão:* aplicar nas 74 classes top-level cujo único construtor público apenas atribui todos os campos `private final` na mesma ordem de declaração, sem `super(...)` com argumentos e sem validação/efeito colateral. Também nas aninhadas `TransferRecord` e `SubjectData`.
   - *Rationale:* `@RequiredArgsConstructor` gera construtor com campos `final`/`@NonNull` na ordem de declaração; qualquer divergência de ordem, `super` com argumento, `Objects.requireNonNull` ou lógica exigiria construtor manual. `PageViewModelConfig` fica fora para não colidir com `ia-core-serviceconfig-superbuilder-factory`.

5. **Preservar semântica sensível e formatos manuais.**
   - *Decisão:* não usar `@ToString`/`@EqualsAndHashCode` em `JwtToken`, `TokenValidationResult`, eventos, `ValidationError` ou exceções; em `JwtToken`, apenas `@Getter` nos três campos simples, mantendo `equals`/`hashCode` e `toString` com redação do token. Eventos `Token*Event` e `BaseServiceEvent` recebem apenas `@Getter`, mantendo construtores com `super(source)` e `toString` com formato `Classe[...]`.
   - *Rationale:* `JwtToken.toString` não expõe o token completo (privacidade/segurança); eventos podem ser consumidos em logs/testes com formato atual; `TokenValidationResult` combina resultados e usa `Optional` em getter, fora do padrão Lombok.

6. **Entidades JPA e builders manuais fora de escopo.**
   - *Decisão:* não alterar as 34 entidades/mapped superclasses já Lombok; não converter `TSID` (licença MIT e builder com semântica própria) nem `TSIDConfig` (builder resolve system properties/defaults).
   - *Rationale:* `ADR-020` já está atendido; `@Data`/`@Builder` indiscriminados em entidades/TSID são proibidos ou arriscados.

7. **Coordenação com changes ativas.**
   - *Decisão:* confirmar no início e antes de cada lote que arquivos modificados/criados por `refactor-token-management-controller` (`TokenManagementController`, `JwtTokenManagement*`, `JwtTokenServiceConfig`, `JwtTokenMapper`, `jwt/port`, `jwt/adapter`, `jwt/config`), `ia-core-serviceconfig-superbuilder-factory` (`*ServiceConfig`, `*ManagerConfig`, `AbstractBaseService`, `CrudBaseService`, `PageViewModelConfig`, `*ViewModelConfig`) e `fix-corrupted-unicode-characters` não foram alterados; se houver sobreposição, o arquivo é excluído do lote e registrado como pendência.
   - *Rationale:* evita conflitos com trabalho em andamento e preserva histórico/rastreabilidade.

## Inventário do escopo inicial

### `@Slf4j` — 137 arquivos seguros

Distribuição por módulo (sem Lombok + com Lombok):
- `ia-core-communication-rest`: 4 + 0
- `ia-core-communication-service`: 14 + 10
- `ia-core-flyway-service`: 1 + 4
- `ia-core-flyway-view`: 2 + 1
- `ia-core-llm-model`: 0 + 1
- `ia-core-llm-service`: 4 + 4
- `ia-core-llm-view`: 8 + 0
- `ia-core-model`: 1 + 0
- `ia-core-nlp`: 0 + 1
- `ia-core-quartz-service`: 6 + 13
- `ia-core-resilience4j`: 10 + 5
- `ia-core-rest`: 2 + 1
- `ia-core-security-service`: 4 + 9
- `ia-core-security-view`: 5 + 2
- `ia-core-service`: 2 + 4
- `ia-core-service-model`: 0 + 1
- `ia-core-view`: 14 + 4

Critério reproduzível: arquivo em `src/main/java` com exatamente uma declaração `static final` de `Logger log = LoggerFactory.getLogger(<NomeDaClasse>.class)`, sem segunda declaração de logger; excluir os casos listados em Decisões 2 e arquivos de changes ativas.

### `@Getter`/`@Setter` — 14 classes

| Módulo | Classe | Anotação prevista | Cuidado |
|--------|--------|-------------------|---------|
| `ia-core-view` | `help/documentation/FieldMetadata.java` | `@Getter` `@Setter` | manter `fromComponent` |
| `ia-core-view` | `help/documentation/HelpMetadata.java` | `@Getter` `@Setter` | manter métodos estáticos/Javadoc |
| `ia-core-view` | `components/filter/viewModel/SearchRequestViewModel.java` | `@Getter` + `@Setter` em `readOnly`/`model` | não gerar setters para `filtersViewModel`/`objectType`; construtor segue na fase de construtores |
| `ia-core-view` | `theme/IaCoreViewThemeProperties.java` | `@Getter` + `@Setter` em `darkMode` | manter `setTheme` com normalização/validação |
| `ia-core-security-service` | `authentication/event/TokenIssuedEvent.java` | `@Getter` | manter construtor com `super(source)` e `toString` |
| `ia-core-security-service` | `authentication/event/TokenRotatedEvent.java` | `@Getter` | manter construtor e `toString` (formato atual omite datas) |
| `ia-core-security-service` | `authentication/event/TokenRevokedEvent.java` | `@Getter` | manter construtor e `toString` |
| `ia-core-service` | `event/BaseServiceEvent.java` | `@Getter` | manter construtores e `toString`; `hasData()` permanece |
| `ia-core-security-service` | `config/JwtCacheProperties.java` | `@Getter` `@Setter` | propriedades Spring Boot |
| `ia-core-service` | `context/ServiceExecutionContext.java` | `@Getter` | manter setters fluentes, `setModel`, `cancel`, `setIsUpdate`; construtor na fase 3 |
| `ia-core-security-model` | `authentication/JwtToken.java` | `@Getter` | manter `equals`/`hashCode` e `toString` com redação; não usar `@ToString`/`@Data` |
| `ia-core-security-service` | `lgpd/LgpdTransferService.java` (`TransferRecord`) | `@Getter` + `@RequiredArgsConstructor` | classe aninhada estática; construtor público preservado |
| `ia-core-security-service` | `lgpd/spi/SubjectDataProvider.java` (`SubjectData`) | `@Getter` + `@RequiredArgsConstructor` | classe aninhada de interface; construtor público preservado |
| `ia-core-llm-view` | `construcao/page/ConstrucaoPageViewModel.java` | `@Getter` em `jobId`/`status`/`ultimoResultado` | manter construtor com `Objects.requireNonNull` e `isReadOnly`/`setReadOnly` |

### `@RequiredArgsConstructor` — 74 classes top-level

- `ia-core-view`: 18 (inclui `SearchRequestViewModel`; exclui `PageViewModelConfig` e `*ViewModelConfig`/`*PageViewModelConfig`)
- `ia-core-security-service`: 10; `ia-core-security-view`: 8
- `ia-core-service`: 9; `ia-core-service-model`: 1
- `ia-core-communication-service`: 4; `ia-core-communication-view`: 4; `ia-core-flyway-service`: 1; `ia-core-flyway-view`: 1
- `ia-core-llm-service`: 3; `ia-core-llm-view`: 8; `ia-core-quartz-model`: 1; `ia-core-quartz-service`: 2; `ia-core-quartz-view`: 2; `ia-core-rest`: 2

Critério reproduzível: classe top-level não Lombok em `src/main/java` com exatamente um construtor (público), todos os campos `private final` atribuídos por `this.x = x` na mesma ordem dos parâmetros, sem outra instrução, sem `super(...)` com argumentos e sem validação/efeito colateral. Confirmar também que não há construtor protegido/privado extra.

### Exclusões explícitas

- 34 entidades/mapped superclasses JPA (`@Entity`/`@MappedSuperclass`/`@Embeddable`) — todas já Lombok; proibido `@Data`.
- `TSID.java`, `TSIDConfig.java` — licença e builders manuais com semântica própria.
- `JwtTokenServiceConfig.java`, `PageViewModelConfig.java`, `*ViewModelConfig`/`*PageViewModelConfig` — sobreposição com `ia-core-serviceconfig-superbuilder-factory`/JWT.
- Arquivos modificados/criados por `refactor-token-management-controller` e `fix-corrupted-unicode-characters`.
- `JwtToken` e `TokenValidationResult` para `equals`/`hashCode`/`toString`.
- Eventos `Token*Event`/`BaseServiceEvent` para `toString`.
- `NullResilienceContextPropagator`, `AbstractJob`, `FieldType`, `FindSecuredBaseService`, `BaseSecuredService`, `ListSecuredBaseService`, `JwtTokenExpirationJob` para logging automático.
- Os ~74 demais arquivos com acessores simples/únicos (adapters, regras, exceções, views) não entram no primeiro escopo; podem ser avaliados em change futura após medir ganho.

## Risks / Trade-offs

- [Conflito com changes ativas] → coordenação e verificação de `git status` antes de cada lote; exclusão temporária de arquivos compartilhados.
- [`@Slf4j` alterar categoria/nome do logger] → só aplicar no critério estrito `log` + própria classe; manter exceções explícitas.
- [`@Getter`/`@Setter` gerar API nova ou sobrepor método com lógica] → anotação por campo quando necessário; manter métodos manuais com validação/override; testes de view/segurança.
- [`@RequiredArgsConstructor` mudar ordem/assinatura ou remover validação] → conferir ordem de campos vs parâmetros e ausência de `super(...)`/validação; manter construtores manuais nos demais casos.
- [`JwtToken.toString` vazar token] → manter `toString` manual e adicionar/executar teste de segurança se existente.
- [Falha de compilação por Lombok/MapStruct ou conflito de getter com interface] → módulo compilado/testado após cada lote; se falhar, isolar arquivo e manter boilerplate até correção.

## Migration Plan

1. Registrar aprovação humana do blast radius `HARD` e baseline no estado da change.
2. Confirmar arquivos/estado das changes ativas concorrentes e congelar a lista de exclusões.
3. Aplicar `@Slf4j` nos 77 arquivos sem Lombok e depois nos 60 que já usam Lombok.
4. Aplicar `@Getter`/`@Setter` nos 14 arquivos de acessores (4 view, 4 eventos, 6 value/LGPD/segurança/llm).
5. Aplicar `@RequiredArgsConstructor` em lotes por módulo: view 18; security 18; service 10; communication/flyway 10; llm/quartz/rest 18.
6. Auditar guardrails e executar compilação/testes dos módulos; executar `./mvnw -q test` completo no reactor.
7. Registrar evidências nas tasks; somente após aprovação do usuário considerar arquivamento.

## Rastreabilidade AIUP

- UC: `docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md`
- RN: `docs/business-rules/RN-LOMBOK-001.md`
- TC: `docs/test_cases/TC-LOMBOK-001.md`
- ADRs: `ADR-020`, `ADR-021`, `ADR-023`

## Open Questions

- Nenhuma bloqueante. O aproveitamento dos ~74 candidatos restantes de acessores simples pode ser avaliado em mudança posterior.
