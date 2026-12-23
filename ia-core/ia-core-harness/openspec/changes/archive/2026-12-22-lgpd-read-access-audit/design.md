# Design: Auditoria de Acesso de Leitura (LgpdAuditAccess READ)

## Context (Estado Atual)

| Componente | Estado atual |
|------------|--------------|
| `FindSecuredBaseService.find(Long)` | `@TransactionalReadOnly`; autoriza e busca; sem auditoria |
| `ListSecuredBaseService.findAll(SearchRequestDTO)` | `@TransactionalReadOnly`; autoriza e busca página; sem auditoria |
| `SaveSecuredBaseService.performSave` | Executa a chain após salvar, com `oldValue`/`newValue` |
| `DeleteSecuredBaseService.delete` | Executa a chain após excluir, com `oldValue` |
| `AuditHandlerChain` | Ordena handlers: `LogOperationHandler` (HIGHEST) → `LgpdAuditHandler` (HIGHEST+1) |
| `LogOperationHandler` | Retorna `false` se não houver `newValue`/`oldValue`, interrompendo a chain |
| `LgpdAuditService.log(AuditContext)` | Detecta anotações pela instância recebida e grava `LgpdAuditAccessDTO` |
| `LgpdAuditAccess.OperationType` | `CREATE`, `READ`, `UPDATE`, `DELETE`, `EXPORT`, `ANONYMIZE` (READ já existe) |
| `ContextBuilder`/`DefaultContextBuilder` | Monta contexto com usuário autenticado, timestamp, detalhes |

## Goals / Non-Goals

**Goals**

1. Registrar acesso de listagem (página) e de visualização de item em `LgpdAuditAccess` com operação `READ`.
2. Registrar apenas DTOs auditáveis por LGPD (anotados).
3. Não alterar o fluxo de escrita nem o retorno das leituras.
4. Ser observável e configurável (ligar/desligar, modo de falha, limite de ids, exclusões).
5. Evitar loop audit-of-audit e duplicação por chamadas aninhadas.

**Non-Goals**

- Auditar leitura de DTOs não anotados.
- Criar UI de consulta (a existente para LgpdAuditAccess é suficiente).
- Definir retenção/expurgo dos registros.
- Auditoria assíncrona (avaliada e adiada; ver D-10).

## Decisions

### D-01: Hook nos serviços seguros de leitura, não na view

- `FindSecuredBaseService.find` e `ListSecuredBaseService.findAll` são o único caminho comum de leitura da view
  Vaadin e da API REST.
- **Rationale**: cobre ambos os canais sem duplicar lógica; a view não precisa saber de auditoria.
- **Alternativa rejeitada**: auditar em `PageView`/`ViewController` - deixaria a API REST sem rastro e duplicaria
  pontos para cada view.

### D-02: Só DTO anotado gera registro

- Antes de montar o contexto, consultar `LgpdAnnotationScanner.hasAny(dtoClass)` (cache existente).
- **Rationale**: o usuário quer apenas entidades auditáveis por LGPD; DTOs comuns não pagam o custo.

### D-03: READ não grava `LogOperation` técnico

- `LogOperationHandler`, ao receber `OperationType.READ`, retorna `true` sem gravar nada.
- **Rationale**: o pedido é `LgpdAuditAccess`; gravar duas linhas por leitura dobraria o volume sem novo valor
  (o `LogOperation` existe para o diff de escrita). A chain continua e o `LgpdAuditHandler` decide.
- **Alternativa considerada**: gravar `LogOperation` mínimo (`type`, `valueId`, `operation=READ`). Rejeitada por
  duplicar o registro de acesso e por `oldValue`/`newValue` não fazerem sentido em leitura. Pode ser reavaliada se
  a view de LogOperation precisar exibir leituras.

### D-04: Escrita da auditoria de leitura em `REQUIRES_NEW`

- `find`/`findAll` são `@TransactionalReadOnly`; `LgpdReadAuditService.logRead(AuditContext)` deve ser
  `@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false)` para suspender a transação de leitura e
  gravar em uma nova.
- **Rationale**: escrever na transação read-only falharia ou seria ignorado (FlushMode); a auditoria de acesso
  registra um fato ocorrido e não precisa participar do rollback da consulta.
- `LgpdAuditService.log` continua `REQUIRED` para as escritas (atomicidade com a entidade).

### D-05: Agregação e formato de `dataAffected`

- Listagem: `ids=[12,13,14,...] total=42` com no máximo `max-ids` (default 50), truncado para caber em
  `LgpdAuditAccessDTO.dataAffected` (`@Size(max = 2000)`).
- Item: `id=99`.
- `executionContext`: `<ClasseDoServico>#findAll` ou `<ClasseDoServico>#find`.
- **Rationale**: o usuário pediu "listou os itens a,b,c,d"; ids são suficientes para correlação e não expõem
  conteúdo pessoal.

### D-06: Resolver a classe auditável sem instância do DTO

- `AuditContext` ganha `resolveAuditClass()`:
  - usa `newValue`/`oldValue` quando presentes;
  - senão usa `entityType` (canonical name) com `Class.forName` e cache `ConcurrentHashMap<String, Class<?>>`;
  - classe desconhecida → retorna `null` e nenhum registro LGPD é gerado (log `WARN` uma vez).
- **Rationale**: a leitura não deve carregar o DTO inteiro no contexto só para detecção; a listagem pode carregar
  milhares de itens.

### D-07: Guardas de recursão e deduplicação

- `ReadAuditScope` (ThreadLocal com profundidade): apenas a chamada de leitura mais externa audita; chamadas
  aninhadas (serviço A lê B para enriquecer) não geram registros extras.
- Deduplicação por request (opcional): chave `(operation, entityType, ids)` no escopo, para o mesmo grid/list service
  chamado duas vezes na mesma requisição.
- **Rationale**: evitar explosão de linhas e loops.

### D-08: Exclusões padrão da infraestrutura de auditoria

- `excluded-types` default contém DTOs da própria trilha (`LgpdAuditAccessDTO`, `LgpdConsentDTO`,
  `LogOperationDTO` e derivados) para impedir o loop audit-of-audit (listar o histórico de acessos geraria novos
  acessos a cada consulta).
- Configurável para quem quiser auditar acesso à auditoria.
- **Rationale**: sem exclusão, a tela de auditoria se autoalimenta.

### D-09: `sourceIp` quando disponível

- `LgpdReadAuditSupport` tenta `RequestContextHolder` (REST) ou request da UI Vaadin; se ausente, mantém `null`
  como hoje. Não falha a leitura por isso.

### D-10: Síncrono nesta versão

- O registro roda antes de retornar a leitura, com `REQUIRES_NEW`.
- **Rationale**: assíncrono perderia o contexto de segurança/usuário e a ordem; o custo é uma escrita por leitura de DTO anotado.
  Se a latência se mostrar problema, uma mudança futura pode fila/async com o contexto já serializado.

### D-11: Semântica de falha

- `failure-mode=LOG` (default): falha da auditoria é logada (`ERROR`) + métrica, e a leitura prossegue.
- `failure-mode=FAIL`: a exceção propaga e a leitura falha (modo estrito para ambientes regulados).
- **Rationale**: disponibilidade por padrão, rigor opcional.

### D-12: Privacidade dos registros

- `dataAffected` carrega apenas ids/total; nunca valores de campos.
- Para item, o DTO não é serializado no log; só o id.
- Campos mascarados (change `lgpd-sensitive-field-masking`) não são lidos nem gravados aqui.

## Architecture

```
View Vaadin / REST
        │
        ▼
ListSecuredBaseService.findAll ──► ReadAuditScope (outermost?)
FindSecuredBaseService.find            │
        │                              ▼
        │                     LgpdAnnotationScanner.hasAny(class)
        │                              │ sim
        ▼                              ▼
  Page<D> / D                AuditContext(READ, LIST/ITEM, ids, tipo)
                                       │
                                       ▼
                              AuditHandlerChain
                                       │
                       ┌───────────────┴────────────────┐
                       ▼                                ▼
             LogOperationHandler              LgpdAuditHandler
             (READ: skip, true)                       │
                                                      ▼
                                         LgpdReadAuditService.logRead
                                         (@Transactional REQUIRES_NEW)
                                                      │
                                                      ▼
                                            LgpdAuditAccess(READ)
```

## Risks & Mitigations

| Risco | Mitigação |
|-------|-----------|
| Volume de registros por página | Um registro por acesso com ids truncados; exclusões; enabled configurável |
| Latência extra | `max-ids`, uma escrita por leitura anotada, métrica de duração |
| Falha de auditoria derrubar leitura | `failure-mode=LOG` default |
| Loop audit-of-audit | Exclusão default dos DTOs de auditoria + teste |
| Transação read-only | `REQUIRES_NEW` em bean separado (proxy Spring) |
| Usuário anônimo/serviço | `userId` resolvido pelo `DefaultContextBuilder` (`anonymous` quando não autenticado) |
| PII no próprio registro de auditoria | Só ids em `dataAffected` |

## Migration

- Sem migração de dados; a tabela `LGPD_AUDIT_ACCESS` já suporta `READ`.
- Registros novos aparecem para DTOs anotados assim que a change entrar.
- `enabled=false` restaura o comportamento anterior sem código.
