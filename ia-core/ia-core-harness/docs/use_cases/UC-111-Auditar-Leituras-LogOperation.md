# UC-111 - Auditar Operacoes de Leitura no LogOperation

## Identificador
UC-111

## Titulo
Auditar Operacoes de Leitura no LogOperation
## Objetivo

Usar `LogOperationReadHandler`/`LogOperationListHandler` para gravar `LogOperation` tambem para operacoes de leitura (find/findAll), com os services `find`/`findAll` montando o `AuditContext` tecnico com `operationType=READ` e payload, executando a cadeia em dois contextos (tecnico `LogOperation` e conformidade LGPD com `newValue = null`), permitindo que a view de auditoria do usuario exiba todas as operacoes a partir de `LogOperation`.

## Rastreabilidade
- Fonte: proposta de reavaliacao da decisao D-03 da change arquivada `2026-12-22-lgpd-read-access-audit`
- Artefato OpenSpec: changes `ia-core-logoperation-read-audit` e `ia-core-auditoria-contexto-fluente`
- Documento AUP: este arquivo
- RN vinculados: RN-LOGOP-READ-001
- TC vinculados: TC-LOGOP-READ-001

## Atores
- Engenheiro de Software (modifica handlers de LogOperation e services)
- Arquiteto (valida impacto na separacao entre trilha tecnica e conformidade LGPD)

## Pré-condições
- `LogOperationReadHandler` e `LogOperationListHandler` implementam `AuditHandler` e estao registrados na `AuditHandlerChain`
- `LogOperationService.log(LogOperationDTO)` e `logRead(LogOperationDTO)` existentes e funcionais
- `AuditContext` com `operationType`, `entityType`, `entityId`, `newValue`, `userCode`, `userName`
- `FindSecuredBaseService.find(Long)` e `ListSecuredBaseService.findAll(SearchRequestDTO)` executam leituras seguras e usam `ContextBuilder` fluente (`newContextBuilder()`)

## Pós-condições
- `FindSecuredBaseService.find()` e `ListSecuredBaseService.findAll()` executam a cadeia duas vezes: um contexto tecnico `LogOperation` (`newValue = dto/pagina`) e um contexto LGPD (`newValue = null`, mesmo `entityType` canonical name do DTO, com `logOperationId` propagado do tecnico)
- `LogOperationReadHandler`/`LogOperationListHandler` gravam `LogOperation` para `READ` somente quando houver DTO/pagina no contexto (`newValue != null`) e o tipo resolvido for compativel
- `LogOperationService.logRead()` lida com `operation=READ` sem `oldValue`
- `LogOperationService.log()` nao e usado para READ; a trilha tecnica de leitura usa `logRead()`
- A view de auditoria do usuario exibe leituras a partir de `LogOperation`
- Projeto compila e testes de auditoria passam

## Fluxo principal
1. Usuario executa `find(id)` ou `findAll(request)` em um servico seguro
2. O service resolve o DTO auditavel (classe do item ou tipo generico do servico para pagina vazia) e monta o contexto tecnico com `newContextBuilder()`: `operationType=READ`, `entityType` = canonical name do DTO, `entityId`, `newValue` = DTO/pagina e `executionContext = getFunctionalityTypeName()`
3. `AuditHandlerChain` executa `LogOperationReadHandler` ou `LogOperationListHandler`
4. O handler de READ constroi `LogOperationDTO` com `newValue` (DTO lido/pagina), persiste via `logRead(dto)` e seta `logOperationId` no contexto
5. O service monta o contexto LGPD com outro builder novo (`newValue = null`, mesmo `entityType`, `logOperationId` propagado) e executa a cadeia; `LgpdAuditReadHandler` grava o registro de conformidade quando o DTO e anotado
6. A view de auditoria consulta `LogOperation` por `userCode` e exibe tambem as leituras

## Fluxos alternativos
- AF-1: `find` sem resultado (item inexistente) - nenhum contexto e executado e nenhum `LogOperation` e gravado para READ sem DTO
- AF-2: `findAll` com pagina nula - nenhum contexto e executado; pagina vazia usa o tipo generico do DTO e grava o payload da pagina
- AF-3: `newValue == null` no contexto tecnico - o handler de READ retorna sem gravar e a cadeia continua
- AF-4: handler de READ falha ao gravar - `BaseSecuredService.audit` registra o erro em log e a leitura prossegue
- AF-5: leitura de DTO nao anotado - a trilha tecnica `LogOperation` e gravada normalmente; o contexto LGPD nao persiste registro

## Fluxos de excecao
- EX-1: `AuditContext` nulo - tratado por `BaseSecuredService.audit` (nao executa) ou `IllegalArgumentException` quando chamado diretamente em handler LGPD
- EX-2: falha na persistencia do `LogOperation` - excecao capturada por `BaseSecuredService.audit`, logada, leitura prossegue

## Regras de negocio
- RN-LOGOP-READ-001: LogOperation grava operacoes de leitura (READ)

## Casos de teste
- TC-LOGOP-READ-001: LogOperation grava operacoes de leitura

## Nivel de confiança
🟢 CONFIRMED (baseado no codigo implementado e nos testes)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.1 |
| Modulo | ia-core-security-service, ia-core-security-service-model, ia-core-security-view |
| Linked OpenSpec change | ia-core-logoperation-read-audit; ia-core-auditoria-contexto-fluente |
