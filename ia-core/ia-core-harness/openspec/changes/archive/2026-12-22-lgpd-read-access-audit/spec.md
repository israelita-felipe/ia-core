# Spec: Auditoria de Acesso de Leitura (LgpdAuditAccess READ)

## Resumo Executivo

Estende a cadeia de auditoria existente para operações de leitura: ao listar uma página ou visualizar um item de
um DTO auditável por LGPD, um registro `LgpdAuditAccess` com operação `READ`, usuário, ids afetados e contexto de
execução é gravado. A escrita ocorre em transação separada (`REQUIRES_NEW`), com modo de falha configurável, guardas
de recursão e exclusão dos tipos da própria auditoria.

## Escopo

### Incluído

- Hook de auditoria em `FindSecuredBaseService.find` e `ListSecuredBaseService.findAll`.
- `AuditContext` com `readScope` (`ITEM`/`LIST`), `affectedIds` e resolução de classe por `entityType`.
- `LogOperationHandler` tratando `READ` sem gravar trilha técnica e sem interromper a chain.
- `LgpdReadAuditService` com `REQUIRES_NEW` e modos `LOG`/`FAIL`.
- `ReadAuditScope` (profundidade e deduplicação por request).
- `dataAffected` agregado (`ids=[...] total=N` / `id=Y`) com truncamento.
- Exclusão padrão dos tipos da infraestrutura de auditoria.
- Propriedades `ia-core.lgpd.audit.read.*`.
- Testes unitários e de integração; atualização de UC-090/RN-AUDIT-001/TC-AUDIT-001.

### Não Incluído

- Auditoria de leitura de DTOs não anotados.
- UI de consulta de acessos (já existe para LgpdAuditAccess).
- Retenção/expurgo dos registros.
- Auditoria assíncrona.
- Exportação de acessos.

## Requisitos

### REQ-READ-AUDIT-001 - Listagem auditada

- **Dado** um DTO anotado com `@LgpdPersonalData`/`@LgpdLegalBasis`, **quando** `findAll` retorna uma página,
  **então** um `LgpdAuditAccess` com `operacao=READ` é gravado com `dataAffected` contendo os ids (limitados) e o total.

### REQ-READ-AUDIT-002 - Item auditado

- **Dado** um DTO anotado, **quando** `find(id)` retorna um item, **então** um `LgpdAuditAccess` com `operacao=READ`
  é gravado com `dataAffected=id=<id>`.

### REQ-READ-AUDIT-003 - Apenas DTOs anotados

- DTO não anotado não gera registro LGPD nem custo relevante (scanner cacheado).

### REQ-READ-AUDIT-004 - Sem alteração do retorno

- O valor retornado por `find`/`findAll` é idêntico ao de hoje; a auditoria não altera a página nem o item.

### REQ-READ-AUDIT-005 - Transação própria

- A escrita de auditoria de leitura ocorre em `REQUIRES_NEW`, fora da transação `readOnly` da consulta.

### REQ-READ-AUDIT-006 - Modo de falha

- `LOG` (default): falha é registrada em log/métrica e a leitura continua.
- `FAIL`: a falha propaga e a leitura falha.

### REQ-READ-AUDIT-007 - Guardas

- Chamadas aninhadas geram no máximo um registro (a mais externa).
- A mesma leitura repetida na mesma requisição é deduplicada.
- Tipos da infraestrutura de auditoria são excluídos por padrão.

### REQ-READ-AUDIT-008 - Configuração

- `ia-core.lgpd.audit.read.enabled` (default `true`), `failure-mode` (`LOG`), `max-ids` (`50`), `excluded-types`.
- Desligar restaura o comportamento anterior.

### REQ-READ-AUDIT-009 - Conteúdo do registro

- `userId`, `operacao=READ`, `dataAffected`, `legalBasis` (anotação ou default), `executionContext`, `sourceIp`
  (quando disponível) e `operationTimestamp`.

### REQ-READ-AUDIT-010 - Privacidade

- Nenhum valor de campo pessoal é gravado em `dataAffected`; apenas ids e contagem.

## Arquitetura

```
find/findAll (serviços seguros)
      │  ReadAuditScope (outermost)
      ▼
LgpdAnnotationScanner.hasAny(tipo)?
      │ sim
      ▼
AuditContext(READ, ITEM|LIST, ids, execução)
      ▼
AuditHandlerChain
      ├─ LogOperationHandler  (READ: não grava, retorna true)
      └─ LgpdAuditHandler ──► LgpdReadAuditService (@Transactional REQUIRES_NEW)
                                   └─► LgpdAuditAccess(READ)
```

## Regras de Negócio

| ID | Descrição | Vínculo |
|----|-----------|---------|
| RN-AUDIT-001 | Consolidar a escrita LGPD na cadeia de handlers | `docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md` |
| RN-READ-AUDIT-001 | Toda leitura de DTO anotado gera um registro READ | Derivada de REQ-READ-AUDIT-001/002/003 |
| RN-READ-AUDIT-002 | Auditoria de leitura nunca altera o resultado da leitura | Derivada de REQ-READ-AUDIT-004 |
| RN-READ-AUDIT-003 | Escrita de auditoria de leitura em transação própria | Derivada de REQ-READ-AUDIT-005 |
| RN-READ-AUDIT-004 | Somente ids são registrados; nenhum valor pessoal | Derivada de REQ-READ-AUDIT-010 |
| RN-READ-AUDIT-005 | Guardas contra recursão e autoauditoria | Derivada de REQ-READ-AUDIT-007 |

## Dependências

- `AuditHandlerChain`, `AuditContext`, `ContextBuilder`, `LgpdAuditService` (existentes)
- `LgpdAnnotationScanner` (existente)
- `LgpdAuditAccess`/`LgpdAuditAccessDTO`/repository (existentes)
- Spring `@Transactional`/`TransactionTemplate`
- JUnit 5 + Mockito + banco de teste (H2/Testcontainers conforme convenção do módulo)

## Critérios de Aceite

- [ ] `findAll` de DTO anotado grava READ com ids/total; `find` grava READ com id.
- [ ] DTO não anotado não grava nada.
- [ ] Resultado da leitura inalterado em todos os cenários.
- [ ] Registro gravado mesmo com a transação de leitura read-only.
- [ ] `LOG` não interrompe e `FAIL` propaga.
- [ ] Chamada aninhada gera um registro; leitura repetida é deduplicada; tipos de auditoria excluídos.
- [ ] `enabled=false` restaura o comportamento atual.
- [ ] Nenhum valor pessoal em `dataAffected`.
- [ ] Testes e documentação AIUP atualizados.
