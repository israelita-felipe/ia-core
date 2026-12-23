# Proposal: Auditoria de Acesso de Leitura (LgpdAuditAccess READ)

## Why

Hoje a cadeia de auditoria só é executada em escrita: `save` (insert/update) e `delete`. Operações de leitura
(`find` e `findAll`) não geram nenhum registro, embora `LgpdAuditAccess.OperationType.READ` já exista e seja
mapeado pelo `LgpdAuditService`. O usuário quer saber **quem listou quais itens** ao entrar em uma página e
**quem visualizou qual item**, mas apenas para entidades auditáveis por LGPD (DTOs anotados).

### Evidências

| # | Fato | Evidência |
|---|------|-----------|
| R1 | `find` executa autorização e busca, sem chain de auditoria | `ia-core-security-service/.../FindSecuredBaseService.java:48-71` |
| R2 | `findAll` executa autorização e busca, sem chain de auditoria | `ia-core-security-service/.../ListSecuredBaseService.java:37-42` |
| R3 | A chain só é executada em save e delete | `SaveSecuredBaseService.java:136-156`; `DeleteSecuredBaseService.java` (após exclusão) |
| R4 | `OperationType.READ` existe no contrato unificado e no enum LGPD | `ia-core-model/.../operation/OperationType.java:34`; `LgpdAuditAccess.java:128-135` |
| R5 | `LogOperationHandler` retorna `false` quando não há `newValue`/`oldValue`, interrompendo a chain antes do handler LGPD | `LogOperationHandler.java:71-86` |
| R6 | `LgpdAuditService.log` só detecta anotações a partir da instância do DTO (`newValue`/`oldValue`) | `LgpdAuditService.java:151-159` |
| R7 | `find`/`findAll` são `@TransactionalReadOnly`; uma escrita de auditoria na mesma transação seria inválida | `FindSecuredBaseService.java:48`; `ListSecuredBaseService.java:37` |

### Impacto

- Requisito de registro de operações de tratamento (LGPD Art. 37 / ROPA) incompleto: consultas de dados pessoais
  não deixam rastro de conformidade.
- Sem saber quem acessou o quê, não há resposta a incidentes nem comprovação de necessidade (minimização).
- A change é pré-requisito para qualquer relatório de acesso por titular/usuário.

## What Changes

- **Hook de leitura nos serviços seguros** (`FindSecuredBaseService.find` e `ListSecuredBaseService.findAll`):
  quando o DTO for anotado com LGPD, monta um `AuditContext` de `READ` e executa a `AuditHandlerChain`.
- **`AuditContext` com metadados de leitura**: `readScope` (`ITEM`/`LIST`), `affectedIds`, resolução da classe
  auditável por `entityType` (sem depender de uma instância do DTO).
- **`LogOperationHandler` para READ**: não grava trilha técnica duplicada e continua a chain para o handler LGPD.
- **`LgpdReadAuditService`**: escrita do registro LGPD em transação `REQUIRES_NEW` (a leitura é read-only),
  com modo de falha configurável (`LOG` padrão, `FAIL` estrito).
- **Agregação e truncamento**: `dataAffected` = `ids=[...] total=N` para listagem (limite configurável) e
  `id=Y` para item, respeitando o tamanho máximo do campo.
- **Guardas**: profundidade de leitura aninhada (audita só a chamada mais externa) e exclusão padrão dos tipos da
  própria infraestrutura de auditoria para evitar loop audit-of-audit.
- **Configuração**: `ia-core.lgpd.audit.read.enabled`, `failure-mode`, `max-ids`, `excluded-types`.
- **Testes e documentação**: unitários, integração e atualização de UC-090/RN-AUDIT-001/TC-AUDIT-001.

## Impact

- **Camadas afetadas**: `ia-core-security-service`, `ia-core-security-service-model`, `ia-core-security-model`
  (metadados), consumidores `ia-core-view`/`ia-core-rest` (herdam o comportamento via serviços seguros).
- **Compatibilidade**: sem mudança para DTOs não anotados; o comportamento de escrita permanece idêntico.
- **Fora de escopo**: auditoria de leitura de DTOs não anotados, exportação de acessos, UI de consulta (a view de
  LgpdAuditAccess já existe via UC-077), retenção/expurgo dos registros de acesso.
