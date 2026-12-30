# TC-LOMBOK-001

## Identificador
TC-LOMBOK-001

## Título
Redução de boilerplate com Lombok e preservação de comportamento

## CDU Relacionado
UC-118 - Redução de Boilerplate com Lombok

## RN Relacionada
RN-LOMBOK-001 - Aplicação seletiva e segura de Lombok para redução de boilerplate

## Descrição
Verificar que os lotes seguros de `@Slf4j`, `@Getter`/`@Setter` e `@RequiredArgsConstructor` reduziram o boilerplate conforme o inventário da change `reduce-boilerplate-with-lombok`, preservando APIs, validação, comportamento, formato de eventos/logs sensíveis, entidades JPA e exclusões, com compilação e testes sem regressão.

## Pré-condições
- Blast radius `HARD` aprovado humanamente e registrado em `state.json`
- Baseline reproduzível: 1.285 fontes Java em `src/main/java`, 319 com Lombok, 34/34 entidades JPA com Lombok, 137 declarações seguras de logger, 75 construtores puros de campos finais e 88 arquivos com acessores simples sem Lombok
- Mudanças ativas concorrentes coordenadas antes de editar arquivos compartilhados
- Maven Wrapper `./mvnw` disponível na raiz do reactor `ia-core` e Lombok `1.18.48` configurado

## Dados de Teste
- Inventário de logging: 77 arquivos sem Lombok + 60 arquivos com Lombok, com `static final Logger log = LoggerFactory.getLogger(<Classe>.class)`
- Casos especiais de logging: `NullResilienceContextPropagator` (categoria `SecurityContextPropagator`), `AbstractJob` (categoria `MeuJob`), `FieldType` (variável `logger`), serviços com logger não `static final` e `JwtTokenExpirationJob` (logger inline)
- Classes de acessores: `FieldMetadata`, `HelpMetadata`, `SearchRequestViewModel`, `IaCoreViewThemeProperties`, `TokenIssuedEvent`, `TokenRotatedEvent`, `TokenRevokedEvent`, `BaseServiceEvent`, `JwtCacheProperties`, `ServiceExecutionContext`, `JwtToken`, `LgpdTransferService.TransferRecord`, `SubjectDataProvider.SubjectData`, `ConstrucaoPageViewModel`
- Construtores puros por módulo: `ia-core-view` (18, exceto `PageViewModelConfig`), security service/view (18), service/service-model (10), communication/flyway (10), llm/quartz/rest (18)
- Exclusões: 34 entidades JPA, `TSID`, `TSIDConfig`, `JwtTokenServiceConfig`, `PageViewModelConfig`, `*ViewModelConfig`/`*PageViewModelConfig`, builders manuais e arquivos de changes ativas
- Testes existentes dos módulos: JUnit/AssertJ/Mockito, testes de serviços, REST, views e segurança

## Cenários de Teste

### Cenário - Logging migrado para @Slf4j sem alterar categoria
**Dado** os 137 arquivos do lote seguro de logger
**Quando** eles são inspecionados e compilados
**Então** cada classe declara `@Slf4j` e não mantém a declaração manual `LoggerFactory.getLogger`
**E** o nome efetivo do logger (`log`) continua correspondendo à própria classe, e os arquivos da lista de exceções permanecem inalterados

### Cenário - Acessores simples substituídos preservando validação e semântica
**Dado** as 14 classes do lote de acessores
**Quando** getters/setters e compilação/testes são verificados
**Então** `FieldMetadata` e `HelpMetadata` usam `@Getter`/`@Setter`
**E** `IaCoreViewThemeProperties.setTheme` mantém validação e normalização; `SearchRequestViewModel` não expõe setters novos indevidos; os eventos mantêm construtores e `toString`; `JwtToken.toString` continua sem expor o token completo; `ServiceExecutionContext` mantém setters fluentes e `isUpdate`; `ConstrucaoPageViewModel` mantém `requireNonNull` e overrides de `readOnly`

### Cenário - Construtores puros migrados para @RequiredArgsConstructor
**Dado** os 74 construtores seguros por módulo
**Quando** as classes são compiladas e os testes de serviços/controllers/adapters/views são executados
**Então** cada classe declara `@RequiredArgsConstructor` equivalente ao construtor anterior, com mesmos parâmetros, ordem e visibilidade
**E** classes com `super(...)` com argumentos, validação, `Objects.requireNonNull`, múltiplos construtores ou lógica permanecem com construtor manual

### Cenário - Guardrails e exclusões preservados
**Dado** o diff do change `reduce-boilerplate-with-lombok`
**Quando** entidades JPA, builders manuais, tipos sensíveis e arquivos de changes ativas são auditados
**Então** as 34 entidades/mapped superclasses permanecem sem alteração e sem `@Data`
**E** `TSID`, `TSIDConfig`, `JwtTokenServiceConfig`, `PageViewModelConfig`, classes `*ViewModelConfig`/`*PageViewModelConfig`, `TokenValidationResult` e os arquivos de logging excetuados permanecem intocados ou sem alteração indevida
**E** nenhuma assinatura pública, contrato REST ou anotação `@ToString`/`@EqualsAndHashCode` sensível é adicionada

### Cenário - Suítes de teste sem regressão
**Dado** os módulos afetados e o reactor `ia-core`
**Quando** a compilação/testes por módulo e ao final `./mvnw -q test` são executados
**Então** o build fica verde sem regressão nos testes existentes e sem erros de geração Lombok/MapStruct

## Validações Esperadas
- [ ] 137 arquivos do lote de logging usam `@Slf4j` sem `LoggerFactory.getLogger` manual (RN-LOMBOK-001)
- [ ] Exceções de logging preservadas e categorias divergentes não alteradas (RN-LOMBOK-001)
- [ ] 14 classes de acessores migradas com anotações seletivas e sem remover validação/efeitos/redação (RN-LOMBOK-001)
- [ ] 74 construtores puros usam `@RequiredArgsConstructor` com assinatura/ordem preservadas (RN-LOMBOK-001)
- [ ] Classes aninhadas `TransferRecord`/`SubjectData` preservam construtor público com `@RequiredArgsConstructor` (RN-LOMBOK-001)
- [ ] 34 entidades JPA intocadas e sem `@Data` (RN-LOMBOK-001)
- [ ] Exclusões e arquivos de changes ativas preservados (RN-LOMBOK-001)
- [ ] Compilação e testes dos módulos afetados passam; `./mvnw -q test` do reactor passa (RN-LOMBOK-001)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-118** e valida a regra de negócio **RN-LOMBOK-001**.

## Nível de confiança
🟢 CONFIRMED (inventário e exclusões verificados no repositório em 2026-12-30)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-communication-rest, ia-core-communication-service, ia-core-communication-service-model, ia-core-communication-view, ia-core-flyway-service, ia-core-flyway-service-model, ia-core-flyway-view, ia-core-llm-model, ia-core-llm-service, ia-core-llm-view, ia-core-model, ia-core-nlp, ia-core-quartz-model, ia-core-quartz-service, ia-core-quartz-view, ia-core-resilience4j, ia-core-rest, ia-core-security-model, ia-core-security-service, ia-core-security-view, ia-core-service, ia-core-service-model, ia-core-view e ia-core-harness |
| Linked OpenSpec change | reduce-boilerplate-with-lombok |
