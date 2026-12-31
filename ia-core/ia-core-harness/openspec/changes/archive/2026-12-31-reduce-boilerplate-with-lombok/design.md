# Design

## Context

A exploração read-only do reactor `ia-core` em 2026-12-31 (excluindo `target/`, `target.old/`, `node_modules/`, `.git/`, `generated/` e `ia-core-harness/`) atualizou o baseline de Lombok:

- **1.288** arquivos Java em `src/main/java`; **319** importam Lombok e **969** não.
- Uso Lombok já existente por arquivo: `@Getter` 183, `@Setter` 60, `@Data` 75, `@Builder` 41, `@SuperBuilder` 89, `@NoArgsConstructor` 114, `@AllArgsConstructor` 113, `@RequiredArgsConstructor` 58, `@EqualsAndHashCode` 62, `@ToString` 16, `@Slf4j` 12.
- **34/34** entidades/mapped superclasses JPA já usam alguma anotação Lombok.
- O `pom.xml` raiz fixa `lombok.version=1.18.48` e `mapstruct-lombok.version=0.2.0` com annotation processors configurados; `lombok.config` contém apenas `lombok.addLombokGeneratedAnnotation = true` (não há `lombok.copyableAnnotations`).
- ADRs aceitos: `ADR-021` (Lombok para boilerplate; `@Data` restrito a DTOs), `ADR-020` (`@SuperBuilder` em entidades JPA), `ADR-023` (Builder com Lombok).
- Documentação oficial do Lombok consultada para validar as decisões: `@Slf4j` (estável; gera `private static final Logger log = LoggerFactory.getLogger(Classe.class)`), `@Getter`/`@Setter` (estáveis; podem ser aplicados por classe ou por campo), `@RequiredArgsConstructor`/`@AllArgsConstructor`/`@NoArgsConstructor` (estáveis; ordem de declaração, campos `static` ignorados; `@RequiredArgsConstructor` usa campos `final`/`@NonNull`), `@Data` (atalho com `@RequiredArgsConstructor`, `@Getter`, `@Setter`, `@EqualsAndHashCode`, `@ToString`) e `@UtilityClass`/`@Accessors`/`@FieldDefaults` (experimentais).

### Varredura qualitativa

1. **Loggers manuais**: 148 arquivos com `LoggerFactory.getLogger` após remoção de comentários. Exigindo declaração única `static final Logger log = LoggerFactory.getLogger(<PrópriaClasse>.class)`, restam **141 arquivos seguros** (80 sem Lombok, 61 já com Lombok). **7 são inseguros** e **8 arquivos seguros colidem com changes ativas**, reduzindo o lote inicial para **133** (77 sem Lombok + 56 com Lombok). `NullResilienceContextPropagator` usa `LoggerFactory.getLogger(NullResilienceContextPropagator.class)` e é seguro; `AbstractJob` contém `LoggerFactory.getLogger(MeuJob.class)` apenas em um exemplo de Javadoc, não em código executável, portanto não é candidato nem exclusão real.
2. **Acessores simples**: 138 arquivos sem Lombok com pelo menos um getter/setter de atribuição/retorno direto (251 getters, 32 setters). Muitos são adapters, regras ou exceções com apenas 1 acessor/override; 14 classes de alto valor foram selecionadas para `@Getter`/`@Setter` seletivos. Os 124 arquivos restantes ficam para revisão posterior.
3. **Construtores puros**: 102 classes top-level com um único construtor público que apenas atribui `this.campo = campo` para todos os campos `private final` na ordem dos parâmetros, sem `super(...)` com argumentos. Excluindo 9 arquivos em changes ativas e `TSID`, restam **92 classes** (72 sem Lombok + 20 já Lombok). Casos aninhados: 8 no total, 7 no escopo (2 já tratados no lote de acessores: `TransferRecord`, `SubjectData`; 5 novos) e `AbstractBaseService.AbstractBaseServiceConfig` excluído porque a change `ia-core-serviceconfig-superbuilder-factory` remove essa classe aninhada. Ainda foram encontrados 2 construtores all-args puros (`OwlTool`, `AbstractJasperReport`) e 6 construtores públicos vazios sem Lombok.
4. **Classes utilitárias**: 69 classes com construtor privado vazio e nenhum campo de instância (tradutores, constantes e utilitários estáticos). `@UtilityClass` é experimental e não será aplicado nesta change; os construtores privados explícitos permanecem.
5. **Igualdade/formatação/builders/dívidas JPA**: 9 arquivos com `equals`/`hashCode`/`toString` manuais; 2 builders manuais (`TSID`, `TSIDConfig`). Das 34 entidades/mapped superclasses JPA, 3 usam `@Data` (`ContatoMensagem`, `GrupoContato`, `ModeloMensagem`) e 2 usam `@Builder` sem `@SuperBuilder` (`Recorrencia`, `ExclusaoRecorrencia`); são dívidas existentes, não alteradas nesta change.

## Goals / Non-Goals

**Goals:**
- Reduzir boilerplate com `@Slf4j`, `@Getter`/`@Setter`, `@RequiredArgsConstructor`, `@AllArgsConstructor` e `@NoArgsConstructor` em lotes semanticamente equivalentes.
- Preservar 100% de APIs públicas, assinaturas, visibilidade de construtores, comportamento, validação, segurança e formato de logs/eventos.
- Manter rastreabilidade reproduzível do inventário, exclusões explícitas e arquivos adiados por coordenação.
- Deixar a base de código alinhada aos ADRs 020/021/023 sem tocar entidades JPA já migradas nem introduzir anotações experimentais.

**Non-Goals:**
- Aplicar `@Data` em entidades JPA ou DTOs de forma indiscriminada.
- Corrigir as dívidas JPA existentes (`@Data` em 3 entidades, `@Builder` em 2 tipos) nesta change.
- Converter builders manuais, `TSID`, `TSIDConfig`, `JwtTokenServiceConfig` ou classes de configuração `*ViewModelConfig`/`*PageViewModelConfig` (exceto `PageViewModelConfig`, que é construtor puro e não é alterado pela change de serviceconfig).
- Usar `@UtilityClass`, `@Accessors` ou `@FieldDefaults` (experimentais) ou substituir construtores privados explícitos das 69 classes utilitárias.
- Substituir `equals`/`hashCode`/`toString` de tipos sensíveis ou com formato próprio.
- Reformatar arquivos inteiros, renomear classes, alterar contratos REST/banco, editar ADRs, `lombok.config` ou dependências.
- Editar as changes ativas concorrentes ou seus arquivos em andamento sem coordenação.

## Decisões

1. **Lotes separados para `@Slf4j`.**
   - *Decisão:* dois lotes no escopo inicial (77 arquivos sem Lombok e 56 que já usam Lombok), aplicando apenas em classes com declaração única `static final Logger log = LoggerFactory.getLogger(PrópriaClasse.class)`. Os 8 arquivos seguros em sobreposição com changes ativas ficam adiados para T-021.
   - *Rationale:* `@Slf4j` gera o campo `log` no nome da própria classe; arquivos com categoria divergente ou variável `logger` exigiriam mudar semântica ou referências. Separar arquivos que já importam Lombok reduz risco de import/ordem; adiar os arquivos em edição evita conflitos com changes concorrentes.

2. **Exclusões de logging explícitas (7 arquivos).**
   - *Decisão:* não alterar `FieldType` (variável `logger`, múltiplas referências), `JwtTokenExpirationJob` (logger inline sem declaração), `AuthenticationDetails` (logger inline no `catch`), `HasErrorHandle` (campo `LOG` em interface), `BaseSecuredService`, `FindSecuredBaseService` e `ListSecuredBaseService` (loggers em interfaces, fora do critério de classe).
   - *Rationale:* cada caso altera nome/categoria/estrutura do logger; `@Slf4j` é voltado a classes e o critério de declaração única não se aplica a interfaces/campos de interface ou loggers inline. `NullResilienceContextPropagator` foi movido para o lote seguro; `AbstractJob` não contém logger real (apenas Javadoc).

3. **Acessores por campo quando houver risco de expandir API ou remover lógica.**
   - *Decisão:* usar `@Getter` de classe apenas quando todos os campos têm getter simples equivalente. Usar anotação de campo quando a classe tiver campos sem acessor público ou métodos customizados.
   - *Rationale:* `@Getter`/`@Setter` de classe podem gerar métodos para campos que hoje não são expostos. Exemplos: `SearchRequestViewModel` recebe `@Setter` só em `readOnly`/`model` (não gerar `setObjectType`/`setFiltersViewModel`); `IaCoreViewThemeProperties` mantém `setTheme` manual com validação e recebe `@Setter` só em `darkMode`; `ConstrucaoPageViewModel` recebe `@Getter` só em `jobId`/`status`/`ultimoResultado` (não gerar `getManager`).

4. **`@RequiredArgsConstructor` somente para construtores de atribuição pura.**
   - *Decisão:* aplicar nas 92 classes top-level (72 sem Lombok + 20 que já usam Lombok) cujo único construtor público apenas atribui todos os campos `private final` na mesma ordem de declaração, sem `super(...)` com argumentos e sem validação/efeito colateral. Também nos 7 construtores aninhados no escopo. `PageViewModelConfig` entra no lote (construtor `PageViewModelConfig(DefaultBaseManager<D> service)` atribui apenas o campo final `service`).
   - *Rationale:* a documentação oficial confirma que `@RequiredArgsConstructor` gera o construtor com campos `final`/`@NonNull` na ordem de declaração; qualquer divergência de ordem, `super` com argumento, `Objects.requireNonNull` ou lógica exigiria construtor manual. `PageViewModelConfig` não é editado por `ia-core-serviceconfig-superbuilder-factory` (a T-091 daquela change confirma que as 54 classes `*ViewModelConfig`/`*PageViewModelConfig` permanecem intocadas). `JwtTokenValidationService` tem `@Qualifier("jwtTokenRecordCache")` em parâmetro do construtor manual: `lombok.config` não configura `lombok.copyableAnnotations` e as anotações copiáveis padrão do Lombok não incluem `@Qualifier` do Spring, então o construtor deve permanecer manual (além de o arquivo estar em change ativa).

5. **Construtores all-args e no-args com escopo limitado.**
   - *Decisão:* aplicar `@AllArgsConstructor` em `OwlTool` (já com `@Data` e `@NoArgsConstructor`) e `AbstractJasperReport` (abstrata, com `@Getter` nos campos `data`/`title`), preservando a ordem e a assinatura dos construtores existentes. Aplicar `@NoArgsConstructor` nos 6 construtores públicos vazios sem Lombok (`LibRecurOccurrenceCalculator`, `JwtUserProvider`, `ConfirmDialogViewFactory`, `ExceptionDialogViewFactory`, `FrameDialogViewFactory`, `InformationDialogViewFactory`); `FilterRequestViewModel` já usa Lombok e não entra. Nenhuma dessas 6 classes possui campo `final` não inicializado.
   - *Rationale:* `@AllArgsConstructor` gera construtor com todos os campos na ordem de declaração; `@NoArgsConstructor` gera o construtor público vazio equivalente, desde que não existam campos `final` sem inicialização (a documentação oficial alerta para falha de compilação nesse caso). Os construtores atuais são atribuições puras/vazias, sem validação ou efeitos colaterais.

6. **Classes utilitárias e anotações experimentais fora de escopo.**
   - *Decisão:* não aplicar `@UtilityClass` nas 69 classes com construtor privado vazio e sem campos de instância; manter os construtores privados explícitos. Não usar `@Accessors`, `@FieldDefaults`, `@SneakyThrows`, `@Cleanup`, `@Synchronized`, `@With` ou `@Locked` nesta change.
   - *Rationale:* a documentação oficial marca `@UtilityClass` como experimental; a anotação altera a classe para `final`, transforma membros em `static` e tem ressalvas de static import/comportamento do `javac`. A mudança mecânica de construtores privados não compensa o risco arquitetural agora.

7. **Preservar semântica sensível e formatos manuais.**
   - *Decisão:* não usar `@ToString`/`@EqualsAndHashCode` em `JwtToken`, `TokenValidationResult`, eventos, `ValidationError` ou exceções; em `JwtToken`, apenas `@Getter` nos três campos simples, mantendo `equals`/`hashCode` e `toString` com redação do token. Eventos `Token*Event` e `BaseServiceEvent` recebem apenas `@Getter`, mantendo construtores com `super(source)` e `toString` com formato `Classe[...]`.
   - *Rationale:* `JwtToken.toString` não expõe o token completo (privacidade/segurança); eventos podem ser consumidos em logs/testes com formato atual; `TokenValidationResult` combina resultados e usa `Optional` em getter, fora do padrão Lombok.

8. **Entidades JPA, builders manuais e dívidas existentes fora de escopo.**
   - *Decisão:* não alterar as 34 entidades/mapped superclasses já Lombok; não converter `TSID` (licença MIT e builder com semântica própria) nem `TSIDConfig` (builder resolve system properties/defaults). Auditar e manter intocadas as dívidas conhecidas: `@Data` em `ContatoMensagem`, `GrupoContato` e `ModeloMensagem` (contraria `ADR-021`, que restringe `@Data` a DTOs) e `@Builder` sem `@SuperBuilder` em `Recorrencia` e `ExclusaoRecorrencia` (contraria `ADR-020`). Registrar essas dívidas como candidatas a change futura, sem corrigi-las aqui.
   - *Rationale:* `ADR-020` já está atendido na maioria; `@Data`/`@Builder` indiscriminados em entidades são proibidos ou arriscados e a correção de dívida JPA merece change própria com testes de persistência/migração.

9. **Coordenação com changes ativas e reavaliação dos adiados.**
   - *Decisão:* confirmar no início e antes de cada lote os arquivos em andamento das changes ativas `standardize-transaction-annotations`, `ia-core-serviceconfig-superbuilder-factory`, `ia-core-logoperation-digital-signature`, `dl-business-rules-validation`, `owl-long-methods-refactor`, `owl-audit-lgpdaudit`, `owl-audit-logoperation`, `owl-consistency-reasoning`, `ia-core-bi-module`, `ia-core-tab-policy` e `ia-core-ontology-*`. Excluir dos lotes iniciais os 8 arquivos de logging e 9 de construtores em sobreposição direta, além do aninhado `AbstractBaseService.AbstractBaseServiceConfig`; reavaliar em T-021 quando as changes concorrentes estiverem estáveis/encerradas. `refactor-token-management-controller` e `fix-corrupted-unicode-characters` já foram arquivadas em `openspec/changes/archive/2026-12-30-*` e não são mais concorrentes ativas.
   - *Rationale:* evita conflitos com trabalho em andamento e preserva histórico/rastreabilidade; a reavaliação posterior permite converter os adiados sem bloquear o lote seguro inicial.

## Inventário do escopo inicial

### `@Slf4j` — 133 arquivos seguros (77 sem Lombok + 56 com Lombok)

Distribuição por módulo (sem Lombok + com Lombok):
- `ia-core-communication-rest`: 4 + 0
- `ia-core-communication-service`: 14 + 10
- `ia-core-flyway-service`: 1 + 3
- `ia-core-flyway-view`: 2 + 1
- `ia-core-llm-model`: 0 + 1
- `ia-core-llm-service`: 3 + 4
- `ia-core-llm-view`: 8 + 0
- `ia-core-model`: 1 + 0
- `ia-core-nlp`: 0 + 1
- `ia-core-quartz-service`: 6 + 13
- `ia-core-quartz-service-model`: 1 + 0
- `ia-core-resilience4j`: 11 + 5
- `ia-core-rest`: 2 + 1
- `ia-core-security-service`: 3 + 7
- `ia-core-security-view`: 6 + 2
- `ia-core-service`: 1 + 3
- `ia-core-service-model`: 0 + 1
- `ia-core-view`: 14 + 4

Critério reproduzível: arquivo em `src/main/java` com exatamente uma declaração `static final` de `Logger log = LoggerFactory.getLogger(<NomeDaClasse>.class)`, sem segunda declaração de logger; excluir os 7 casos inseguros e os 8 arquivos adiados.

**Exclusões de logging (7):** `FieldType`, `JwtTokenExpirationJob`, `AuthenticationDetails`, `HasErrorHandle`, `BaseSecuredService`, `FindSecuredBaseService`, `ListSecuredBaseService`.

**Adiados por sobreposição ativa (8):** `AbstractFlywayExecutionService` (standardize-transaction-annotations), `DefaultOwlService` (owl-long-methods-refactor), `AbstractSecuredBaseService` e `CrudSecuredBaseService` (ia-core-serviceconfig-superbuilder-factory), `CoreSecurityServiceConfiguration` (serviceconfig/dl-business-rules-validation/owl-audit), `UserService` (ia-core-logoperation-digital-signature), `AbstractBaseService` (serviceconfig), `AttachmentService` (standardize-transaction-annotations).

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

### `@RequiredArgsConstructor` — 92 classes top-level + 7 aninhadas

Distribuição das 72 classes **sem Lombok** por módulo:
- `ia-core-view`: 18 (inclui `PageViewModelConfig`; exclui `MainLayoutViewModel`/`AbstractBaseManager`, já Lombok)
- `ia-core-security-service`: 5; `ia-core-security-view`: 9
- `ia-core-service`: 9; `ia-core-service-model`: 1
- `ia-core-communication-service`: 5; `ia-core-communication-view`: 4; `ia-core-flyway-service`: 2; `ia-core-flyway-view`: 1
- `ia-core-llm-service`: 3; `ia-core-llm-view`: 8; `ia-core-quartz-model`: 1; `ia-core-quartz-service`: 2; `ia-core-quartz-view`: 2; `ia-core-rest`: 2

Distribuição das 20 classes **já Lombok** (recebem `@RequiredArgsConstructor` ao lado das anotações existentes, principalmente `@Getter`):
- `ia-core-llm-service`: 8 (`AgenteBaseUrlValidaAcpRule`, `AgenteChaveApiNaoExpostaRule`, `AgenteChaveApiObrigatoriaAcpRule`, `AgenteEndpointAcpObrigatorioRule`, `AgenteIdentificadorUnicoRule`, `AgenteProviderApiTypeJuntosAcpRule`, `AgenteTimeoutRetryAcpConfiguradoRule`, `AgenteTituloObrigatorioRule`)
- `ia-core-quartz-service`: 5 (`SchedulerJobClassValidoRule`, `SchedulerParamKeyPatternRule`, `SchedulerParamReservedKeyRule`, `SchedulerParamValueLengthRule`, `SchedulerPeriodicidadeValidaRule`)
- `ia-core-security-service`: 4 (`SessaoExpiradaRN001`, `UserCodeUnicoRN001`, `UsuarioAtivoRN002`, `SenhaMinimaCaracteresRN003`)
- `ia-core-view`: 2 (`MainLayoutViewModel`, `AbstractBaseManager`)
- `ia-core-communication-service`: 1 (`GrupoContatoNomeObrigatorioRule`)

**Exclusões de construtores top-level:** 9 arquivos em changes ativas (`AbstractFlywayExecutionService`, `JwtTokenRegistryService`, `JwtTokenRevocationService`, `JwtTokenValidationService`, `LgpdAccessService`, `LgpdConsentService`, `LgpdErasureService`, `LgpdRetentionScheduler`, `RevocationPropagationService`), `TSID` (semântica/licença própria) e, entre os aninhados, `AbstractBaseService.AbstractBaseServiceConfig` (removido por `ia-core-serviceconfig-superbuilder-factory` T-015). `JwtTokenValidationService` permanece manual mesmo após a change ativa por causa de `@Qualifier("jwtTokenRecordCache")`.

**Construtores puros aninhados no escopo (7):** `PrefixedMigrationResolver.PrefixedResolvedMigration` (público), `LgpdTransferService.TransferRecord` (público, tratado em T-007), `LgpdMaskingTypeAdapterFactory.LgpdMaskingTypeAdapter` (privado, preservar `access = AccessLevel.PRIVATE`), `SubjectDataProvider.SubjectData` (público, tratado em T-007), `IaTabSheet.LazyContent` (privado, preservar `access = AccessLevel.PRIVATE`), `ViewAccessibilityValidator.ValidationResult` (público), `ViewI18nValidator.HardcodedString` (público).

**Construtores all-args (2):** `OwlTool` (`ia-core-llm-service`) e `AbstractJasperReport` (`ia-core-report`).

**Construtores públicos vazios sem Lombok (6):** `LibRecurOccurrenceCalculator` (`ia-core-quartz-service-model`), `JwtUserProvider` (`ia-core-security-view`), `ConfirmDialogViewFactory`, `ExceptionDialogViewFactory`, `FrameDialogViewFactory`, `InformationDialogViewFactory` (`ia-core-view`).

Critério reproduzível: classe top-level com exatamente um construtor público cujo corpo apenas atribui todos os campos `private final` na ordem dos parâmetros; para all-args, construtor que atribui todos os campos de instância na ordem; para no-args, construtor público vazio em classe sem `final` não inicializado.

### Classes utilitárias avaliadas (69, sem `@UtilityClass`)

Construtor privado vazio e nenhum campo de instância; exemplos: `*Translator` de `communication-service-model`, `llm-service-model`, `quartz-service-model`, `security-service-model` e `service-model`, `*PropertiesConstants`, `JsonUtil`, `ThreadUtils`, `TSIDCodec`, `ViewSizeTokens`, `Md3SchemeFactory`. Mantêm construtor privado explícito; `@UtilityClass` experimental fica fora do escopo.

### Exclusões explícitas

- 34 entidades/mapped superclasses JPA (`@Entity`/`@MappedSuperclass`/`@Embeddable`) — todas já Lombok; proibido `@Data`. Dívidas a auditar sem alterar: `@Data` em `ContatoMensagem`, `GrupoContato`, `ModeloMensagem`; `@Builder` sem `@SuperBuilder` em `Recorrencia`, `ExclusaoRecorrencia`.
- `TSID.java`, `TSIDConfig.java` — licença e builders manuais com semântica própria.
- `JwtTokenServiceConfig.java` e classes `*ViewModelConfig`/`*PageViewModelConfig` — sobreposição/contrato com `ia-core-serviceconfig-superbuilder-factory`; exceção: `PageViewModelConfig` permanece no lote de construtores porque a change T-091 a mantém intocada e o construtor é puro.
- Arquivos modificados/criados por `standardize-transaction-annotations` e demais changes ativas listadas na Decisão 9; os arquivos em sobreposição direta (8 de logging e 9 de construtores) ficam adiados para T-021. `refactor-token-management-controller` e `fix-corrupted-unicode-characters` estão arquivadas e não são mais exclusão ativa.
- `JwtTokenValidationService` para construtor, enquanto `lombok.copyableAnnotations` não incluir `@Qualifier`; `JwtToken` e `TokenValidationResult` para `equals`/`hashCode`/`toString`.
- Eventos `Token*Event`/`BaseServiceEvent` para `toString`.
- `FieldType`, `JwtTokenExpirationJob`, `AuthenticationDetails`, `HasErrorHandle`, `BaseSecuredService`, `FindSecuredBaseService`, `ListSecuredBaseService` para logging automático.
- 69 classes utilitárias para `@UtilityClass`; 124 arquivos com acessores simples não selecionados entram apenas em revisão posterior.
- `@Data`, `@Builder`, `@Accessors`, `@FieldDefaults` não são adicionados nesta change.

## Risks / Trade-offs

- [Conflito com changes ativas] → coordenação e verificação de `git status` antes de cada lote; exclusão temporária dos 8+9 arquivos em sobreposição e reavaliação em T-021.
- [`@Slf4j` alterar categoria/nome do logger] → só aplicar no critério estrito `log` + própria classe; manter as 7 exceções explícitas.
- [`@Getter`/`@Setter` gerar API nova ou sobrepor método com lógica] → anotação por campo quando necessário; manter métodos manuais com validação/override; testes de view/segurança.
- [`@RequiredArgsConstructor` mudar ordem/assinatura, visibilidade ou remover validação] → conferir ordem de campos vs parâmetros, ausência de `super(...)`/validação, e usar `access = AccessLevel.PRIVATE` nos aninhados privados; manter construtores manuais nos demais casos. Não converter `JwtTokenValidationService` sem tratar `@Qualifier` via `lombok.copyableAnnotations` aprovado.
- [`@AllArgsConstructor`/`@NoArgsConstructor` alterar assinatura] → confirmar ordem de campos/inexistência de `final` não inicializado; compilar e testar módulos afectados.
- [`@UtilityClass` experimental] → não aplicar; manter construtores privados explícitos e auditar zero ocorrências.
- [`JwtToken.toString` vazar token] → manter `toString` manual e adicionar/executar teste de segurança se existente.
- [Dívidas JPA `@Data`/`@Builder` fora do escopo] → auditar que as 34 entidades permanecem inalteradas; registrar follow-up para change própria.
- [Falha de compilação por Lombok/MapStruct ou conflito de getter com interface] → módulo compilado/testado após cada lote; se falhar, isolar arquivo e manter boilerplate até correção.
- [Artefatos AIUP/estado desatualizados] → esta atualização é somente de planejamento; sincronizar `UC-118`/`RN-LOMBOK-001`/`TC-LOMBOK-001`/`spec.md`/`state.json` em passo próprio antes da implementação.

## Migration Plan

1. Registrar aprovação humana do blast radius `HARD` e baseline atualizado no estado da change (T-001/T-002).
2. Confirmar arquivos/estado das changes ativas concorrentes e congelar as listas de exclusão/adiamento (T-002).
3. Aplicar `@Slf4j` nos 77 arquivos sem Lombok e depois nos 56 que já usam Lombok (T-003/T-004).
4. Aplicar `@Getter`/`@Setter` nos 14 arquivos de acessores (4 view, 4 eventos, 6 value/LGPD/segurança/llm) (T-005–T-007).
5. Aplicar `@RequiredArgsConstructor` nos 92 top-level por módulo (T-010–T-014) e nas 20 classes já Lombok (T-017) e aninhados restantes (T-018).
6. Aplicar `@AllArgsConstructor` nos 2 casos all-args (T-019) e `@NoArgsConstructor` nos 6 construtores vazios sem Lombok (T-020).
7. Reavaliar os arquivos adiados por sobreposição ativa e registrar conversão ou pendência (T-021).
8. Auditar guardrails/dívidas JPA/experimentais e executar compilação/testes dos módulos; executar `./mvnw -q test` completo no reactor (T-015/T-016).
9. Registrar evidências nas tasks; somente após aprovação do usuário considerar arquivamento.

## Rastreabilidade AIUP

- UC: `docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md`
- RN: `docs/business-rules/RN-LOMBOK-001.md`
- TC: `docs/test_cases/TC-LOMBOK-001.md`
- ADRs: `ADR-020`, `ADR-021`, `ADR-023`

## Open Questions

- Nenhuma bloqueante para os lotes iniciais. Ficam como follow-ups não bloqueantes: (a) avaliar `@UtilityClass` experimental e ampliação dos 124 arquivos com acessores simples em change futura; (b) avaliar `lombok.copyableAnnotations` para `@Qualifier` antes de converter `JwtTokenValidationService`; (c) corrigir em change própria as dívidas JPA `@Data`/`@Builder` encontradas; (d) sincronizar os artefatos AIUP e `state.json` com este baseline atualizado.
