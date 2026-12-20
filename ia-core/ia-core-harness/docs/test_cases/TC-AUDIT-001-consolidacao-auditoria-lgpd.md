# TC-AUDIT-001-consolidacao-auditoria-lgpd

## Identificador
TC-AUDIT-001

## Título
Consolidacao da auditoria LGPD na cadeia de handlers

## CDU Relacionado
UC-090 - Consolidacao da Auditoria LGPD na Cadeia de Handlers

## RN Relacionada
RN-AUDIT-001 - Consolidacao da escrita de auditoria LGPD na cadeia de handlers

## Descrição
Verificar que o `LgpdAuditHandler` apenas delega ao `LgpdAuditService`, que o servico processa o `AuditContext`, persiste o `LgpdAuditAccessDTO` via `save(dto)` com correlacao ao `logOperationId` e que `AuditSink`/`AuditRecord` e suas implementacoes foram removidos.

## Pré-condições
- Modulo `ia-core-security-service` compilado
- `AuditHandlerChain` com `LogOperationHandler` e `LgpdAuditHandler` registrados
- `LgpdAuditServiceConfig` com repositorio, mapper, searchRequestMapper, translator e validadores
- DTOs de teste anotados com `@LgpdPersonalData`/`@LgpdLegalBasis`

## Dados de Teste
- DTO: `PessoaDTO` com campo `cpf` anotado `@LgpdPersonalData`
- DTO: `ComBaseLegalAnotadaDTO` com `@LgpdPersonalData` e `@LgpdLegalBasis(CONSENT)`
- DTO: `SemDadoPessoalDTO` sem anotacoes
- `AuditContext`: `newValue` preenchido, `userId` "user-123", `logOperationId` 42, operacao INSERT, `timestamp` atual

## Cenários de Teste

### Cenário de Sucesso - Handler delega ao servico
**Dado** um `AuditContext` com DTO anotado e `logOperationId` 42
**Quando** `LgpdAuditHandler.handle(context)` e executado
**Então** `LgpdAuditService.log(context)` e chamado uma vez
**E** o retorno e `true` para continuar a cadeia

### Cenário de Sucesso - Registro LGPD persistido e correlacionado
**Dado** um `AuditContext` com DTO anotado, `logOperationId` 42 e `userId` "user-123"
**Quando** o servico processa o contexto
**Então** um `LgpdAuditAccessDTO` e salvo com `logOperationId` 42, `operacao` CREATE e `userId` "user-123"
**E** o contexto fica marcado com `personalDataProcessing` e `lgpdProcessed`

### Cenário de Sucesso - DTO sem anotacao LGPD
**Dado** um `AuditContext` com `SemDadoPessoalDTO`
**Quando** o handler executa
**Então** nenhum registro e persistido
**E** o contexto permanece nao marcado

### Cenário de Sucesso - Base legal anotada
**Dado** um DTO com `@LgpdLegalBasis(CONSENT)`
**Quando** o servico processa o contexto sem `legalBasis` explicita
**Então** o registro e salvo com `legalBasis` "CONSENT"

### Cenário de Sucesso - UserId derivado do mapa de detalhes
**Dado** um contexto sem `userId` e com `USER_CODE_PARAMETER` "codigo-do-mapa"
**Quando** o servico processa o contexto
**Então** o registro e salvo com `userId` "codigo-do-mapa"

### Cenário de Exceção - Falha na persistencia
**Dado** que o repositorio lanca `RuntimeException("DB error")` ao salvar
**Quando** o handler executa
**Então** a excecao e propagada para desfazer a transacao conjunto (entidade + logs)

### Cenário de Sucesso - Pipeline legado do LogOperationService removido
**Dado** o `LogOperationService` refatorado
**Quando** se procura por `logBeforeSave`, `logAfterSave`, `logBeforeDelete`, `logAfterDelete`, `logInsert`, `logUpdate`, `logDelete`, `setEvaluator`, `addOperationListener` ou `LogOperationEnum`
**Então** nenhuma declaracao ou chamador existe no codigo
**E** a trilha tecnica e gravada somente por `log(AuditContext)`

### Cenário de Sucesso - Porta AuditSink removida
**Dado** o codigo-fonte compilado do reactor
**Quando** se procura por `AuditSink`, `AuditRecord`, `JdbcLogOperationAuditSink`, `LgpdAuditSinkDecorator` e `AuditSinkConfig`
**Então** nenhuma referencia e encontrada no codigo main
**E** nenhum `*ServiceConfig` declara `AuditSink`

## Cenário de Teste

**Passos:**
1. Executar os testes unitarios do `LgpdAuditHandler` com `LgpdAuditService` mockado.
2. Executar os testes do `LgpdAuditService` com `LgpdAuditAccessRepository` mockado.
3. Compilar o reactor com `./mvnw -DskipTests compile`.

**Resultado Esperado:**
Handler apenas delega; servico persiste o DTO com correlacao; compilacao do reactor sem referencias a AuditSink.

## Validações Esperadas
- [ ] `LgpdAuditHandler` injeta `LgpdAuditService` (RN-AUDIT-001)
- [ ] `LgpdAuditService.log(AuditContext)` usa `save(LgpdAuditAccessDTO)` (RN-AUDIT-001)
- [ ] `logOperationId` de correlacao preservado no registro LGPD (RN-AUDIT-001)
- [ ] Nenhuma escrita LGPD para DTO sem anotacao (RN-AUDIT-001)
- [ ] Falha de persistencia propaga excecao para rollback (RN-AUDIT-001)
- [ ] `AuditSink`/`AuditRecord` e implementacoes ausentes do codigo (RN-AUDIT-001)
- [ ] Nenhum `*ServiceConfig` declara `AuditSink` (RN-AUDIT-001)
- [ ] Chaves do mapa de detalhes centralizadas em `UserDetailsKeys` (RN-AUDIT-001)
- [ ] ROPA retorna `RopaReportDTO` e `findByLogOperationId` nao existe (RN-AUDIT-001)
- [ ] `LogOperationService` sem pipeline legado de listeners (RN-AUDIT-001)
- [ ] `INSERT`/`CREATED` mapeiam para `CREATE` na trilha tecnica (RN-AUDIT-001)
- [ ] Testes do pacote `lgpd` passam (RN-AUDIT-001)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-090** e valida a regra de negocio **RN-AUDIT-001**.

## Resultado Esperado
Todos os cenarios passam, com o handler delegando ao servico e a porta `AuditSink` removida da base de codigo.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-security-service |
| Linked OpenSpec change | consolidacao-auditoria-lgpd |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
