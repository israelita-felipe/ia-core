# Design: Remoção de LgpdReadAuditSupport

## Visão Geral

`LgpdReadAuditSupport` é um `@Component` do módulo `ia-core-security-service` que:
1. Monta o `AuditContext` de READ com `readScope`, `affectedIds`, `dataAffected` truncado, `executionContext`, `sourceIp`, `userId`;
2. Aplica guardas: apenas DTO anotado, exclusão de tipos de infraestrutura, deduplicação por requisição (`ReadAuditScope`);
3. Resolve o IP via `RequestContextHolder`/`ServletRequestAttributes` (tecnologia REST dentro do service — violação de camada);
4. Executa a `AuditHandlerChain` com modo de falha `LOG`/`FAIL`.

Após a remoção, a montagem do contexto READ e a execução da chain ficam diretamente nos hooks `find`/`findAll` de `FindSecuredBaseService` e `ListSecuredBaseService`, usando `ContextBuilder` (já existente, interface) + `ReadAuditScope` (já existente). O `sourceIp` deixa de ser resolvido via `RequestContextHolder` no service.

## Mudanças por Arquivo

### Remoções (sem retenção de @Deprecated)
- `ia-core-security-service/.../lgpd/LgpdReadAuditSupport.java` (312 linhas)
- `ia-core-security-service/.../lgpd/LgpdReadAuditProperties.java` (96 linhas)
- `ia-core-security-service/.../lgpd/LgpdReadAuditConfiguration.java` (19 linhas)
- `ia-core-security-service/.../test/.../lgpd/LgpdReadAuditSupportTest.java` (400 linhas)

### Alterações

**`FindSecuredBaseService.find(SearchRequestDTO)`** (default method na interface):
- Após obter o DTO não nulo, monta o `AuditContext` de READ ITEM via `getContextBuilder().newContext(null, dto, entityType, entityId, OperationType.READ)` preenchendo `readScope`, `affectedIds`, `dataAffected`, `executionContext`.
- Aplica `ReadAuditScope.enter()`/`close()` (já existente) e `ReadAuditScope.markIfAbsent(dedupKey)`.
- Executa `getAuditHandlerChain().execute(context)` com try/catch aplicando modo de falha (`LOG` registra e prossegue; `FAIL` propaga). O modo de falha pode ser lido de uma propriedade simples ou mantido como `LOG` (default).
- Remove a chamada a `getLgpdReadAuditSupport().auditItem(...)`.
- Remove a importação de `LgpdReadAuditSupport`.

**`ListSecuredBaseService.findAll(SearchRequestDTO)`** (default method na interface):
- Após obter a `Page`, monta o `AuditContext` de READ LIST com `affectedIds` (ids do conteúdo, limitado), `dataAffected` (`ids=[...] total=N`), `executionContext` (`<Servico>#findAll`).
- Aplica `ReadAuditScope.enter()`/`close()` e `ReadAuditScope.markIfAbsent`.
- Executa `getAuditHandlerChain().execute(context)` com try/catch (modo de falha).
- Remove a chamada a `getLgpdReadAuditSupport().auditList(...)`.
- Remove a importação de `LgpdReadAuditSupport`.

**`BaseSecuredService`** (interface):
- Remove o método default `getLgpdReadAuditSupport()` (retornava `null`).

**`AbstractSecuredBaseService`** (classe abstrata):
- Remove o campo `lgpdReadAuditSupport` (`@Autowired(required = false)`), o getter `getLgpdReadAuditSupport()` e o setter `setLgpdReadAuditSupport(...)`.
- Remove a importação de `LgpdReadAuditSupport`.

### O que permanece
- `ReadAuditScope`: guarda de profundidade e deduplicação (usada diretamente pelos hooks).
- `ContextBuilder` / `DefaultContextBuilder`: interface e implementação padrão (já existem; `newContext(..., sourceIp)` aceita `sourceIp` como parâmetro).
- `AbstractLgpdAuditHandler`, `LgpdAuditReadHandler`, `LgpdAuditService`, `LgpdReadAuditService`: cadeia LGPD de leitura (inalterada).
- `LogOperationReadHandler`, `LogOperationListHandler`: trilha técnica de leitura (inalterada; ignora contextos com `newValue == null`).

## Captura de IP (sourceIp)

O `LgpdReadAuditSupport.resolveSourceIp()` usava `RequestContextHolder` (REST/servlet) dentro do service. Esta remoção elimina essa chamada do service. O `sourceIp` passa a ser preenchido pelo `ContextBuilder` (interface já aceita `sourceIp`); a resolução via `RequestContextHolder` fica a cargo de uma implementação de `ContextBuilder` no módulo rest (fora do escopo desta change).

## Testes

- Remover `LgpdReadAuditSupportTest`.
- Atualizar `LgpdReadAuditIntegrationTest`: remover a injeção e configuração do bean `LgpdReadAuditSupport` e as chamadas `service.setLgpdReadAuditSupport(support)`; manter os cenários de integração (findAll/find READ, DTO não anotado, modos de falha, commit fora de transação read-only) usando a chain real diretamente.
- Atualizar `SecuredBaseServiceReadAuditTest`: remover a instância de `LgpdReadAuditSupport` e as chamadas `service.setLgpdReadAuditSupport(support)`; manter os cenários de hook (find/findAll audita, não anotado não audita, resultado preservado, chamada aninhada, enabled=false) adaptados para a nova forma de montagem do contexto.

## Rastreabilidade e Evidência

Cada task referencia UC-090 / RN-AUDIT-001 / TC-AUDIT-001 (e UC-111 / RN-LOGOP-READ-001 / TC-LOGOP-READ-001 quando aplicável). A validação final é `mvn test -pl ia-core-security-service` com 0 falhas.
