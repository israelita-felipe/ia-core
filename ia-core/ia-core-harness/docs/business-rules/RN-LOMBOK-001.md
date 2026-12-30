# RN-LOMBOK-001

## Visão Geral
A redução de boilerplate com Lombok no `ia-core` MUST ser seletiva e semanticamente equivalente: `@Slf4j` somente em declarações de logger cuja categoria e nome sejam os mesmos da classe; `@Getter`/`@Setter` somente em acessores simples sem lógica; e `@RequiredArgsConstructor` somente em classes com um único construtor de atribuição pura de campos finais, sem `super(...)` com argumentos e sem validação ou efeito colateral. Refatorações MUST preservar APIs, contratos, validação, formato de logs/eventos e dados sensíveis, e NÃO MUST usar `@Data` em entidades JPA, `@ToString`/`@EqualsAndHashCode` em tipos sensíveis nem substituir builders manuais sem equivalência.

## Referência
- **CDU**: UC-118 (Redução de Boilerplate com Lombok)
- **TC**: TC-LOMBOK-001
- **Módulo**: ia-core-communication-rest, ia-core-communication-service, ia-core-communication-service-model, ia-core-communication-view, ia-core-flyway-service, ia-core-flyway-service-model, ia-core-flyway-view, ia-core-llm-model, ia-core-llm-service, ia-core-llm-view, ia-core-model, ia-core-nlp, ia-core-quartz-model, ia-core-quartz-service, ia-core-quartz-view, ia-core-resilience4j, ia-core-rest, ia-core-security-model, ia-core-security-service, ia-core-security-view, ia-core-service, ia-core-service-model, ia-core-view e ia-core-harness
- **Regra**: LOMBOK-001

## Regra

### LOMBOK-001 - Aplicação seletiva e segura de Lombok para redução de boilerplate
- **Nome**: Redução de boilerplate com Lombok sem alteração de comportamento
- **Descrição**: Os arquivos do lote seguro de logging MUST usar `@Slf4j` para substituir a declaração `static final Logger log = LoggerFactory.getLogger(<Classe>.class)` e MUST preservar o nome/categoria efetivos do logger. As classes de acessores selecionadas MUST usar `@Getter` (e `@Setter` somente quando os setters forem atribuição direta de campo), preservando métodos existentes com validação, normalização, efeitos colaterais, setters fluentes, `equals`/`hashCode`/`toString` personalizados e redação de dados sensíveis. Os construtores de atribuição pura de campos finais MUST usar `@RequiredArgsConstructor` somente quando houver um único construtor público, a ordem dos parâmetros coincidir com a ordem dos campos, não houver chamada `super(...)` com argumentos nem validação/efeito colateral. É proibido aplicar `@Data` em entidades JPA, alterar as 34 entidades/mapped superclasses já Lombok, converter `TSID`/`TSIDConfig`, usar `@ToString`/`@EqualsAndHashCode` em `JwtToken`/`TokenValidationResult`/eventos com formato próprio, ou editar arquivos de changes ativas sem coordenação. Listas explícitas de exclusão do change `reduce-boilerplate-with-lombok` MUST permanecer intocadas e a compilação/testes dos módulos afetados MUST passar sem regressão.
- **Severidade**: ALTA
- **Referência CDU**: UC-118

## Critérios
- O lote seguro de `@Slf4j` tem 137 arquivos (77 sem import Lombok e 60 que já usam Lombok), todos com `log` da própria classe e declaração única; `NullResilienceContextPropagator`, `AbstractJob`, `FieldType`, os três serviços `*SecuredBaseService`/`BaseSecuredService` com logger não `static final` e `JwtTokenExpirationJob` (logger inline) não são alterados sem revisão explícita
- Nenhum arquivo do lote de logging mantém `LoggerFactory.getLogger` manual e o logger gerado mantém o nome da classe
- As classes `FieldMetadata`, `HelpMetadata`, `SearchRequestViewModel` e `IaCoreViewThemeProperties` usam `@Getter` e `@Setter` seletivos; `IaCoreViewThemeProperties.setTheme` mantém validação/normalização e `SearchRequestViewModel` não ganha setters públicos novos para `filtersViewModel`/`objectType`
- `TokenIssuedEvent`, `TokenRotatedEvent`, `TokenRevokedEvent` e `BaseServiceEvent` usam `@Getter` sem alterar construtores nem o texto/formato de `toString`
- `JwtCacheProperties`, `ServiceExecutionContext`, `JwtToken`, `LgpdTransferService.TransferRecord`, `SubjectDataProvider.SubjectData` e `ConstrucaoPageViewModel` usam apenas as anotações aprovadas para cada um; `JwtToken.toString` continua redigindo o token, `ServiceExecutionContext` mantém setters fluentes e atualização de `isUpdate`, e `ConstrucaoPageViewModel` mantém `Objects.requireNonNull` no construtor e os overrides de `readOnly`
- Os 74 construtores de atribuição pura (`75` candidatos menos `PageViewModelConfig`, fora de escopo por sobreposição) usam `@RequiredArgsConstructor` com assinatura e ordem de parâmetros idênticas às anteriores e sem remover chamadas implícitas de superclasse; classes com `super(...)` com argumentos permanecem manuais
- `TransferRecord` e `SubjectData` aninhados podem usar `@Getter` + `@RequiredArgsConstructor` preservando visibilidade pública do construtor
- As 34 entidades/mapped superclasses JPA permanecem sem alteração; nenhuma recebe `@Data`
- `TSID.java`, `TSIDConfig.java`, `JwtTokenServiceConfig.java`, `PageViewModelConfig.java` e classes `*ViewModelConfig`/`*PageViewModelConfig` permanecem intocados quando listados como exclusão/sobreposição
- Nenhum arquivo modificado ou criado pelas changes ativas `refactor-token-management-controller`, `ia-core-serviceconfig-superbuilder-factory` ou `fix-corrupted-unicode-characters` é alterado sem coordenação explícita
- A compilação e os testes dos módulos afetados passam; ao final `./mvnw -q test` do reactor `ia-core` passa sem regressão

## Padrão de implementação
Aplicar anotações Lombok de forma incremental por lote, mantendo os Javadocs e removendo apenas o boilerplate comprovadamente equivalente. Para `@Getter`/`@Setter`, preferir anotação de classe apenas quando todos os campos tiverem acessores simples equivalentes; usar anotação por campo quando a classe também possuir campos sem acessor público ou métodos customizados. Para `@RequiredArgsConstructor`, conferir previamente: único construtor, todos os parâmetros finais na mesma ordem de declaração, corpo contendo somente `this.campo = campo`, ausência de `super(...)` com argumentos e ausência de validação/lógica. Consultar e respeitar ADR-020, ADR-021 e ADR-023; não editar ADRs neste change.

## Referências
- `docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md`
- `docs/test_cases/TC-LOMBOK-001.md`
- `docs/architecture/decisions/ADR-021-adr-021-usar-lombok-para-reduo-de-boilerplate.md`
- `docs/architecture/decisions/ADR-020-adr-020-usar-superbuilder-com-lombok-para-entidades-jpa.md`
- `docs/architecture/decisions/ADR-023-adr-023-usar-builder-pattern-com-lombok-para-criao-de-objetos.md`
- `pom.xml` e `lombok.config` do reactor `ia-core`
- OpenSpec change: `openspec/changes/reduce-boilerplate-with-lombok/`
- Nível de confiança: 🟢 CONFIRMED (baseline e exclusões verificados no código em 2026-12-30)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-communication-rest, ia-core-communication-service, ia-core-communication-service-model, ia-core-communication-view, ia-core-flyway-service, ia-core-flyway-service-model, ia-core-flyway-view, ia-core-llm-model, ia-core-llm-service, ia-core-llm-view, ia-core-model, ia-core-nlp, ia-core-quartz-model, ia-core-quartz-service, ia-core-quartz-view, ia-core-resilience4j, ia-core-rest, ia-core-security-model, ia-core-security-service, ia-core-security-view, ia-core-service, ia-core-service-model, ia-core-view e ia-core-harness |
| Linked OpenSpec change | reduce-boilerplate-with-lombok |
