# Tasks: Motor de Regras de Negócio Baseado em Description Logic (DL)

## Fase 1: Modelo, Anotações e Persistência

- [ ] T-010 Criar anotação `@DlClass` (iri, label, description) em `ia-core-service/src/main/java/com/ia/core/security/service/dl/annotation/DlClass.java` [CDU-DL-001] [RN-DL-001] [TC-DL-001] [P0]
- [ ] T-011 Criar anotação `@DlProperty` (iri, type, required, datatypeRestriction) em `ia-core-service/src/main/java/com/ia/core/security/service/dl/annotation/DlProperty.java` [CDU-DL-001] [RN-DL-001] [TC-DL-001] [P0]
- [ ] T-012 Criar anotação `@DlContext` (value, description) em `ia-core-service/src/main/java/com/ia/core/security/service/dl/annotation/DlContext.java` [CDU-DL-001] [RN-DL-001] [TC-DL-001] [P0]
- [ ] T-013 Criar entidade JPA `DlContext` (id, name, description, active, createdAt, updatedAt) em `ia-core-service/src/main/java/com/ia/core/security/service/dl/context/DlContext.java` [CDU-DL-002] [RN-DL-002] [TC-DL-002] [P0]
- [ ] T-014 Criar entidade JPA `DlRule` (id, contextId, name, description, axiomText, priority, active, version, createdBy, createdAt, updatedAt) em `ia-core-service/src/main/java/com/ia/core/security/service/dl/rule/Rule.java` [CDU-DL-002] [RN-DL-002] [TC-DL-002] [P0]
- [ ] T-015 Criar entidade JPA `DlRuleVersion` (id, ruleId, axiomText, version, changedBy, changedAt, changeReason) em `ia-core-service/src/main/java/com/ia/core/security/service/dl/rule/RuleVersion.java` [CDU-DL-002] [RN-DL-002] [TC-DL-002] [P0]
- [ ] T-016 Criar entidade JPA `DlValidationLog` (id, contextId, dtoType, dtoJson, consistent, unsatisfiableClasses, explanations, bindings, executionTimeMs, createdAt) em `ia-core-service/src/main/java/com/ia/core/security/service/dl/validation/ValidationLog.java` [CDU-DL-003] [RN-DL-003] [TC-DL-003] [P0]
- [ ] T-017 Criar Flyway migration `V20261214001__create_dl_context_table.sql` [CDU-DL-002] [RN-DL-002] [TC-DL-002] [P0]
- [ ] T-018 Criar Flyway migration `V20261214002__create_dl_rule_table.sql` [CDU-DL-002] [RN-DL-002] [TC-DL-002] [P0]
- [ ] T-019 Criar Flyway migration `V20261214003__create_dl_rule_version_table.sql` [CDU-DL-002] [RN-DL-002] [TC-DL-002] [P0]
- [ ] T-020 Criar Flyway migration `V20261214004__create_dl_validation_log_table.sql` [CDU-DL-003] [RN-DL-003] [TC-DL-003] [P0]
- [ ] T-021 Criar repositório `DlContextRepository` extends `BaseEntityRepository<DlContext>` [CDU-DL-002] [RN-DL-002] [TC-DL-002] [P0]
- [ ] T-022 Criar repositório `DlRuleRepository` extends `BaseEntityRepository<DlRule>` com `findByContextId`, `findByContextIdAndActive` [CDU-DL-002] [RN-DL-002] [TC-DL-002] [P0]
- [ ] T-023 Criar repositório `DlRuleVersionRepository` extends `BaseEntityRepository<DlRuleVersion>` [CDU-DL-002] [RN-DL-002] [TC-DL-002] [P0]
- [ ] T-024 Criar repositório `DlValidationLogRepository` extends `BaseEntityRepository<DlValidationLog>` [CDU-DL-003] [RN-DL-003] [TC-DL-003] [P0]

**Gate 1:** Modelo JPA compilando, migrations rodando, repositórios básicos funcionando.

## Fase 2: Mapper DTO → OWL e Gerenciamento de Contexto

- [ ] T-030 Criar `DtoToOwlMapper` em `ia-core-service/src/main/java/com/ia/core/security/service/dl/mapper/DtoToOwlMapper.java` com métodos: [P1]
  - `OWLClass mapClass(Class<?> dtoClass)` — usa reflection + `@DlClass` + `@DlProperty`
  - `OWLDataProperty mapDataProperty(Field field)` — usa `@DlProperty`
  - `OWLObjectProperty mapObjectProperty(Field field)` — para relações
  - `Set<OWLAxiom> generateTBox(Set<Class<?>> dtoClasses)` — gera TBox completa [CDU-DL-004] [RN-DL-004] [TC-DL-004]
- [ ] T-031 Implementar suporte a restrições de datatype em `@DlProperty`: [P1]
  - `datatypeRestriction` (ex: `"> :now - P18Y"`, `">= 2006-12-14"`)
  - `minInclusive`, `maxExclusive`, `pattern`, `length` [CDU-DL-004] [RN-DL-004] [TC-DL-004]
- [ ] T-032 Criar `OntologyContextManager` em `ia-core-service/src/main/java/com/ia/core/security/service/dl/context/OntologyContextManager.java`: [P1]
  - `OWLOntology getBaseOntology()` — TBox compartilhada (classes DTO)
  - `OWLOntology getContextOntology(String contextId)` — regras do contexto
  - `OWLOntology compose(String contextId)` — merge base + contexto [CDU-DL-005] [RN-DL-005] [TC-DL-005]
- [ ] T-033 Implementar Named Graphs no TDB: [P1]
  - Base: `GRAPH <context:base>`
  - Contextos: `GRAPH <context:cadastro>`, `GRAPH <context:credito>` [CDU-DL-005] [RN-DL-005] [TC-DL-005]
- [ ] T-034 Criar `OntologyBuilder` em `ia-core-service/src/main/java/com/ia/core/security/service/dl/validation/OntologyBuilder.java`: [P1]
  - `OWLOntology build(ValidationContext ctx, Object dto)` — compõe TBox + ABox + contexto [CDU-DL-006] [RN-DL-006] [TC-DL-006]
- [ ] T-035 Implementar injeção do indivíduo `:Now` com `:currentTime` antes de validação [CDU-DL-006] [RN-DL-006] [TC-DL-006] [P1]

**Gate 2:** Mapper gerando TBox válida, contextos isolados em named graphs, builder compondo ontologia completa.

## Fase 3: Rule Registry (CRUD de Regras) e Validação de Axiomas

- [ ] T-040 Criar `Rule` record/entity com campos: id, contextId, name, description, axiomText, priority, active, version, createdBy, createdAt, updatedAt [CDU-DL-007] [RN-DL-007] [TC-DL-007] [P2]
- [ ] T-041 Criar `RuleService` em `ia-core-service/src/main/java/com/ia/core/security/service/dl/rule/RuleService.java`: [P2]
  - `Rule create(RuleCreateRequest req)` — valida sintaxe + consistência antes de salvar [CDU-DL-007] [RN-DL-007] [TC-DL-007]
  - `Rule update(String id, RuleUpdateRequest req)` — revalida [CDU-DL-007] [RN-DL-007] [TC-DL-007]
  - `void delete(String id)` — soft delete [CDU-DL-007] [RN-DL-007] [TC-DL-007]
  - `List<Rule> findByContext(String contextId)` [CDU-DL-007] [RN-DL-007] [TC-DL-007]
- [ ] T-042 Criar `RuleValidator` em `ia-core-service/src/main/java/com/ia/core/security/service/dl/rule/RuleValidator.java`: [P2]
  - `ValidationResult validateSyntax(String axiom)` — usa `ManchesterOWLSyntaxParser` [CDU-DL-008] [RN-DL-008] [TC-DL-008]
  - `ValidationResult validateConsistency(String contextId, String newAxiom)` — testa com regras existentes do contexto [CDU-DL-008] [RN-DL-008] [TC-DL-008]
- [ ] T-043 Implementar `RuleController` REST em `ia-core-service/src/main/java/com/ia/core/security/service/dl/rule/RuleController.java`: [P2]
  - `POST /dl-rules` — cria regra (valida sintaxe + consistência) [CDU-DL-007] [RN-DL-007] [TC-DL-007]
  - `GET /dl-rules?contextId={ctx}` — lista regras do contexto [CDU-DL-007] [RN-DL-007] [TC-DL-007]
  - `GET /dl-rules/{id}` — busca por ID [CDU-DL-007] [RN-DL-007] [TC-DL-007]
  - `PUT /dl-rules/{id}` — atualiza (revalida) [CDU-DL-007] [RN-DL-007] [TC-DL-007]
  - `DELETE /dl-rules/{id}` — remove (soft delete) [CDU-DL-007] [RN-DL-007] [TC-DL-007]
  - `POST /dl-rules/validate` — valida axioma sem persistir [CDU-DL-008] [RN-DL-008] [TC-DL-008]
  - `POST /dl-rules/{id}/test` — testa regra contra DTO de exemplo [CDU-DL-007] [RN-DL-007] [TC-DL-007]
- [ ] T-044 Implementar versionamento automático: ao atualizar, cria `DlRuleVersion` com axiom anterior [CDU-DL-007] [RN-DL-007] [TC-DL-007] [P2]
- [ ] T-045 Criar `RuleRepository` com queries otimizadas: `findByContextIdAndActiveOrderByPriorityDesc` [CDU-DL-007] [RN-DL-007] [TC-DL-007] [P2]

**Gate 3:** CRUD de regras funcionando, validação de sintaxe + consistência no create/update, versionamento automático.

## Fase 4: Motor de Validação DL e Integração

- [ ] T-050 Criar `ValidationContext` record em `ia-core-service/src/main/java/com/ia/core/security/service/dl/validation/ValidationContext.java` [CDU-DL-009] [RN-DL-009] [TC-DL-009] [P2]
- [ ] T-051 Criar `ValidationContextHolder` (ThreadLocal) em `ia-core-service/src/main/java/com/ia/core/security/service/dl/validation/ValidationContextHolder.java` [CDU-DL-009] [RN-DL-009] [TC-DL-009] [P2]
- [ ] T-052 Criar `ValidationResult` record (consistent, unsatisfiableClasses, explanations, bindings, executionTimeMs) [CDU-DL-009] [RN-DL-009] [TC-DL-009] [P2]
- [ ] T-053 Criar `ValidationException` com `ValidationResult` em `ia-core-service/src/main/java/com/ia/core/security/service/dl/validation/ValidationException.java` [CDU-DL-009] [RN-DL-009] [TC-DL-009] [P2]
- [ ] T-054 Criar `DlValidationService` em `ia-core-service/src/main/java/com/ia/core/security/service/dl/validation/DlValidationService.java`: [P2]
  - `ValidationResult validate(String contextId, Object dto, Class<?> dtoClass)` — orquestra pipeline completo [CDU-DL-010] [RN-DL-010] [TC-DL-010]
  - Métodos privados: `buildABox(dto)`, `composeOntology(contextId, aBox)`, `runReasoner(ontology)` [CDU-DL-010] [RN-DL-010] [TC-DL-010]
- [ ] T-055 Implementar integração com `OpenlletReasoner`: [P2]
  - `reasoner.refreshReasoner(ontology)`
  - `reasoner.isConsistent()`
  - `reasoner.getUnsatisfiableClasses()`
  - `ExplanationGenerator` para explicações legíveis [CDU-DL-010] [RN-DL-010] [TC-DL-010]
- [ ] T-056 Implementar extração de `bindings` (valores que causaram violação) via explicação do reasoner [CDU-DL-010] [RN-DL-010] [TC-DL-010] [P2]
- [ ] T-057 Criar `DlBusinessRuleValidator` implementando `IServiceValidator<T>`: [P2]
  - Injeta `DlValidationService`
  - `validate(T dto)` obtém contexto do `ValidationContextHolder` [CDU-DL-011] [RN-DL-011] [TC-DL-011]
- [ ] T-058 Configurar injeção via `CoreSecurityServiceConfiguration`: [P2]
  - Bean `DlValidationService`
  - Bean `DlBusinessRuleValidator` (condicional a `ia-core.dl.enabled=true`) [CDU-DL-011] [RN-DL-011] [TC-DL-011]
- [ ] T-059 Implementar logging de auditoria (`DlValidationLogRepository.save`) assíncrono (`@Async`) [CDU-DL-012] [RN-DL-012] [TC-DL-012] [P2]
- [ ] T-060 Implementar cache de ontologia compilada por contexto (Guava Cache / Caffeine) com invalidação ao mudar regras [CDU-DL-013] [RN-DL-013] [TC-DL-013] [P2]
- [ ] T-061 Implementar validação assíncrona opcional (`@Async` + `CompletableFuture<ValidationResult>`) [CDU-DL-014] [RN-DL-014] [TC-DL-014] [P2]

**Gate 4:** Pipeline de validação funcionando end-to-end: DTO + Contexto → Ontologia → Reasoner → Resultado/Exceção.

## Fase 5: Integração com Chain of Responsibility e Observabilidade

- [ ] T-070 Criar `DlAuditHandler` implementando `AuditHandler` para auditoria de validações DL na chain [CDU-DL-015] [RN-DL-015] [TC-DL-015] [P2]
- [ ] T-071 Registrar `DlAuditHandler` no `CoreSecurityServiceConfiguration` com `@Order(HIGHEST_PRECEDENCE+3)` [CDU-DL-015] [RN-DL-015] [TC-DL-015] [P2]
- [ ] T-072 Adicionar métricas Prometheus: [P2]
  - `dl_validation_total{context,result}` (counter)
  - `dl_validation_duration_seconds{context}` (histogram)
  - `dl_reasoner_cache_hit_ratio` (gauge)
  - `dl_rules_per_context{context}` (gauge) [CDU-DL-016] [RN-DL-016] [TC-DL-016]
- [ ] T-073 Configurar `ia-core.dl.enabled` property (default: false) [CDU-DL-017] [RN-DL-017] [TC-DL-017] [P2]
- [ ] T-074 Documentar anotações `@DlClass`, `@DlProperty`, `@DlContext` no README do módulo [CDU-DL-018] [RN-DL-018] [TC-DL-018] [P2]

**Gate 5:** Métricas expostas, feature flag funcionando, documentação básica.

## Fase 6: Testes

- [ ] T-080 Unit tests: `DtoToOwlMapperTest` — classes simples, propriedades, restrições datatype [CDU-DL-004] [RN-DL-004] [TC-DL-004] [P2]
- [ ] T-081 Unit tests: `RuleValidatorTest` — sintaxe válida/inválida, consistência/com inconsistência [CDU-DL-008] [RN-DL-008] [TC-DL-008] [P2]
- [ ] T-082 Unit tests: `ManchesterSyntaxValidatorTest` — casos edge (parênteses, restrições, indivíduos) [CDU-DL-008] [RN-DL-008] [TC-DL-008] [P2]
- [ ] T-083 Integration test: `DlValidationServiceIntegrationTest` — fluxo completo PessoaDTO menor 18 anos [CDU-DL-010] [RN-DL-010] [TC-DL-010] [P2]
- [ ] T-084 Integration test: `RuleServiceIntegrationTest` — CRUD regras, validação sintaxe, consistência [CDU-DL-007] [RN-DL-007] [TC-DL-007] [P2]
- [ ] T-085 Integration test: `DlBusinessRuleValidatorIntegrationTest` — validação via `IServiceValidator` [CDU-DL-011] [RN-DL-011] [TC-DL-011] [P2]
- [ ] T-086 Performance test: 1000 validações consecutivas, medir p95 < 50ms com cache [CDU-DL-013] [RN-DL-013] [TC-DL-013] [P2]
- [ ] T-087 Testes de contradição: duas regras conflitantes no mesmo contexto → 409 no create [CDU-DL-008] [RN-DL-008] [TC-DL-008] [P2]
- [ ] T-088 Teste de versionamento: atualiza regra → versão anterior salva em `DlRuleVersion` [CDU-DL-007] [RN-DL-007] [TC-DL-007] [P2]

**Gate 6:** Todos os testes passando, cobertura > 80%, performance aceitável.

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py dl-business-rules-validation`
2. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
3. **Ao concluir Fase 6:** Declarar change desbloqueadora para futuras mudanças (ex: `dl-temporal-reasoning`, `dl-shacl-integration`)
4. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| CDU | Descrição |
|-----|-----------|
| CDU-DL-001 | Anotações para mapeamento DTO → OWL |
| CDU-DL-002 | Entidades e persistência de contexto/regra |
| CDU-DL-003 | Log de validações |
| CDU-DL-004 | Mapper DTO → OWL (TBox) |
| CDU-DL-005 | Gerenciamento de contextos (named graphs) |
| CDU-DL-006 | Builder de ontologia composta |
| CDU-DL-007 | CRUD de regras |
| CDU-DL-008 | Validação de axioma (sintaxe + consistência) |
| CDU-DL-009 | Contexto de validação + resultado |
| CDU-DL-010 | Serviço de validação DL (pipeline) |
| CDU-DL-011 | Integração com ServiceValidator |
| CDU-DL-012 | Auditoria de validações |
| CDU-DL-013 | Cache de ontologia + performance |
| CDU-DL-014 | Validação assíncrona |
| CDU-DL-015 | Handler de auditoria na chain |
| CDU-DL-016 | Métricas Prometheus |
| CDU-DL-017 | Feature flag |
| CDU-DL-018 | Documentação |

| RN | Descrição |
|----|-----------|
| RN-DL-001 | Anotações obrigatórias para DTOs validados via DL |
| RN-DL-002 | Contexto obrigatório para regras |
| RN-DL-003 | Log obrigatório para validações (auditoria) |
| RN-DL-004 | Mapper deve suportar restrições datatype OWL 2 |
| RN-DL-005 | Contextos isolados via named graphs |
| RN-DL-006 | Builder deve injetar :Now antes de validar |
| RN-DL-007 | CRUD de regras deve validar sintaxe + consistência |
| RN-DL-008 | Validação de axioma: parser Manchester + consistency check |
| RN-DL-009 | Contexto de validação via ThreadLocal ou parâmetro explícito |
| RN-DL-010 | Pipeline: DTO → ABox → Compose → Reasoner → Resultado |
| RN-DL-011 | Integração transparente com IServiceValidator existente |
| RN-DL-012 | Log de auditoria assíncrono |
| RN-DL-013 | Cache de ontologia por contexto obrigatório |
| RN-DL-014 | Validação assíncrona opcional |
| RN-DL-015 | Handler de auditoria na chain após LGPD |
| RN-DL-016 | Métricas Prometheus obrigatórias |
| RN-DL-017 | Feature flag para habilitar/desabilitar |
| RN-DL-018 | Documentação de anotações obrigatória |

| TC | Descrição |
|----|-----------|
| TC-DL-001 | Anotações processadas corretamente pelo mapper |
| TC-DL-002 | Entidades persistidas e recuperadas corretamente |
| TC-DL-003 | Log de validação persistido com todos os campos |
| TC-DL-004 | Mapper gera TBox válida para DTOs variados |
| TC-DL-005 | Contextos isolados em named graphs |
| TC-DL-006 | Builder compõe ontologia base + contexto |
| TC-DL-007 | CRUD regras funciona com validações |
| TC-DL-008 | Validação sintaxe + consistência funciona |
| TC-DL-009 | Contexto e resultado estruturados corretamente |
| TC-DL-010 | Pipeline completo funciona end-to-end |
| TC-DL-011 | Validator integra com chain existente |
| TC-DL-012 | Log assíncrono não bloqueia transação |
| TC-DL-013 | Cache melhora performance > 10x |
| TC-DL-014 | Validação async não bloqueia thread principal |
| TC-DL-015 | Handler registra validações na chain |
| TC-DL-016 | Métricas expostas e corretas |
| TC-DL-017 | Feature flag habilita/desabilita corretamente |
| TC-DL-018 | Documentação clara com exemplos |

## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `BusinessRule`: 222 arquivo(s) encontrado(s) — ex.: ia-core-communication-service/target/classes/com/ia/core/communication/service/contatomensagem/validators/ContatoMensagemValidator.class
- `BusinessRuleChain`: 46 arquivo(s) encontrado(s) — ex.: ia-core-harness/.agents/skills/implementing-service-validator/SKILL.md
