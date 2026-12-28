# UC-111 - Auditar Operacoes de Leitura no LogOperation

## Identificador
UC-111

## Titulo
Auditar Operacoes de Leitura no LogOperation
## Objetivo

Caso de uso para modificar o `LogOperationHandler` de modo a gravar `LogOperation` tambem para operacoes de leitura (find/findAll), e ajustar os services `find`/`findAll` para montar o `AuditContext` de leitura, permitindo que a view de auditoria do usuario exiba todas as operacoes (incluindo leituras) a partir de `LogOperation`, sem depender de `LgpdAuditAccess`.

## Rastreabilidade
- Fonte: proposta de reavaliacao da decisao D-03 da change arquivada `2026-12-22-lgpd-read-access-audit`
- Artefato OpenSpec: change `ia-core-logoperation-read-audit`
- Documento AUP: este arquivo
- RN vinculados: RN-LOGOP-READ-001
- TC vinculados: TC-LOGOP-READ-001

## Atores
- Engenheiro de Software (modifica LogOperationHandler e services)
- Arquiteto (valida impacto na separacao entre trilha tecnica e conformidade LGPD)

## Pré-condições
- `LogOperationHandler` implementa `AuditHandler` e esta registrado na `AuditHandlerChain`
- `LogOperationService.log(AuditContext)` existente e funcional para escritas
- `AuditContext` com `operationType`, `entityType`, `entityId`, `userCode`, `userName`
- `FindSecuredBaseService.find(Long)` e `ListSecuredBaseService.findAll(SearchRequestDTO)` executam leituras seguras

## Pós-condições
- `LogOperationHandler` grava `LogOperation` para operacoes de leitura (READ) quando houver DTO no contexto
- `FindSecuredBaseService.find()` e `ListSecuredBaseService.findAll()` montam `AuditContext` com `operationType=READ`
- `LogOperationService.log()` lida com `READ` sem `oldValue` (apenas `newValue` ou nenhum)
- A view de auditoria do usuario exibe leituras a partir de `LogOperation`
- Projeto compila e testes de auditoria passam

## Fluxo principal
1. Usuario executa `find(id)` ou `findAll(request)` em um servico seguro
2. O service monta o `AuditContext` com `operationType=READ`, `entityType`, `entityId`, `userCode`, `userName`
3. `AuditHandlerChain` executa `LogOperationHandler`
4. `LogOperationHandler` detecta `READ`, grava `LogOperation` com `newValue` (DTO lido) ou sem payload, e seta `logOperationId`
5. A cadeia continua para `LgpdAuditHandler` (auditoria de conformidade LGPD inalterada)
6. A view de auditoria consulta `LogOperation` por `userCode` e exibe tambem as leituras

## Fluxos alternativos
- AF-1: `find` sem resultado (item inexistente) - nenhum `LogOperation` gravado para READ sem DTO
- AF-2: `findAll` com pagina vazia - nenhum `LogOperation` gravado para READ sem DTO
- AF-3: `LogOperationHandler` falha ao gravar READ - falha e logada, leitura prossegue (failure-mode=LOG)

## Fluxos de excecao
- EX-1: `AuditContext` nulo - `IllegalArgumentException`
- EX-2: falha na persistencia do `LogOperation` - excecao propaga, transacao desfeita

## Regras de negocio
- RN-LOGOP-READ-001: LogOperation grava operacoes de leitura (READ)

## Casos de teste
- TC-LOGOP-READ-001: LogOperation grava operacoes de leitura

## Nivel de confianca
🟡 INFERRED (proposta de mudanca de design; implementacao a ser validada)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-security-service, ia-core-security-service-model, ia-core-security-view |
| Linked OpenSpec change | ia-core-logoperation-read-audit |
