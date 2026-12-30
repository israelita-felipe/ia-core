# RN-TX-001

## Visão Geral
Os métodos de negócio do `ia-core` MUST usar exclusivamente as anotações transacionais personalizadas de `com.ia.core.service.annotations` (`@TransactionalReadOnly`, `@TransactionalWrite`, `@TransactionalWriteIndependent`, `@TransactionalReadOnlyOptional`, `@TransactionalMandatory`, `@TransactionalNested`, `@NonTransactional`) em vez de `org.springframework.transaction.annotation.Transactional`. O uso direto de `@Transactional` NÃO MUST ocorrer em métodos de negócio de produção; é permitido apenas como meta-anotação nas definições das próprias anotações personalizadas, em testes/infraestrutura de teste documentados ou em anotações de evento como `@TransactionalEventListener`, que não é limite transacional de serviço.

## Referência
- **CDU**: UC-119 (Padronização de Anotações Transacionais)
- **TC**: TC-TX-001
- **Módulo**: ia-core-service, ia-core-security-service, ia-core-flyway-service-model, ia-core-flyway-service
- **Regra**: TX-001

## Regra

### TX-001 - Uso exclusivo de anotações transacionais personalizadas em métodos de negócio
- **Nome**: Uso exclusivo de anotações personalizadas de transação
- **Descrição**: Métodos de negócio de produção MUST substituir `@Transactional` direto por anotação personalizada equivalente: `@Transactional(readOnly = true)` por `@TransactionalReadOnly`; `@Transactional` (escrita padrão) por `@TransactionalWrite`; `@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false)` por `@TransactionalWriteIndependent`; e assim por diante para as demais propagações. Os imports e atributos `Propagation` órfãos MUST ser removidos. A refatoração NÃO MUST alterar assinaturas públicas, contratos REST, entidades JPA, regras de validação ou o comportamento de leitura/escrita. As definições das anotações personalizadas MUST manter sua meta-anotação `@Transactional` como implementação. `AbstractQuartzRepositoryIT` (transação de teste em nível de classe), `TransactionalWriteTestCore` (inspeção da meta-anotação), arquivos `.disabled`, READMEs/skills e `@TransactionalEventListener` ficam explicitamente fora da conversão. A conversão para `@TransactionalWrite` adota o `timeout = 30` da anotação personalizada; `@TransactionalReadOnly` não define timeout. Onde não houver anotação personalizada equivalente com atributo extra, a decisão MUST estar justificada no design da change e preservar o rollback observável das exceções lançadas; não se MUST criar nova anotação personalizada sem aprovação explícita.
- **Severidade**: ALTA
- **Referência CDU**: UC-119

## Critérios
- Zero ocorrências de `org.springframework.transaction.annotation.Transactional` em métodos de negócio de `src/main/java`, exceto as 7 meta-anotações em `ia-core-service/src/main/java/com/ia/core/service/annotations/*.java`
- Os 8 arquivos LGPD de `ia-core-security-service` (20 anotações) migrados: 10 ocorrências de leitura para `@TransactionalReadOnly`, 9 de escrita padrão para `@TransactionalWrite` e 1 de `REQUIRES_NEW` em `LgpdReadAuditService.logRead` para `@TransactionalWriteIndependent`
- Os 4 arquivos JWT de `ia-core-security-service` (15 anotações) migrados: 3 ocorrências de leitura para `@TransactionalReadOnly` e 12 de escrita padrão para `@TransactionalWrite`
- `AttachmentService.delete` e `AttachmentService.save` em `ia-core-service` usam `@TransactionalWrite`; `ServiceException`/`DomainException` são `RuntimeException` e a equivalência de `rollbackFor = Exception.class` está documentada no design
- `FlywayExecutionUseCase` em `ia-core-flyway-service-model` não importa nem usa mais `@Transactional`; `AbstractFlywayExecutionService` em `ia-core-flyway-service` usa `@TransactionalWrite` nos overrides `migrate()` e `clean()`
- `ia-core-flyway-service-model` permanece sem dependência de `ia-core-service`; nenhuma dependência de módulo é invertida para viabilizar a anotação
- As 7 anotações personalizadas existentes permanecem com seus atributos e meta-anotações sem alteração; nenhuma anotação personalizada nova é criada nesta change
- `AbstractQuartzRepositoryIT`, `TransactionalWriteTestCore`, arquivos `.disabled` e `TokenIssuedEventListener.@TransactionalEventListener` permanecem inalterados
- Nenhuma assinatura pública, contrato REST, entidade JPA ou regra de negócio é alterada; compilação e testes dos módulos afetados e do reactor `./mvnw -q test` passam
- Arquivos em andamento das changes ativas não são sobrescritos sem coordenação

## Padrão de implementação
Aplicar as substituições por lote e por módulo, usando as anotações de `com.ia.core.service.annotations`, removendo apenas imports não utilizados (`org.springframework.transaction.annotation.Transactional` e `Propagation` quando não restarem usos) e mantendo o código/Javadocs existentes. Consultar `ADR-207` e `RN-AnotacoesTransacionais`. Validar com compilação, testes dos módulos afetados e varredura final de ocorrências.

## Referências
- `docs/use_cases/UC-119-Padronizacao-De-Anotacoes-Transacionais.md`
- `docs/test_cases/TC-TX-001.md`
- `docs/architecture/decisions/retroativos/ADR-207-padrao-annotations-transacao.md`
- `docs/use_cases/UC-021-anotacoestransacionais.md`
- `docs/business-rules/RN-AnotacoesTransacionais.md`
- `ia-core-service/src/main/java/com/ia/core/service/annotations/`
- OpenSpec change: `openspec/changes/standardize-transaction-annotations/`
- Nível de confiança: 🟢 CONFIRMED (inventário e regras verificados no código em 2026-12-30)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-service, ia-core-security-service, ia-core-flyway-service-model, ia-core-flyway-service, ia-core-harness |
| Linked OpenSpec change | standardize-transaction-annotations |
