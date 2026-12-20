# RN-OPERACAO-004-Remocao-Interface-Operation

## Visao Geral
Define a regra de negocio para remover a interface `Operation` (ia-core-security-model), consolidando o contrato de tipo de operacao em `OperationType` (ia-core-model).

## Referencia
- **CDU**: UC-089 (Remocao Interface Operation)
- **Service**: `ia-core-security-model`, `ia-core-security-service`
- **Modulo**: `ia-core-security-model` (OperationEnum, Operation), `ia-core-security-service` (SecurityValueObjectContractTest)
- **Regra**: OPERACAO-004

## Regra

### OPERACAO-004 - Remocao de interface Operation redundante
- **Nome**: Remocao de interface Operation redundante
- **Descricao**: Garante que a interface `Operation` seja removida do codigo, pois seu unico metodo `value()` ja existe em `OperationType`. `OperationEnum` passa a implementar apenas `OperationType`.
- **Severidade**: MEDIA
- **Referencia CDU**: UC-089-Remocao-Interface-Operation

## Critérios
- `OperationEnum` implementa apenas `OperationType` (nao mais `Operation`)
- Arquivo `Operation.java` removido do repositorio
- `SecurityValueObjectContractTest.deveImplementarOperation` atualizado para `isInstanceOf(OperationType.class)`
- `OperationEnum` continua expondo o metodo `value()` via `OperationType`
- Projeto compila e todos os testes passam (minimo 85% cobertura conforme ADR-012)

## Padrao de implementacao
A remocao e feita deletando a interface `Operation.java` e removendo `implements Operation` do `OperationEnum`. Como `OperationType` ja declara `String value()`, nao ha perda de funcionalidade.

## Referencias
- Interface: `com.ia.core.model.operation.OperationType`
- Enum: `com.ia.core.security.model.functionality.OperationEnum`
- Classe de teste: `com.ia.core.security.model.SecurityValueObjectContractTest`
- Nivel de confianca: 🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-security-model, ia-core-security-service |
| Linked OpenSpec change | remocao-interface-operation |
