# Design: Gravar operacoes de leitura (READ) no LogOperation

## Visao Geral

Modificar `LogOperationHandler` para gravar `LogOperation` para operacoes de leitura, e ajustar os services `find`/`findAll` para montar o `AuditContext` de leitura.

## Mudanca 1: LogOperationHandler

### Local
`ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LogOperationHandler.java`

### O que muda
Remover o early-return para `READ` (linhas 82-85). Para operacoes de leitura:
- `oldValue` = null
- `newValue` = DTO lido (quando disponível)
- `LogOperationService.log(context)` e chamado, gravando `LogOperation` com `operation=READ`

### Assinatura inalterada
```java
@Override
public <D extends Serializable> boolean handle(AuditContext<D> context)
```

## Mudanca 2: LogOperationService

### Local
`ia-core-security-service/src/main/java/com/ia/core/security/service/log/operation/LogOperationService.java`

### O que muda
O método `log(AuditContext<D>)` ja constrói `LogOperationDTO` com `oldValue`/`newValue`. Para `READ`:
- `oldValue` = null (nao ha valor anterior em leitura)
- `newValue` = DTO lido (quando disponível)
- `operation` mapeado para `OperationEnum.READ` (ja suportado no `mapOperationType`)

Nenhuma mudanca necessaria no `mapOperationType` — ja mapeia `OperationType.READ` → `OperationEnum.READ`.

## Mudanca 3: FindSecuredBaseService

### Local
`ia-core-security-service/src/main/java/com/ia/core/security/service/FindSecuredBaseService.java`

### O que muda
No método `find(Long id)` / `find(SearchRequestDTO)`, apos obter o DTO resultado, montar `AuditContext` com:
- `operationType=READ`
- `entityType` = canonical name do DTO
- `entityId` = id do registro
- `newValue` = DTO lido
- `userCode`/`userName` via `ContextBuilder`

Executar `AuditHandlerChain` com o contexto.

## Mudanca 4: ListSecuredBaseService

### Local
`ia-core-security-service/src/main/java/com/ia/core/security/service/ListSecuredBaseService.java`

### O que muda
No método `findAll(SearchRequestDTO)`, apos obter a pagina, montar `AuditContext` com:
- `operationType=READ`
- `entityType` = canonical name do DTO da pagina
- `newValue` = pagina (ou primeiro elemento)
- `userCode`/`userName` via `ContextBuilder`

Executar `AuditHandlerChain` com o contexto.

## Relacao com LgpdAuditHandler

A auditoria de conformidade LGPD continua inalterada:
- `LgpdAuditHandler` grava `LgpdAuditAccess` com `operacao=READ` quando houver dado pessoal
- `LogOperationHandler` grava `LogOperation` para TODAS as leituras (independentemente de dado pessoal)
- Ambos coexistem; `LogOperation` e trilha tecnica, `LgpdAuditAccess` e conformidade LGPD

## Testes

### Unitarios
- `LogOperationHandlerReadTest` (atualizar): verificar que READ grava LogOperation
- `LogOperationHandlerTest`: adicionar cenario de READ com DTO

### Integracao
- `SecuredBaseServiceReadAuditTest`: verificar que find/findAll geram LogOperation READ
- View test: verificar que pagina de auditoria exibe leituras

## Rastreabilidade

| Artefato | Referencia |
|----------|------------|
| UC | UC-111 |
| RN | RN-LOGOP-READ-001 |
| TC | TC-LOGOP-READ-001 |
