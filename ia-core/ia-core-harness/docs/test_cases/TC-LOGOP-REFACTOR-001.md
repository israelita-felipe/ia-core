# TC-LOGOP-REFACTOR-001

## Identificador
TC-LOGOP-REFACTOR-001

## Título
Refatoração de LogOperationService e handlers de auditoria

## CDU Relacionado
UC-114 - Refatoração de LogOperationService e Handlers de Auditoria

## RN Relacionada
RN-LOGOP-REFACTOR-001 - Separação de responsabilidades entre LogOperationService e handlers

## Descrição
Verificar que `LogOperationService` persiste `LogOperationDTO` sem conhecer `AuditContext`, que os handlers constroem o DTO com máscara LGPD e `sourceIp`, e que `logRead` preserva transação independente.

## Pré-condições
- Módulos `ia-core-security-service` e `ia-core-security-service-model` compilados
- `AuditHandlerChain` configurada com os 4 handlers concretos

## Dados de Teste
- `AuditContext` com `operationType=CREATE`, `sourceIp="192.0.2.1"`, `newValue` com campo sensível
- `AuditContext` com `operationType=READ`, `sourceIp="192.0.2.2"`, `newValue` preenchido e `oldValue=null`
- `AuditContext` com `operationType=LIST` e `DELETE`

## Cenários de Teste

### Cenário de Sucesso - Service recebe apenas LogOperationDTO
**Dado** `LogOperationService` injetado via `LogOperationServiceConfig`
**Quando** `log(LogOperationDTO)` é invocado
**Então** `save(dto)` persiste o registro e retorna o DTO salvo
**E** nenhuma referência a `AuditContext` participa da persistência

### Cenário de Sucesso - Handler constrói DTO e propaga sourceIp
**Dado** um `AuditContext` com `sourceIp` e `newValue` com campo LGPD
**Quando** o handler de `Save`/`Delete`/`Read`/`List` executa `handle(context)`
**Então** `LogOperationDTO` é construído com `sourceIp` e valores serializados com máscara LGPD
**E** `LogOperationService.log` ou `logRead` é chamado conforme a operação

### Cenário de Sucesso - Leitura em transação independente
**Dado** um `AuditContext` com `operationType=READ`
**Quando** `LogOperationService.logRead(dto)` é invocado
**Então** a gravação ocorre com `@TransactionalWriteIndependent`
**E** o teste `LogOperationHandlerReadTest` passa sem `oldValue`

### Cenário de Sucesso - Ausência de legado em LgpdAuditService
**Dado** `LgpdAuditService` com `log(LgpdAuditAccessDTO)` como único ponto de escrita
**Quando** a API pública do serviço é inspecionada
**Então** não existem `log(AuditContext)`, `buildRecord(AuditContext)` nem métodos `@Deprecated`
**E** todos os chamadores e testes usam `log(LgpdAuditAccessDTO)`

### Cenário de Sucesso - Handler LGPD refatorado com o mesmo padrão
**Dado** `AbstractLgpdAuditHandler`, `LgpdAuditSaveHandler` e `LgpdAuditReadHandler` registrados na `AuditHandlerChain`
**Quando** um `AuditContext` de escrita ou leitura de DTO anotado com `@LgpdPersonalData` é processado
**Então** `LgpdAuditAccessDTO` é construído pelo handler com `logOperationId`, `sourceIp` e base legal inferida
**E** `LgpdAuditService.log(dto)` ou `LgpdReadAuditService.logRead(dto)` persiste o registro sem conhecer `AuditContext`

### Cenário de Sucesso - Guarda anti-duplicação de leitura
**Dado** um contexto READ com `newValue != null` originado de `auditReadLogOperation`/`auditReadLogList`
**Quando** `LgpdAuditReadHandler.handle(context)` é executado
**Então** nenhum `LgpdAuditAccess` adicional é gravado
**E** a cadeia continua normalmente

## Validações Esperadas
- [ ] `LogOperationService` não expõe `log(AuditContext)` nem `logRead(AuditContext)` (RN-LOGOP-REFACTOR-001)
- [ ] `AbstractLogOperationHandler` centraliza máscara LGPD, mapeamento e persistência (RN-LOGOP-REFACTOR-001)
- [ ] `sourceIp` propagado em todos os handlers (RN-LOGOP-REFACTOR-001)
- [ ] `logRead` anotado com `@TransactionalWriteIndependent` (RN-LOGOP-REFACTOR-001)
- [ ] `LogOperationHandler` removido integralmente, sem `@Deprecated` nem shim de compatibilidade (RN-LOGOP-REFACTOR-001)
- [ ] `mvn test -pl ia-core-security-service`: 586 testes passando (RN-LOGOP-REFACTOR-001)
- [ ] `AbstractLgpdAuditHandler`, `LgpdAuditSaveHandler` e `LgpdAuditReadHandler` separam construção de persistência, com `LgpdAuditHandler` e `handleIfPersonalData` removidos (RN-LOGOP-REFACTOR-001)
- [ ] Nenhuma classe ou método `@Deprecated` de auditoria permanece; Javadoc, testes e specs atualizados (RN-LOGOP-REFACTOR-001)
- [ ] `REQUIRES_NEW`, métricas e modo de falha `LOG`/`FAIL` preservados em `LgpdReadAuditService` (RN-LOGOP-REFACTOR-001)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-114** e valida a regra de negócio **RN-LOGOP-REFACTOR-001**.

## Nível de confiança
🟢 CONFIRMED (implementado em `88852f06`)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Linked OpenSpec change | ia-core-logoperation-service-refactor |
