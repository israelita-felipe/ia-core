# Tasks: Redução de boilerplate com Lombok no ia-core

Tasks atômicas derivadas da revisão geral de 2026-12-30. Nenhum código-fonte Java foi alterado nesta fase de planejamento; a implementação só começa após aprovação humana explícita do blast radius `HARD` registrado em `state.json`.

## Fase 0 — Aprovação, baseline e coordenação

- [ ] T-001 Confirmar aprovação humana explícita do blast radius `HARD` em `state.json.change_tracking.reduce-boilerplate-with-lombok.blast_radius_gates.approval`, com `approved=true`, e registrar a decisão antes de qualquer alteração em arquivo Java [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: nenhuma
  - Critério de conclusão: aprovação explícita do usuário registrada em `state.json`; nenhuma edição Java realizada enquanto `approved=false`.
- [ ] T-002 Reproduzir e registrar o baseline do inventário (1.285 fontes Java principais, 319 com Lombok, 34/34 entidades JPA com Lombok, 137 declarações seguras de logger, 75 construtores puros de campos finais, 88 arquivos com acessores simples sem Lombok) e confirmar por `git status` a lista de arquivos em andamento nas changes ativas `refactor-token-management-controller`, `ia-core-serviceconfig-superbuilder-factory` e `fix-corrupted-unicode-characters`, congelando as exclusões de sobreposição [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-001
  - Critério de conclusão: baseline registrado em evidência e lista de exclusões/arquivos bloqueados por sobreposição confirmada sem alterar arquivos dessas changes.

## Fase 1 — Logging com @Slf4j

- [ ] T-003 Substituir as declarações manuais `static final Logger log = LoggerFactory.getLogger(<PrópriaClasse>.class)` por `@Slf4j` nos 77 arquivos sem Lombok do lote seguro (communication-rest 4, communication-service 14, flyway-service 1, flyway-view 2, llm-service 4, llm-view 8, model 1, quartz-service 6, resilience4j 10, rest 2, security-service 4, security-view 5, service 2, view 14), preservando o nome/categoria do logger e removendo imports órfãos [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-002
  - Critério de conclusão: 77 arquivos usam `@Slf4j` e nenhum mantém `LoggerFactory.getLogger` manual; `./mvnw -q -DskipTests compile` compila os módulos afetados sem erro; exceções de logging intocadas.
- [ ] T-004 Substituir as declarações manuais de logger por `@Slf4j` nos 60 arquivos que já usam Lombok e pertencem ao lote seguro (communication-service 10, flyway-service 4, flyway-view 1, llm-model 1, llm-service 4, nlp 1, quartz-service 13, resilience4j 5, rest 1, security-service 9, security-view 2, service 4, service-model 1, view 4), preservando imports Lombok existentes e o logger da própria classe [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-003
  - Critério de conclusão: 60 arquivos usam `@Slf4j` sem `LoggerFactory.getLogger` manual; não há import duplicado/conflitante; módulos afetados compilam.

## Fase 2 — Acessores com @Getter/@Setter

- [ ] T-005 Aplicar `@Getter`/`@Setter` seletivos em `FieldMetadata` (`@Getter` `@Setter`), `HelpMetadata` (`@Getter` `@Setter`), `SearchRequestViewModel` (`@Getter` de classe e `@Setter` apenas em `readOnly`/`model`, sem gerar setters para `filtersViewModel`/`objectType`) e `IaCoreViewThemeProperties` (`@Getter` de classe e `@Setter` apenas em `darkMode`, preservando `setTheme` com validação/normalização), removendo somente accessors triviais equivalentes [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-002
  - Critério de conclusão: os 4 arquivos compilam; `IaCoreViewThemeProperties` rejeita tema inválido como antes; `SearchRequestViewModel` mantém API pública sem setters extras; `./mvnw -q -pl ia-core-view -am test` passa.
- [ ] T-006 Aplicar apenas `@Getter` em `TokenIssuedEvent`, `TokenRotatedEvent`, `TokenRevokedEvent` (`ia-core-security-service`) e `BaseServiceEvent` (`ia-core-service`), mantendo construtores com `super(source)`, `toString` com formato atual, `hasData()` e demais métodos existentes [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-002
  - Critério de conclusão: os 4 eventos compilam; nenhum recebe `@ToString`/`@EqualsAndHashCode`/`@Data`; formato de `toString` e construtores inalterados; testes de eventos/segurança/serviço passam.
- [ ] T-007 Aplicar anotações seletivas em `JwtCacheProperties` (`@Getter` `@Setter`), `ServiceExecutionContext` (apenas `@Getter`, mantendo setters fluentes, `setModel`, `cancel` e `setIsUpdate`), `JwtToken` (apenas `@Getter`, mantendo `equals`/`hashCode` e `toString` com redação do token), `LgpdTransferService.TransferRecord` e `SubjectDataProvider.SubjectData` (`@Getter` + `@RequiredArgsConstructor` preservando construtor público) e `ConstrucaoPageViewModel` (`@Getter` apenas em `jobId`/`status`/`ultimoResultado`, mantendo `Objects.requireNonNull` no construtor e os overrides de `readOnly`) [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-002
  - Critério de conclusão: os 6 arquivos compilam; `JwtToken.toString` continua sem expor token completo; `ServiceExecutionContext` preserva fluência e cálculo de `isUpdate`; `ConstrucaoPageViewModel` preserva validação de `manager`; testes de `ia-core-service`, `ia-core-security-service`, `ia-core-security-model` e `ia-core-llm-view` afetados passam.

## Fase 3 — Construtores com @RequiredArgsConstructor

- [ ] T-010 Converter para `@RequiredArgsConstructor` os 18 construtores puros de `ia-core-view` (incluindo `SearchRequestViewModel` e excluindo `PageViewModelConfig`, `*ViewModelConfig`/`*PageViewModelConfig` e arquivos de changes ativas), conferindo ordem/assinatura dos parâmetros e ausência de `super(...)` com argumentos/validação [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-005
  - Critério de conclusão: 18 classes usam `@RequiredArgsConstructor` com construtores equivalentes; nenhum arquivo excluído alterado; `./mvnw -q -pl ia-core-view -am test` passa.
- [ ] T-011 Converter para `@RequiredArgsConstructor` os 18 construtores puros de `ia-core-security-service` (10) e `ia-core-security-view` (8), excluindo arquivos em andamento da change `refactor-token-management-controller` e classes com `super(...)` com argumentos/validação, preservando assinaturas/orientação de injeção [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-002
  - Critério de conclusão: 18 classes convertidas e sobreposições confirmadas/excluídas; `./mvnw -q -pl ia-core-security-service,ia-core-security-view -am test` passa sem regressão de segurança/JWT.
- [ ] T-012 Converter para `@RequiredArgsConstructor` os 10 construtores puros de `ia-core-service` (9, incluindo `ServiceExecutionContext`) e `ia-core-service-model` (1), mantendo construtores manuais onde houver validação, `super(...)` ou lógica, sem tocar em configurações da change `ia-core-serviceconfig-superbuilder-factory` [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-007
  - Critério de conclusão: 10 classes usam `@RequiredArgsConstructor` com construtor equivalente; `./mvnw -q -pl ia-core-service,ia-core-service-model -am test` passa.
- [ ] T-013 Converter para `@RequiredArgsConstructor` os 10 construtores puros de `ia-core-communication-service` (4), `ia-core-communication-view` (4), `ia-core-flyway-service` (1) e `ia-core-flyway-view` (1), preservando adapters Feign/JPA e assinaturas de construtores [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-002
  - Critério de conclusão: 10 classes convertidas com injeção equivalente; `./mvnw -q -pl ia-core-communication-service,ia-core-communication-view,ia-core-flyway-service,ia-core-flyway-view -am test` passa.
- [ ] T-014 Converter para `@RequiredArgsConstructor` os 18 construtores puros de `ia-core-llm-service` (3), `ia-core-llm-view` (8), `ia-core-quartz-model` (1), `ia-core-quartz-service` (2), `ia-core-quartz-view` (2) e `ia-core-rest` (2), preservando construtores de controllers/configurações/adapters e sem tocar nos arquivos JWT da change ativa [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-002
  - Critério de conclusão: 18 classes convertidas; controllers/rest e views mantêm injeção; `./mvnw -q -pl ia-core-llm-service,ia-core-llm-view,ia-core-quartz-model,ia-core-quartz-service,ia-core-quartz-view,ia-core-rest -am test` passa.

## Fase 4 — Auditoria e validação final

- [ ] T-015 Auditar o diff completo contra as exclusões e guardrails: 34 entidades JPA intocadas e sem `@Data`; `TSID`, `TSIDConfig`, `JwtTokenServiceConfig`, `PageViewModelConfig`, classes `*ViewModelConfig`/`*PageViewModelConfig`, builders manuais, `TokenValidationResult` e exceções com `toString` próprios preservados; arquivos de logging excetuados (`NullResilienceContextPropagator`, `AbstractJob`, `FieldType`, serviços com logger não `static final`, `JwtTokenExpirationJob`) e arquivos das changes ativas sem alterações indevidas; formatos de eventos/`JwtToken.toString` preservados; nenhuma assinatura pública/contrato REST alterado [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-003, T-004, T-005, T-006, T-007, T-010, T-011, T-012, T-013, T-014
  - Critério de conclusão: auditoria sem violações; varredura confirma zero `LoggerFactory.getLogger` nos 137 arquivos do lote de logging; contagem de `@RequiredArgsConstructor`/`@Getter`/`@Setter` conforme plano; nenhuma exclusão modificada.
- [ ] T-016 Executar `./mvnw -q test` do reactor `ia-core` (ou módulos afetados com `-am` seguido do reactor se o tempo de build exigir) e registrar a evidência da suíte completa sem regressão de compilação, testes, MapStruct/Lombok ou segurança [UC-118] [RN-LOMBOK-001] [TC-LOMBOK-001] docs/use_cases/UC-118-Reducao-De-Boilerplate-Com-Lombok.md docs/business-rules/RN-LOMBOK-001.md docs/test_cases/TC-LOMBOK-001.md
  - Depende de: T-015
  - Critério de conclusão: build do reactor verde sem regressão; evidência registrada em `state.json` via `scripts/update_change_task.py`; nenhuma alteração em `docs/` ou ADRs fora do escopo.

## Hierarquia de dependência

```
T-001 → T-002 → {T-003 → T-004, T-005, T-006, T-007, T-011, T-013, T-014}
T-005 → T-010
T-007 → T-012
{T-003, T-004, T-005, T-006, T-007, T-010, T-011, T-012, T-013, T-014} → T-015 → T-016
```
