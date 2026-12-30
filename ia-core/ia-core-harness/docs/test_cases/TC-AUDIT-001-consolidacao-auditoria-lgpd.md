# TC-AUDIT-001-consolidacao-auditoria-lgpd

## Identificador
TC-AUDIT-001

## Título
Consolidacao da auditoria LGPD na cadeia de handlers

## CDU Relacionado
UC-077 - Gerenciar Auditoria de Acesso a Dados Pessoais
UC-090 - Consolidacao da Auditoria LGPD na Cadeia de Handlers

## RN Relacionada
RN-AUDIT-001 - Consolidacao da escrita de auditoria LGPD na cadeia de handlers
RN-READ-AUDIT-EXIBICAO - Exibicao de operacoes de leitura na pagina de auditoria do usuario

## Descrição
Verificar que `LgpdAuditSaveHandler`/`LgpdAuditReadHandler` constroem `LgpdAuditAccessDTO` a partir do `AuditContext` com a guarda de anotacoes em `AbstractLgpdAuditHandler.buildRecord`, que `LgpdAuditService.log(dto)` persiste via `save(dto)` com correlacao ao `logOperationId`, que os servicos seguros usam `ContextBuilder` fluente com builder novo por contexto e que `AuditSink`/`AuditRecord` e suas implementacoes foram removidos. Leituras executam dois contextos (tecnico e LGPD).

## Pré-condições
- Modulo `ia-core-security-service` compilado
- `AuditHandlerChain` com handlers de `LogOperation` e `LgpdAuditSaveHandler`/`LgpdAuditReadHandler` registrados
- `LgpdAuditServiceConfig` com repositorio, mapper, searchRequestMapper, translator e validadores
- DTOs de teste anotados com `@LgpdPersonalData`/`@LgpdLegalBasis`
- `ContextBuilder` fluente com `create()`/`copy()` e `BaseSecuredService.newContextBuilder()`

## Dados de Teste
- DTO: `PessoaDTO` com campo `cpf` anotado `@LgpdPersonalData`
- DTO: `ComBaseLegalAnotadaDTO` com `@LgpdPersonalData` e `@LgpdLegalBasis(CONSENT)`
- DTO: `SemDadoPessoalDTO` sem anotacoes
- `AuditContext`: `newValue` preenchido, `userCode` "user-123", `logOperationId` 42, operacao INSERT, `timestamp` atual
- Servico seguro de leitura sobre entidade de teste e banco H2, com DTO anotado (`ReadAuditTestDTO`/`TestDTO`) e nao anotado (`SemAnotacaoTestDTO`), cuja funcionalidade e `READ_AUDIT_TESTE`
- Contextos de leitura montados por `newContextBuilder()` (trilha tecnica com `newValue = dto/page` e LGPD com `newValue = null`)

## Cenários de Teste

### Cenário de Sucesso - Handler delega ao servico
**Dado** um `AuditContext` com DTO anotado e `logOperationId` 42
**Quando** `LgpdAuditSaveHandler.handle(context)` e executado
**Então** `LgpdAuditService.log(dto)` e chamado uma vez
**E** o retorno e `true` para continuar a cadeia

### Cenário de Sucesso - Registro LGPD persistido e correlacionado
**Dado** um `AuditContext` com DTO anotado, `logOperationId` 42 e `userCode` "user-123"
**Quando** o handler processa o contexto
**Então** um `LgpdAuditAccessDTO` e salvo com `logOperationId` 42, `operacao` CREATE, `userId` "user-123" e `dataAffected` = canonical name do DTO
**E** o contexto fica marcado com `personalDataProcessing` e `lgpdProcessed`

### Cenário de Sucesso - Builder novo por contexto
**Dado** um `ContextBuilder` configurado com `UserDetailsConsumer` e usado previamente
**Quando** `copy()` e chamado e um novo contexto e construido
**Então** o builder copiado nao carrega `oldValue`/`newValue`/`entityType` do contexto anterior
**E** preserva o `UserDetailsConsumer` configurado

### Cenário de Sucesso - DTO sem anotacao LGPD
**Dado** um `AuditContext` com `SemDadoPessoalDTO`
**Quando** o handler executa
**Então** `buildRecord` retorna `null`, nenhum registro e persistido
**E** o contexto permanece nao marcado

### Cenário de Sucesso - Base legal anotada
**Dado** um DTO com `@LgpdLegalBasis(CONSENT)`
**Quando** o handler processa o contexto sem `legalBasis` explicita
**Então** o registro e salvo com `legalBasis` "CONSENT"

### Cenário de Sucesso - UserId derivado do mapa de detalhes
**Dado** um contexto sem `userCode` e com `USER_CODE_PARAMETER` "codigo-do-mapa"
**Quando** o handler processa o contexto
**Então** o registro e salvo com `userId` "codigo-do-mapa"

### Cenário de Sucesso - Fallbacks de dataAffected e executionContext
**Dado** um contexto sem `entityType` e sem `executionContext`
**Quando** `AbstractLgpdAuditHandler.buildRecord` monta o registro
**Então** `dataAffected` usa o simple name da classe auditavel
**E** `executionContext` usa o fallback `CrudSecuredBaseService`

### Cenário de Exceção - Falha na persistencia
**Dado** que o repositorio lanca `RuntimeException("DB error")` ao salvar
**Quando** o handler executa
**Então** a excecao e propagada para desfazer a transacao conjunto (entidade + logs)

### Cenário de Sucesso - Pipeline legado do LogOperationService removido
**Dado** o `LogOperationService` refatorado
**Quando** se procura por `logBeforeSave`, `logAfterSave`, `logBeforeDelete`, `logAfterDelete`, `logInsert`, `logUpdate`, `logDelete`, `setEvaluator`, `addOperationListener` ou `LogOperationEnum`
**Então** nenhuma declaracao ou chamador existe no codigo
**E** a trilha tecnica e gravada somente por `log(LogOperationDTO)`/`logRead(LogOperationDTO)`

### Cenário de Sucesso - Porta AuditSink removida
**Dado** o codigo-fonte compilado do reactor
**Quando** se procura por `AuditSink`, `AuditRecord`, `JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator` e `AuditSinkConfig`
**Então** nenhuma referencia e encontrada no codigo main
**E** nenhum `*ServiceConfig` declara `AuditSink`

### Cenário de Sucesso - Listagem de DTO anotado gera READ em dois contextos
**Dado** dois registros persistidos e um DTO anotado com `@LgpdPersonalData`/`@LgpdLegalBasis`
**Quando** `findAll(SearchRequestDTO)` de um servico seguro e executado
**Então** a cadeia e executada duas vezes: contexto tecnico com `newValue` = pagina e contexto LGPD com `newValue = null`
**E** `LogOperationListHandler` grava `LogOperation` READ com payload e seta `logOperationId`
**E** um `LgpdAuditAccess` com `operacao=READ` e gravado com `userId`, `dataAffected` = canonical name do DTO, `executionContext` = nome da funcionalidade (`READ_AUDIT_TESTE`) e `operationTimestamp` preenchidos
**E** o `logOperationId` do registro LGPD e igual ao do `LogOperation` tecnico

### Cenário de Sucesso - Item visualizado gera READ em dois contextos
**Dado** um registro persistido de DTO anotado
**Quando** `find(id)` do servico seguro e executado
**Então** a cadeia e executada duas vezes (tecnico com `newValue = dto`; LGPD com `newValue = null`)
**E** um `LgpdAuditAccess` READ e gravado com `dataAffected` = canonical name do DTO, `entityId = id`, `executionContext` = nome da funcionalidade e `logOperationId` correlacionado ao `LogOperation`

### Cenário de Sucesso - DTO nao anotado nao gera LGPD mas mantem LogOperation
**Dado** um DTO sem anotacoes LGPD
**Quando** `findAll`/`find` e executado
**Então** o contexto tecnico grava `LogOperation` READ com payload normalmente
**E** o contexto LGPD executa a cadeia mas nenhum `LgpdAuditAccess` e gravado

### Cenário de Sucesso - Pagina vazia usa tipo generico do DTO
**Dado** uma listagem sem registros para DTO anotado
**Quando** `findAll` e executado
**Então** `entityType` dos dois contextos e o canonical name do DTO generico do servico (ou da pagina, quando nao resolvivel)
**E** o registro LGPD e gravado com `dataAffected` igual a esse `entityType`

### Cenário de Sucesso - Falha na auditoria nao altera o resultado
**Dado** que a gravacao da auditoria lanca excecao
**Quando** `find`/`findAll` e executado
**Então** `BaseSecuredService.audit` registra o erro em log
**E** a leitura retorna o item/pagina normalmente

### Cenário de Sucesso - Leitura sem resultado ou pagina nula
**Dado** `find` sem resultado ou `findAll` com pagina nula
**Quando** o servico executa a leitura
**Então** nenhum contexto de auditoria e executado

### Cenário de Sucesso - READ commitado fora da transacao read-only
**Dado** uma consulta executada em transacao somente leitura cujo rollback externo e forcado
**Quando** a leitura de DTO anotado termina
**Então** o registro READ permanece commitado em `REQUIRES_NEW`

## Cenário de Teste

**Passos:**
1. Executar os testes unitarios de `LgpdAuditSaveHandler` e `LgpdAuditReadHandler` com `LgpdAuditService` mockado.
2. Executar os testes do `LgpdAuditService` com `LgpdAuditAccessRepository` mockado.
3. Executar os testes de leitura: `AuditContextReadTest`, `AuditContextCoverageTest`, `LogOperationReadHandlerTest`, `LogOperationHandlersTest`, `LgpdAuditSaveHandlerTest`, `LgpdAuditReadHandlerTest`, `LgpdAuditServiceReadTest`, `LgpdReadAuditServiceTest`, `SecuredBaseServiceReadAuditTest`, `LgpdReadAuditIntegrationTest`, `DefaultContextBuilderTest` e `ContextBuilderDefaultsTest`.
4. Executar os testes de mascaramento LGPD (`LgpdMasking*`, `LgpdMaskedValueSaveTest`, `LgpdGridMaskingConfigurerTest`, `LgpdMaskingRestTest`).
5. Compilar o reactor com `mvn -DskipTests compile` e rodar `mvn test -pl ia-core-security-service`.

**Resultado Esperado:**
Handler delega e persiste o DTO com correlacao; builder novo por contexto isola estado; leituras executam dois contextos com `dataAffected` canonico e transacao propria; falhas de auditoria sao logadas sem alterar a leitura; compilacao sem referencias a AuditSink ou `ReadAuditScope`.

## Validações Esperadas
- [ ] `AbstractLgpdAuditHandler` injeta `LgpdAuditService` e aplica guarda de anotacoes em `buildRecord` (RN-AUDIT-001)
- [ ] `LgpdAuditService.log(LgpdAuditAccessDTO)` usa `save(LgpdAuditAccessDTO)` (RN-AUDIT-001)
- [ ] `logOperationId` de correlacao preservado no registro LGPD (RN-AUDIT-001)
- [ ] Nenhuma escrita LGPD para DTO sem anotacao (RN-AUDIT-001)
- [ ] Falha de persistencia propaga excecao para rollback em escrita (RN-AUDIT-001)
- [ ] `ContextBuilder` com `create()`/`copy()` e sem `resolveUserName`/`resolveUserCode`/`newContext`/`readScope`/`affectedIds`/`dataAffected` (RN-AUDIT-001)
- [ ] Servicos seguros usam builder novo por contexto e nao contem logica de guarda/deduplicacao (RN-AUDIT-001)
- [ ] `AuditSink`/`AuditRecord` e implementacoes ausentes do codigo (RN-AUDIT-001)
- [ ] Nenhum `*ServiceConfig` declara `AuditSink` (RN-AUDIT-001)
- [ ] Chaves do mapa de detalhes centralizadas em `UserDetailsKeys` (RN-AUDIT-001)
- [ ] ROPA retorna `RopaReportDTO` e `findByLogOperationId` nao existe (RN-AUDIT-001)
- [ ] `LogOperationService` sem pipeline legado de listeners (RN-AUDIT-001)
- [ ] `INSERT`/`CREATED` mapeiam para `CREATE` na trilha tecnica (RN-AUDIT-001)
- [ ] `findAll`/`find` de DTO anotado executam dois contextos e gravam READ com `dataAffected` canonical name, `executionContext` da funcionalidade e `logOperationId` correlacionado (RN-AUDIT-001)
- [ ] DTO nao anotado grava `LogOperation` tecnico mas nao gera linha LGPD (RN-AUDIT-001)
- [ ] Resultado da leitura inalterado em todos os cenarios (RN-AUDIT-001)
- [ ] Registro READ commitado mesmo com a consulta em transacao somente leitura (RN-AUDIT-001)
- [ ] Falha na auditoria e logada sem interromper leitura/escrita (RN-AUDIT-001)
- [ ] `dataAffected` contem apenas canonical name/simple name do DTO, sem valores pessoais (RN-AUDIT-001)
- [ ] Pagina vazia usa tipo generico do DTO e pagina nula nao audita (RN-AUDIT-001)
- [ ] Testes do pacote `lgpd` e de mascaramento passam (RN-AUDIT-001)
## Rastreabilidade

Este caso de teste realiza os casos de uso **UC-077** e **UC-090** e valida as regras de negocio **RN-AUDIT-001** e **RN-READ-AUDIT-EXIBICAO**.

## Resultado Esperado

Todos os cenarios passam, com o handler delegando ao servico, builder novo por contexto, dois contextos de leitura e a porta `AuditSink` removida da base de codigo. Operacoes de leitura (READ) sao gravadas como `LogOperation` (payload) e `LgpdAuditAccess` (conformidade, quando anotado).

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.2 |
| Modulo | ia-core-security-service |
| Linked OpenSpec change | consolidacao-auditoria-lgpd; lgpd-read-access-audit; ia-core-auditoria-contexto-fluente |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
