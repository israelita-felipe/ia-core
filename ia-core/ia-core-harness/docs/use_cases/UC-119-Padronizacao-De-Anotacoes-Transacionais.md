# UC-119 - Padronização de Anotações Transacionais

## Identificador
UC-119

## Título
Padronização de Anotações Transacionais

## Objetivo

Eliminar o uso direto de `org.springframework.transaction.annotation.Transactional` em métodos de negócio do reactor `ia-core`, substituindo-o exclusivamente pelas anotações personalizadas já definidas em `com.ia.core.service.annotations` e adotadas pelo `ADR-207`: `@TransactionalReadOnly`, `@TransactionalWrite`, `@TransactionalWriteIndependent`, `@TransactionalReadOnlyOptional`, `@TransactionalMandatory`, `@TransactionalNested` e `@NonTransactional`. A refatoração deve preservar os limites transacionais, a direção de propagação e o comportamento de leitura/escrita, mantendo exceções apenas onde a anotação direta é a própria meta-anotação de implementação das anotações personalizadas ou infraestrutura de teste.

## Rastreabilidade
- Artefato OpenSpec: change `standardize-transaction-annotations`
- RN vinculados: RN-TX-001
- TC vinculados: TC-TX-001
- Relacionados: `ADR-207` (Padrão de Anotações de Transação), `UC-021` (Anotações Transacionais), `RN-AnotacoesTransacionais`

## Atores
- Engenheiro de Software (aplica o mapeamento por lote e mantém a compilação/testes verdes)
- Revisor de Código (confere equivalência de propagação, leitura/escrita e exceções)
- Arquiteto (valida aderência ao ADR-207 e coordenação com changes ativas)

## Pré-condições
- O baseline da change `standardize-transaction-annotations` foi levantado em 2026-12-30: **47 usos diretos de `@Transactional`** em arquivos Java, sendo **7 meta-anotações** nas definições das anotações personalizadas, **39 usos em 14 arquivos de produção** e **1 uso de teste** em `AbstractQuartzRepositoryIT`
- As sete anotações personalizadas existem em `ia-core-service/src/main/java/com/ia/core/service/annotations/` e são todas meta-anotadas com Spring `@Transactional`
- O `ia-core-security-service` já depende de `ia-core-service` e usa as anotações personalizadas em outros serviços; `ia-core-flyway-service` também depende de `ia-core-service`, mas `ia-core-flyway-service-model` não
- Aprovação humana explícita do blast radius `HARD` registrada em `state.json`
- Changes ativas concorrentes (`refactor-token-management-controller`, `fix-corrupted-unicode-characters`, `reduce-boilerplate-with-lombok`) coordenadas antes de editar arquivos compartilhados

## Pós-condições
- Nenhum método de negócio dos módulos de produção usa diretamente `org.springframework.transaction.annotation.Transactional`; os 39 usos de produção foram substituídos pelas anotações personalizadas correspondentes
- As 7 meta-anotações nas definições das anotações personalizadas permanecem intactas, pois implementam as anotações personalizadas
- Os usos de teste/infraestrutura documentados (`AbstractQuartzRepositoryIT` e o import de verificação em `TransactionalWriteTestCore`) permanecem justificados e fora do escopo de conversão
- `LgpdReadAuditService.logRead` usa `@TransactionalWriteIndependent` (REQUIRES_NEW, leitura/escrita)
- `AttachmentService.delete` e `AttachmentService.save` usam `@TransactionalWrite`; a justificativa de equivalência de `rollbackFor = Exception.class` está registrada no design
- `FlywayExecutionUseCase` deixa de declarar `@Transactional` em `migrate()`/`clean()`, e `AbstractFlywayExecutionService` passa a declarar `@TransactionalWrite` nesses overrides
- Nenhuma alteração em contratos REST, assinaturas públicas, entidades JPA ou regras de negócio; compilação e suítes de teste dos módulos afetados e do reactor passam

## Fluxo principal
1. O engenheiro confirma a aprovação `HARD` do blast radius e reproduz o baseline (47 usos diretos: 7 meta-anotações, 39 em 14 arquivos de produção, 1 de teste)
2. O engenheiro confirma por `git status` os arquivos em andamento nas changes ativas e congela a lista de exclusões/coordenação
3. O engenheiro refatora os 8 arquivos LGPD de `ia-core-security-service` (20 anotações): `@Transactional(readOnly = true)` → `@TransactionalReadOnly`, `@Transactional` → `@TransactionalWrite` e `LgpdReadAuditService.logRead` `@Transactional(REQUIRES_NEW, readOnly = false)` → `@TransactionalWriteIndependent`, removendo imports órfãos
4. O engenheiro refatora os 4 arquivos JWT de `ia-core-security-service` (15 anotações): `@Transactional(readOnly = true)` → `@TransactionalReadOnly` e `@Transactional` → `@TransactionalWrite`
5. O engenheiro refatora `AttachmentService` em `ia-core-service` (`delete` → `@TransactionalWrite`; `save` → `@TransactionalWrite` com a justificativa de equivalência de `rollbackFor`)
6. O engenheiro move as duas responsabilidades transacionais do contrato `FlywayExecutionUseCase` para `@TransactionalWrite` nos overrides `migrate()` e `clean()` de `AbstractFlywayExecutionService`, removendo o import direto do módulo `ia-core-flyway-service-model`
7. O engenheiro adiciona/ajusta testes de anotação e regressão para os mapeamentos e executa as suítes dos módulos afetados
8. O engenheiro audita o código e confirma que não restam usos diretos em métodos de negócio; ao final executa `./mvnw -q test` no reactor e registra evidências nas tasks

## Fluxos alternativos
- AF-1: `@Transactional` sem atributos → `@TransactionalWrite`; o `@TransactionalWrite` personalizado adiciona `timeout = 30`, padronização prevista pelo ADR-207/CDU021 e aceita na análise de equivalência
- AF-2: `AttachmentService.save` usava `@Transactional(rollbackFor = Exception.class)` e não há anotação personalizada equivalente com `rollbackFor`; como `ServiceException` estende `DomainException` e `DomainException` estende `RuntimeException`, e nenhuma exceção verificada escapa do método, usa-se `@TransactionalWrite` mantendo o rollback observável para as exceções lançadas
- AF-3: `FlywayExecutionUseCase.migrate()/clean()` estavam em `ia-core-flyway-service-model`, que não depende de `ia-core-service`; em vez de inverter a dependência entre módulos, as anotações saem da interface e são aplicadas em `AbstractFlywayExecutionService` (`ia-core-flyway-service`)
- AF-4: Usos em testes ou em meta-anotações não são convertidos: `AbstractQuartzRepositoryIT` usa `@Transactional` de teste em nível de classe (anotações personalizadas são `@Target(METHOD)`), `TransactionalWriteTestCore` precisa de `@Transactional` para inspecionar a meta-anotação, e as definições das anotações personalizadas precisam manter a meta-anotação Spring

## Fluxos de exceção
- EX-1: Arquivo em andamento de change ativa é encontrado no lote — a task é bloqueada até coordenação; o arquivo não é sobrescrito
- EX-2: A substituição muda propagação, `readOnly`, direção de rollback ou import de forma não equivalente — a alteração é revertida e o mapeamento é documentado antes de nova tentativa
- EX-3: Compilação ou teste falha por ausência de dependência de módulo (`ia-core-service` em `ia-core-flyway-service-model`) — não adicionar dependência de modelo para serviço; manter a solução de mover a anotação para a implementação em `ia-core-flyway-service`
- EX-4: Arquivo de log/observação ou teste de infraestrutura é alterado indevidamente — reverter e preservar a exclusão documentada

## Regras de negócio
- RN-TX-001: Uso exclusivo de anotações transacionais personalizadas em métodos de negócio

## Casos de teste
- TC-TX-001: Padronização das anotações transacionais personalizadas e preservação do comportamento transacional

## Nível de confiança
🟢 CONFIRMED (inventário de 47 usos diretos, 14 arquivos de produção, 25 arquivos/56 usos de anotações personalizadas e dependências de módulos verificados no repositório em 2026-12-30)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-service, ia-core-security-service, ia-core-flyway-service-model, ia-core-flyway-service, ia-core-harness |
| Linked OpenSpec change | standardize-transaction-annotations |

---
*Este documento segue o padrão AI Unified Process (AIUP).*
