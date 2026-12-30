# TC-TX-001

## Identificador
TC-TX-001

## Título
Padronização das anotações transacionais personalizadas e preservação do comportamento transacional

## CDU Relacionado
UC-119 - Padronização de Anotações Transacionais

## RN Relacionada
RN-TX-001 - Uso exclusivo de anotações transacionais personalizadas em métodos de negócio

## Descrição
Verificar que os usos diretos de `org.springframework.transaction.annotation.Transactional` em métodos de negócio foram substituídos pelas anotações personalizadas equivalentes, preservando propagação, leitura/escrita, rollback observável, exclusões documentadas, dependências de módulos e compilação/testes sem regressão.

## Pré-condições
- Blast radius `HARD` aprovado humanamente e registrado em `state.json`
- Baseline: 47 usos diretos de `@Transactional` (7 meta-anotações, 39 em 14 arquivos de produção, 1 de teste), 25 arquivos/56 usos de anotações personalizadas antes da mudança
- Changes ativas concorrentes coordenadas antes de editar arquivos compartilhados
- Maven Wrapper `./mvnw` disponível na raiz do reactor `ia-core`

## Dados de Teste
- Arquivos LGPD em `ia-core-security-service`: `LgpdAccessService`, `LgpdAuditService`, `LgpdConsentService`, `LgpdErasureService`, `LgpdReadAuditService`, `LgpdRetentionScheduler`, `LgpdTransferService`, `RevocationPropagationService` (20 anotações)
- Arquivos JWT em `ia-core-security-service`: `JwtTokenRegistryService`, `JwtTokenRevocationService`, `JwtTokenRotationService`, `JwtTokenValidationService` (15 anotações)
- `AttachmentService` em `ia-core-service`: `delete` (`@Transactional`), `save` (`@Transactional(rollbackFor = Exception.class)`)
- `FlywayExecutionUseCase` em `ia-core-flyway-service-model` e `AbstractFlywayExecutionService` em `ia-core-flyway-service`: `migrate()` e `clean()`
- Exceções: 7 definições em `ia-core-service/src/main/java/com/ia/core/service/annotations/`, `AbstractQuartzRepositoryIT`, `TransactionalWriteTestCore`, arquivos `.disabled`, `TokenIssuedEventListener.@TransactionalEventListener`
- Suítes existentes dos módulos afetados (`ia-core-service`, `ia-core-security-service`, `ia-core-flyway-service`, `ia-core-flyway-service-model`) e reactor `ia-core`

## Cenários de Teste

### Cenário - Métodos de negócio sem @Transactional direto
**Dado** todos os arquivos Java de `src/main/java` do reactor
**Quando** é executada a varredura por `org.springframework.transaction.annotation.Transactional` e por `@Transactional`
**Então** existem exatamente 7 ocorrências diretas, todas como meta-anotações em `com.ia.core.service.annotations`, e nenhuma em método de negócio
**E** os imports órfãos de `Transactional` e `Propagation` foram removidos dos arquivos convertidos
**E** as exclusões `AbstractQuartzRepositoryIT`, `TransactionalWriteTestCore`, arquivos `.disabled` e `@TransactionalEventListener` permanecem justificadas

### Cenário - Mapeamento LGPD e JWT preserva propagação e leitura/escrita
**Dado** os 12 arquivos LGPD/JWT de `ia-core-security-service` com 35 anotações diretas
**Quando** as anotações são conferidas por reflexão/inspeção e os testes do módulo executam
**Então** as leituras usam `@TransactionalReadOnly`, as escritas padrão usam `@TransactionalWrite` e `LgpdReadAuditService.logRead` usa `@TransactionalWriteIndependent`
**E** os atributos meta-anotados permanecem `readOnly = true` para leitura, `readOnly = false` para escrita, `REQUIRED` para padrão e `REQUIRES_NEW` para independente
**E** nenhuma assinatura pública ou contrato de serviço foi alterado

### Cenário - AttachmentService preserva rollback observável
**Dado** `AttachmentService.save` que lança `ServiceException` (subclasse de `DomainException`/`RuntimeException`) e captura `IOException` convertendo-a em `ServiceException`
**Quando** `save` e `delete` são convertidos para `@TransactionalWrite` e os testes do módulo `ia-core-service` executam
**Então** os métodos permanecem transacionais com `readOnly = false` e propagação `REQUIRED`
**E** nenhuma exceção verificada escapa do método, preservando o rollback observável antes coberto por `rollbackFor = Exception.class`

### Cenário - Flyway mantém dependências de módulo e transação efetiva na implementação
**Dado** `FlywayExecutionUseCase` em `ia-core-flyway-service-model` e `AbstractFlywayExecutionService` em `ia-core-flyway-service`
**Quando** `migrate()` e `clean()` são refatorados e os módulos são compilados/testados
**Então** a interface não usa mais `@Transactional` e a implementação usa `@TransactionalWrite`
**E** `ia-core-flyway-service-model` continua sem dependência de `ia-core-service`
**E** `FlywayExecutionService` mantém o comportamento dos métodos de migração/limpeza

### Cenário - Suítes de teste sem regressão
**Dado** os módulos afetados e o reactor `ia-core`
**Quando** as suítes dos módulos afetados e ao final `./mvnw -q test` são executados
**Então** o build fica verde sem regressão de compilação, testes transacionais, segurança, LGPD, JWT, Flyway ou Attachment

## Validações Esperadas
- [ ] Zero `@Transactional` direto em métodos de negócio de produção; apenas as 7 meta-anotações em definições de anotações personalizadas (RN-TX-001)
- [ ] 8 arquivos LGPD + 4 arquivos JWT de `ia-core-security-service` convertidos conforme mapeamento (RN-TX-001)
- [ ] `AttachmentService.delete`/`save` usam `@TransactionalWrite` com equivalência de rollback documentada (RN-TX-001)
- [ ] `FlywayExecutionUseCase` sem `@Transactional` e `AbstractFlywayExecutionService.migrate/clean` com `@TransactionalWrite`, sem inverter dependência de módulo (RN-TX-001)
- [ ] Exceções documentadas preservadas (`AbstractQuartzRepositoryIT`, `TransactionalWriteTestCore`, `.disabled`, `@TransactionalEventListener`, meta-anotações) (RN-TX-001)
- [ ] Compilação e testes dos módulos afetados passam; `./mvnw -q test` do reactor passa (RN-TX-001)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-119** e valida a regra de negócio **RN-TX-001**.

## Nível de confiança
🟢 CONFIRMED (inventário, mapeamento e dependências verificados no repositório em 2026-12-30)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-service, ia-core-security-service, ia-core-flyway-service-model, ia-core-flyway-service, ia-core-harness |
| Linked OpenSpec change | standardize-transaction-annotations |
