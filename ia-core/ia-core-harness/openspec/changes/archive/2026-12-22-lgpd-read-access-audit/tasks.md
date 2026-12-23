# Tasks: Auditoria de Acesso de Leitura (LgpdAuditAccess READ)

> Cada task é atômica e verificável. A referência AIUP ao final de cada linha aponta para os documentos canônicos
> que a task atualiza ou cobre.

## Fase 1: Contexto e cadeia de auditoria

- [x] T-010 Estender `AuditContext` com `readScope` (`ITEM`/`LIST`), `affectedIds` e `resolveAuditClass()` (usa `newValue`/`oldValue` ou `entityType` via `Class.forName` com cache `ConcurrentHashMap`), com testes de resolução e de tipo desconhecido. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-011 Ajustar `LogOperationHandler`: quando `operationType` for `READ`, não gravar `LogOperation` e retornar `true` para a chain continuar até o `LgpdAuditHandler`; teste provando que o handler LGPD é executado em READ. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-012 Ajustar `LgpdAuditService.log` para detectar anotações a partir de `entityType` quando não houver instância do DTO e mapear `OperationType.READ` para `LgpdAuditAccess.OperationType.READ`, com testes. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-013 Criar `LgpdReadAuditService.logRead(AuditContext)` com `@Transactional(propagation = REQUIRES_NEW, readOnly = false)`, `failure-mode` (`LOG`/`FAIL`) e métrica de duração/falha; testes de commit fora de transação read-only e de cada modo de falha. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-014 Criar `ReadAuditScope` (ThreadLocal de profundidade + conjunto de deduplicação por request) com `open()/close()` em try-finally e testes de chamada aninhada e repetida. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)

**Gate 1:** cadeia executa em READ sem gravar `LogOperation`; registro LGPD READ é persistido em transação própria.

## Fase 2: Hooks de leitura

- [x] T-020 Implementar o hook de auditoria em `FindSecuredBaseService.find(Long)`: após obter DTO não nulo e anotado, montar contexto READ `ITEM` e executar a chain, preservando o retorno. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-021 Implementar o hook de auditoria em `ListSecuredBaseService.findAll(SearchRequestDTO)`: após obter a `Page`, agregar ids + total, montar contexto READ `LIST` e executar a chain, preservando a página retornada. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-022 Criar `LgpdReadAuditSupport` para montar o contexto de leitura: operação `READ`, `executionContext` (`<Servico>#find|findAll`), `dataAffected` truncado (`ids=[...] total=N` / `id=Y`), `sourceIp` quando disponível e `userId` pelo `ContextBuilder`. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-023 Criar testes unitários dos hooks: DTO anotado audita, DTO não anotado não audita, `find` nulo não audita, ids truncados no limite e resultado de leitura inalterado. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)

**Gate 2:** listagem e item auditados, somente para DTOs anotados, com retorno intacto.

## Fase 3: Configuração, exclusões e guardas

- [x] T-030 Criar `LgpdReadAuditProperties` (`ia-core.lgpd.audit.read.*`: `enabled=true`, `failure-mode=LOG`, `max-ids=50`, `excluded-types`) com validação e defaults. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-031 Excluir por padrão os DTOs da infraestrutura de auditoria (`LgpdAuditAccessDTO`, `LgpdConsentDTO`, `LogOperationDTO` e derivados) e criar teste anti-loop provando que listar a auditoria não gera novo registro READ. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-032 Criar testes de guarda: chamada aninhada gera um registro, leitura repetida na mesma requisição é deduplicada e `excluded-types` customizada é respeitada. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)

**Gate 3:** nenhuma recursão/loop e configuração efetiva.

## Fase 4: Integração

- [x] T-040 Criar teste de integração com banco de teste provando linhas `LgpdAuditAccess` READ para `findAll` e `find`, com `userId`, `dataAffected`, `executionContext` e `operationTimestamp` preenchidos. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-041 Criar teste de integração provando que DTO não anotado não gera linha LGPD. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-042 Criar teste de integração dos modos de falha (`LOG` não interrompe, `FAIL` propaga) e de `enabled=false`. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-043 Criar teste de integração provando que o registro READ é commitado mesmo quando a consulta roda em transação read-only. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)

**Gate 4:** comportamento observável no banco conforme a spec.

## Fase 5: Documentação e fechamento

- [x] T-050 Atualizar UC-090 com o fluxo de auditoria de leitura (listagem e item) e as guardas. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-051 Atualizar RN-AUDIT-001 com os critérios de READ, transação própria, modos de falha e privacidade do registro. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-052 Atualizar TC-AUDIT-001 com os cenários de leitura (listagem, item, não anotado, falha, desligado, exclusão anti-loop). [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)
- [x] T-053 Executar os testes dos módulos afetados e registrar a evidência no `state.json` ao concluir a change. [UC-090](docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md) [RN-AUDIT-001](docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md) [TC-AUDIT-001](docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md)

**Gate 5 (Definition of Done):** Fases 1-4 concluídas, testes verdes, documentação AIUP atualizada e nenhum
comportamento alterado com `enabled=false`.

> Nota de rastreabilidade: T-041, T-042 e T-043 são variações dos mesmos cenários de TC-AUDIT-001 e seguem a
> referência da Fase 4. A referência canônica repetida em cada linha é exigida pelo gate de prontidão do harness.
