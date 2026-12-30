# Spec: Redução de boilerplate com Lombok no ia-core

## Contexto

Refatoração interna (`skip_specs: true`) com rastreabilidade AIUP em `UC-118`, `RN-LOMBOK-001` e `TC-LOMBOK-001`. O padrão de uso de Lombok vem de `ADR-021`, `ADR-020` e `ADR-023`; o build já possui Lombok `1.18.48` configurado no `pom.xml` raiz e `lombok.addLombokGeneratedAnnotation = true` em `lombok.config`.

## Requisitos de Construção

### R-LOMBOK-01 — Logging uniforme com `@Slf4j` somente em casos equivalentes

Os 137 arquivos do lote seguro MUST substituir a declaração manual `static final Logger log = LoggerFactory.getLogger(<Classe>.class)` por `@Slf4j`, preservando nome e categoria efetivos do logger. Casos com categoria divergente, variável diferente de `log`, declaração não `static final`, múltiplas declarações ou logger inline MUST permanecer inalterados.

#### Scenario: Lote de logging convertido
- **GIVEN** os arquivos com declaração única `static final Logger log = LoggerFactory.getLogger(<PrópriaClasse>.class)`
- **WHEN** os 77 arquivos sem Lombok e os 60 que já usam Lombok são migrados
- **THEN** cada um declara `@Slf4j` e não mantém `LoggerFactory.getLogger` manual
- **AND** o logger gerado mantém o nome da própria classe

#### Scenario: Exceções de logging preservadas
- **GIVEN** `NullResilienceContextPropagator`, `AbstractJob`, `FieldType`, serviços com logger não `static final` e `JwtTokenExpirationJob`
- **WHEN** o diff é auditado
- **THEN** esses arquivos permanecem inalterados no lote de logging automático

### R-LOMBOK-02 — Acessores simples com `@Getter`/`@Setter` seletivos

As 14 classes selecionadas MUST usar `@Getter` (e `@Setter` somente quando os setters forem atribuição direta) sem remover validação/normalização, setters fluentes, `Objects.requireNonNull`, overrides de interface, construtores com `super(source)`, `equals`/`hashCode`/`toString` personalizados ou redação de dados sensíveis.

#### Scenario: APIs e comportamentos preservados
- **GIVEN** `IaCoreViewThemeProperties`, `ServiceExecutionContext`, `JwtToken`, eventos `Token*Event`/`BaseServiceEvent` e `ConstrucaoPageViewModel`
- **WHEN** a refatoração de acessores é aplicada
- **THEN** `setTheme` continua validando/normalizando, os setters fluentes e `isUpdate` continuam funcionando, `JwtToken.toString` continua sem expor o token completo, os eventos mantêm `toString`, e `ConstrucaoPageViewModel` mantém `requireNonNull` e `readOnly`

### R-LOMBOK-03 — Construtores puros com `@RequiredArgsConstructor`

As 74 classes top-level do lote seguro (mais `TransferRecord` e `SubjectData` aninhadas) MUST usar `@RequiredArgsConstructor` com parâmetros, ordem e visibilidade idênticos ao construtor manual anterior. Classes com `super(...)` com argumentos, validação, `Objects.requireNonNull`, múltiplos construtores ou lógica MUST manter construtor manual.

#### Scenario: Injeção equivalente
- **GIVEN** uma classe do lote com único construtor público atribuindo todos os campos `private final` na ordem de declaração
- **WHEN** o construtor é removido e `@RequiredArgsConstructor` é adicionado
- **THEN** o código consumidor compila sem alteração e os testes de injeção passam
- **AND** nenhuma validação/side effect é perdido

### R-LOMBOK-04 — Guardrails, exclusões e validação sem regressão

As 34 entidades/mapped superclasses JPA, `TSID`, `TSIDConfig`, `JwtTokenServiceConfig`, `PageViewModelConfig`, classes `*ViewModelConfig`/`*PageViewModelConfig`, builders manuais, tipos sensíveis de igualdade/formatação e arquivos de changes ativas MUST permanecer fora do escopo. Nenhuma entidade JPA MUST receber `@Data`; nenhuma assinatura pública/contrato REST pode mudar; compilação e testes dos módulos afetados e do reactor MUST passar.

#### Scenario: Guardrails verificados
- **GIVEN** o diff completo da change
- **WHEN** entidades JPA, builders, tipos sensíveis e arquivos de changes ativas são auditados
- **THEN** nenhuma exclusão foi alterada indevidamente e nenhum `@Data` foi adicionado a entidade JPA
- **AND** `./mvnw -q test` do reactor termina sem regressão
