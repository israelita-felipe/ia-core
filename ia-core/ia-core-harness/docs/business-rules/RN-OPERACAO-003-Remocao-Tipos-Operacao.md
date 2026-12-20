# RN-OPERACAO-003-Remocao-Tipos-Operacao

## Visao Geral
Define a regra de negocio para remover a enum `CrudOperationType` (ia-core-service) e a interface `EventType` (ia-core-service), consolidando todos os tipos de operacao em `OperationType` (ia-core-model) e `OperationEnum` (ia-core-security-model).

## Referencia
- **CDU**: UC-088 (Remocao CrudOperationType e EventType)
- **Service**: `ia-core-service`, `ia-core-security-model`
- **Modulo**: `ia-core-service` (CrudBaseService), `ia-core-security-model` (OperationEnum)
- **Regra**: OPERACAO-003

## Regra

### OPERACAO-003 - Remocao de tipos de operacao redundantes
- **Nome**: Remocao de tipos de operacao redundantes
- **Descricao**: Garante que `CrudOperationType` e `EventType` sejam removidos do codigo, mantendo apenas `OperationType` como interface unificada e `OperationEnum` como a unica implementacao de enum para valores de operacao de seguranca.
- **Severidade**: MEDIA
- **Referencia CDU**: UC-088-Remocao-CrudOperationType-EventType

## Critérios
- `CrudBaseService.afterDelete` usa `OperationEnum.DELETE` em vez de `CrudOperationType.DELETED`
- Arquivo `CrudOperationType.java` removido do repositorio
- Arquivo `EventType.java` removido do repositorio
- Arquivo `CrudOperationTypeTest.java` removido do repositorio
- Arquivo `EventTypeTest.java` removido do repositorio
- Todos os testes que usavam `CrudOperationType` atualizados para `OperationEnum`
- `OperationEnum` continua implementando `Operation` e `OperationType`
- Projeto compila e todos os testes passam (minimo 85% cobertura conforme ADR-012)

## Padrao de implementacao
A remocao e feita deletando os arquivos de tipos redundantes e atualizando todas as referencias para usar `OperationEnum` diretamente, que ja implementa `OperationType`.

## Referencias
- Interface: `com.ia.core.model.operation.OperationType`
- Enum: `com.ia.core.security.model.functionality.OperationEnum`
- Classe: `com.ia.core.service.CrudBaseService`
- Nivel de confianca: 🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-service, ia-core-security-model |
| Linked OpenSpec change | remocao-crudoperationtype-evento-type |
