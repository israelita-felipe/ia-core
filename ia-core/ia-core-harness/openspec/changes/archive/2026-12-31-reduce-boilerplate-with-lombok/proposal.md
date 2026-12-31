# Proposal: Redução de boilerplate com Lombok no ia-core

## Why

A reexploração read-only do reactor `ia-core` em 2026-12-31, confrontada com a documentação oficial do Lombok, confirmou adoção parcial e atualizou o baseline de fontes mantidas (excluindo `ia-core-harness`, `target/`, `target.old/`, `node_modules/`, `generated/` e `.git/`):

- **1.288 arquivos Java** em `src/main/java`, dos quais **319 já importam Lombok** e **969 não**.
- **148 arquivos com `LoggerFactory.getLogger`**: **141 declarações seguras** (80 sem Lombok + 61 com Lombok) que podem virar `@Slf4j` preservando nome/categoria do logger, **7 casos inseguros** e **8 arquivos seguros em sobreposição com changes ativas** adiados por coordenação. O lote inicial fica em **133 arquivos** (77 sem Lombok + 56 com Lombok). `NullResilienceContextPropagator` foi corrigido para o lote seguro (logger da própria classe) e `AbstractJob` deixou de ser exclusão: o `LoggerFactory` existente está apenas em Javadoc, não em código.
- **138 arquivos sem Lombok com getters/setters simples** (251 getters e 32 setters pelo critério estrito), dos quais **14 classes** de metadados, value objects, eventos, configurações e viewmodels têm alto valor para `@Getter`/`@Setter` seletivos.
- **102 classes top-level com construtor único de atribuição pura de campos finais**: 81 sem Lombok + 21 já Lombok. Excluindo 9 sobreposições ativas e `TSID`, ficam **92 classes** (72 sem Lombok + 20 já Lombok). `PageViewModelConfig` foi reclassificado como elegível: a change `ia-core-serviceconfig-superbuilder-factory` declara explicitamente que as 54 classes `*ViewModelConfig`/`*PageViewModelConfig` permanecem intocadas. Também foram encontrados **8 construtores puros aninhados** (7 no escopo, 1 removido pela change de serviceconfig), **2 classes com construtor all-args de atribuição pura** (`OwlTool`, `AbstractJasperReport`) e **6 construtores públicos vazios sem Lombok**.
- **69 classes utilitárias** (construtor privado vazio e sem campos de instância, majoritariamente `*Translator`, `*PropertiesConstants` e utilitários estáticos) foram avaliadas para `@UtilityClass`. A documentação oficial classifica `@UtilityClass` como experimental e ele altera a classe para `final`, torna membros `static` e tem ressalvas de static import/javac; por isso **não será adotado nesta change**.
- **34 entidades/mapped superclasses JPA já usam Lombok**. Três usam `@Data` (`ContatoMensagem`, `GrupoContato`, `ModeloMensagem`), em desacordo com a orientação do `ADR-021` de restringir `@Data` a DTOs, e duas (`Recorrencia`, `ExclusaoRecorrencia`) usam `@Builder` em vez de `@SuperBuilder` (`ADR-020`). São dívidas existentes documentadas e **fora do escopo** desta change.
- **2 builders manuais** (`TSID`, `TSIDConfig`) exigem semântica/licença própria e ficam fora do escopo.
- `equals`/`hashCode`/`toString` manuais existem em **9 arquivos** sensíveis ou com formato próprio (eventos, `JwtToken`, `TokenValidationResult`, `TSID`, exceções); a substituição automática mudaria comportamento ou exposição de segredo e não será feita.

Os ADRs 020, 021 e 023 já determinam o uso de Lombok no projeto; o `pom.xml` raiz já configura Lombok `1.18.48` com MapStruct e `lombok.config` habilita apenas `lombok.addLombokGeneratedAnnotation = true` (sem `lombok.copyableAnnotations`). A documentação oficial confirma que `@Slf4j` gera `private static final Logger log = LoggerFactory.getLogger(Classe.class)`, que `@RequiredArgsConstructor` usa campos `final`/`@NonNull` na ordem de declaração e que `@Getter`/`@Setter` podem ser aplicados por campo para não ampliar API. A mudança é, portanto, uma refatoração interna incremental para alinhar o legado ao padrão aceito, sem alterar funcionalidades.

## What Changes

- **Logging (`@Slf4j`)**: substituir 133 declarações manuais seguras `private static final Logger log = LoggerFactory.getLogger(Classe.class)` por `@Slf4j`, em dois lotes (77 arquivos sem Lombok e 56 arquivos já com Lombok), preservando o nome/categoria do logger. Os 8 arquivos seguros que colidem com changes ativas ficam adiados e são reconciliados pela task T-021; os 7 casos inseguros permanecem manuais.
- **Acessores (`@Getter`/`@Setter`)**: aplicar anotações seletivas em 14 classes de alto valor:
  - `FieldMetadata`, `HelpMetadata`, `SearchRequestViewModel` e `IaCoreViewThemeProperties` em `ia-core-view`;
  - `TokenIssuedEvent`, `TokenRotatedEvent`, `TokenRevokedEvent` e `BaseServiceEvent` (apenas `@Getter`, preservando construtores e `toString` manuais);
  - `JwtCacheProperties`, `ServiceExecutionContext` (apenas `@Getter`; setters fluentes mantidos), `JwtToken` (apenas `@Getter`; `equals`/`hashCode`/`toString` com redação mantidos), `LgpdTransferService.TransferRecord`, `SubjectDataProvider.SubjectData` e `ConstrucaoPageViewModel` (apenas getters de estado).
  - Preservar validação/normalização (`IaCoreViewThemeProperties.setTheme`), setters fluentes e lógica de `ServiceExecutionContext`, `Objects.requireNonNull` de construtores e overrides de `readOnly` nos viewmodels.
- **Injeção (`@RequiredArgsConstructor`)**: converter **92 construtores puros top-level** (72 sem Lombok + 20 classes que já usam Lombok, como as regras com `@Getter`) e **7 construtores puros aninhados** (`TransferRecord` e `SubjectData` já no lote de acessores; `PrefixedResolvedMigration`, `LgpdMaskingTypeAdapter` com acesso privado, `IaTabSheet.LazyContent` com acesso privado, `ViewAccessibilityValidator.ValidationResult` e `ViewI18nValidator.HardcodedString` no novo lote), com ordem de parâmetros, visibilidade e assinatura idênticas, sem `super(...)` com argumentos, validação ou efeitos colaterais.
- **Construtores all-args e no-args**: usar `@AllArgsConstructor` em `OwlTool` e `AbstractJasperReport` (2 classes com construtor que atribui todos os campos na ordem de declaração) e `@NoArgsConstructor` nos 6 construtores públicos vazios sem Lombok (`LibRecurOccurrenceCalculator`, `JwtUserProvider`, `ConfirmDialogViewFactory`, `ExceptionDialogViewFactory`, `FrameDialogViewFactory`, `InformationDialogViewFactory`), sem campos `final` não inicializados.
- **Guardrails explícitos**: não aplicar `@Data` em entidades JPA nem alterar as 34 entidades/mapped superclasses; não converter `TSID`/`TSIDConfig`; não usar `@ToString`/`@EqualsAndHashCode` em tipos sensíveis; não alterar builders manuais; não usar `@UtilityClass`/`@Accessors`/`@FieldDefaults` (experimentais ou sem uso atual); não editar arquivos de changes ativas sem coordenação; manter manual `JwtTokenValidationService` enquanto `@Qualifier` não for tratado por `lombok.copyableAnnotations` aprovado em `lombok.config`.
- **Coordenação**: o change é `HARD` e exige aprovação humana explícita antes de qualquer edição Java. As changes ativas concorrentes são `standardize-transaction-annotations`, `ia-core-serviceconfig-superbuilder-factory`, `ia-core-logoperation-digital-signature`, `dl-business-rules-validation`, `owl-long-methods-refactor`, `owl-audit-lgpdaudit`, `owl-audit-logoperation`, `owl-consistency-reasoning`, `ia-core-bi-module`, `ia-core-tab-policy` e as changes `ia-core-ontology-*`. Os arquivos em sobreposição direta são excluídos dos lotes iniciais e reavaliados em T-021; `refactor-token-management-controller` e `fix-corrupted-unicode-characters` já estão arquivadas e não bloqueiam mais o escopo.

## Capabilities

### New Capabilities
- (none)

### Modified Capabilities
- (none — refatoração interna de redução de boilerplate, sem alteração de requisito funcional ou contrato externo; `skip_specs: true`)

Rastreabilidade canônica: `docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md`, `docs/business-rules/RN-LOMBOK-001.md`, `docs/test_cases/TC-LOMBOK-001.md`; ADRs `ADR-021`, `ADR-020` e `ADR-023`.

## Inventário resumido

| Categoria | Candidatos seguros | Exclusões / revisão manual |
|-----------|-------------------:|----------------------------|
| `@Slf4j` | 133 arquivos no lote inicial (77 sem Lombok + 56 com Lombok) + 8 adiados para coordenação | 7 inseguros: `FieldType` (variável `logger`), `JwtTokenExpirationJob` (logger inline), `AuthenticationDetails` (logger inline em `catch`), `HasErrorHandle` (campo `LOG` em interface), `BaseSecuredService`/`FindSecuredBaseService`/`ListSecuredBaseService` (logger em interface); 8 sobreposições ativas adiadas em T-021 |
| `@Getter`/`@Setter` | 14 classes de alto valor | Restantes 124 arquivos sem Lombok com acessores simples/únicos (adapters, regras, exceções e views; baixo ganho ou herança/override) ficam para revisão posterior; `TokenValidationResult` mantido manual |
| `@RequiredArgsConstructor` | 92 classes top-level (72 sem Lombok + 20 já Lombok) + 7 aninhadas | 9 arquivos em changes ativas + `TSID` + `AbstractBaseService.AbstractBaseServiceConfig` (removido pela change de serviceconfig); `JwtTokenValidationService` mantém construtor manual por `@Qualifier`; classes com `super(...)` com argumentos, validação, `Objects.requireNonNull`, múltiplos construtores ou lógica aberta |
| `@AllArgsConstructor` | 2 classes (`OwlTool`, `AbstractJasperReport`) | Construtores com validação/ordem divergente ou campos estáticos |
| `@NoArgsConstructor` | 6 classes com construtor público vazio sem Lombok | `FilterRequestViewModel` já usa Lombok; classes com `final` não inicializado ou construtor com lógica |
| `@UtilityClass` | 0 (69 classes utilitárias mantêm construtor privado explícito) | `@UtilityClass` é experimental na documentação oficial e altera semântica/visibilidade/static import |
| `@EqualsAndHashCode`/`@ToString` | 0 automáticos | Eventos com `toString` em formato próprio; `JwtToken` (redação), `TokenValidationResult`, `ValidationError`/record, `TSID`, exceções |
| `@Builder`/`@SuperBuilder` | 0 novos | 34 entidades JPA já usam Lombok; dívidas existentes: 3 entidades com `@Data` e 2 tipos com `@Builder` sem `@SuperBuilder`; `TSID`/`TSIDConfig` builders manuais preservados |

Contagens detalhadas por módulo de logging e de construtores estão em `design.md`.

## Impact

- Código afetado: somente fontes Java dos lotes acima; nenhuma entidade JPA, DTO REST, assinatura pública ou configuração de build é alterada.
- Build/dependências: nenhuma dependência nova; Lombok/MapStruct já configurados no reactor. Nenhuma alteração de `lombok.config` nesta change (o tratamento de `@Qualifier` fica para decisão futura).
- Harness: a atualização de planejamento altera apenas `proposal.md`, `design.md` e `tasks.md`. A sincronização posterior de `UC-118`, `RN-LOMBOK-001`, `TC-LOMBOK-001`, do `spec.md` não gerenciado (`skip_specs: true`) e de `state.json` deve refletir os novos baselines em passo próprio.
- Riscos: colisão de getters/setters com interfaces/overrides; construtor gerado mudar ordem/visibilidade (especialmente aninhados privados); `@Slf4j` trocar categoria do logger; perda de `@Qualifier` em construtor Lombok; redação de token em `JwtToken`; conflito com changes ativas em JWT/LGPD/Flyway/configurações; dívidas JPA `@Data`/`@Builder` fora do escopo.
- Mitigação: lotes pequenos com critérios mecânicos, auditoria de exclusões, compilação/testes por módulo, reavaliação dos arquivos adiados (T-021) e suíte completa do reactor ao final.
- Blast radius classificado como `HARD` (referências a ADRs, segurança/JWT/LGPD e alteração de construtores/DTOs); aprovação humana explícita pendente em `state.json.change_tracking.reduce-boilerplate-with-lombok.blast_radius_gates`.
