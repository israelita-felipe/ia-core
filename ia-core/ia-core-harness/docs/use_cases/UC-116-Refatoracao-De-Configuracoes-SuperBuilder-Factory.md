# UC-116 - Refatoração de Configurações com SuperBuilder e Factories

## Identificador
UC-116

## Título
Refatoração de Configurações com SuperBuilder e Factories

## Objetivo

Eliminar construtores telescópicos e classes de configuração aninhadas duplicadas nas hierarquias `*ServiceConfig` e `*ManagerConfig`, substituindo-os por objetos imutáveis construídos com `@SuperBuilder(toBuilder = true)` e por fábricas Spring `@Configuration`/`@Bean` que injetam as dependências comuns uma única vez, preservando descoberta de beans, validação de campos obrigatórios e o comportamento dos serviços e managers.

## Rastreabilidade
- Artefato OpenSpec: change `ia-core-serviceconfig-superbuilder-factory`
- RN vinculados: RN-CONFIG-BUILDER-001
- TC vinculados: TC-CONFIG-BUILDER-001
- Relacionado: ADR-004 (ServiceConfig para injeção de dependências), ADR-014 (Javadoc), ADR-101 (ManagerConfig/ViewModel)

## Atores
- Engenheiro de Software (mantém configurações, serviços, managers e testes afetados)
- Arquiteto (valida hierarquia canônica, descoberta de beans e compatibilidade dos pontos de injeção)

## Pré-condições
- Aplicação hospedeira faz component scan dos pacotes `com.ia.core...` dos módulos de biblioteca
- Configurações atuais são instanciadas majoritariamente como `@Component` com construtores que repassam parâmetros às bases
- Existem duas hierarquias paralelas de configuração de serviço: top-level e aninhadas em `AbstractBaseService`/`CrudBaseService`/`AbstractSecuredBaseService`/`CrudSecuredBaseService`
- Testes de serviço e view constroem configurações diretamente com `new` e precisam continuar determinísticos

## Pós-condições
- Toda a hierarquia de configurações no escopo usa `@SuperBuilder(toBuilder = true)` e getters explícitos, mantendo campos finais e imutabilidade
- As classes de configuração aninhadas duplicadas são removidas e os imports apontam para as classes top-level canônicas
- Os construtores telescópicos de `CrudBaseServiceConfig`, `CrudBaseService.CrudBaseServiceConfig`, `ConfiguracaoServiceConfig` e demais configurações concretas são removidos, sem `@Deprecated` ou shims de compatibilidade
- As 26 configurações antes anotadas com `@Component` passam a ser produzidas por 8 fábricas `@Configuration(proxyBeanMethods = false)` com métodos `@Bean` que recebem dependências comuns no construtor da fábrica
- Nenhum `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` ou `spring.factories` é adicionado; a descoberta ocorre por component scan dos pacotes existentes
- Campos obrigatórios são validados após o `build()` do builder (base, configuração segura e manager), mantendo as mensagens do `Translator` onde elas já existem
- Os pontos de construção em produção (`ManagerFactory` e `UserFormViewModelConfig`) e os testes afetados usam builders, fixtures/Object Mother ou métodos estáticos equivalentes
- As 54 classes `*ViewModelConfig`/`*PageViewModelConfig` permanecem fora de escopo
- As suítes dos 11 módulos com fontes afetadas e dos testes consumidores de `ia-core-rest` passam sem regressão

## Fluxo principal
1. O desenvolvedor ou a aplicação hospedeira inicia o contexto Spring e o component scan encontra as fábricas `@Configuration` dos módulos
2. A fábrica injeta no construtor as dependências comuns do módulo (por exemplo `Translator`, `CoreAuthorizationManager`, `LogOperationService`, `AuditHandlerChain`, `ContextBuilder` e `ApplicationEventPublisher`)
3. Cada método `@Bean` recebe apenas as dependências específicas da configuração e monta o objeto com `builder()`, preenchendo também os campos das classes-base da hierarquia
4. O `build()` executa a validação dos campos obrigatórios e retorna uma configuração imutável
5. Serviços e managers recebem a configuração por construtor como antes e expõem os mesmos getters e comportamentos
6. Em testes ou construção manual, o chamador usa o builder ou um fixture/Object Mother compartilhado do módulo, com `toBuilder()` disponível para variações
7. As configurações sem `@Component` (bases genéricas, `Default*`, `AttachmentServiceConfig`, `ConfiguracaoServiceConfig`, `UserRoleManagerConfig` e `FlywayExecutionManagerConfig`) são produzidas por builder ou método estático equivalente quando criadas manualmente

## Fluxos alternativos
- AF-1: Configuração genérica como `FlywayExecutionServiceConfig<T, D>` é registrada como bean por método `@Bean` tipado com os parâmetros concretos usados por `FlywayExecutionService`
- AF-2: `UserRoleManagerConfig` continua derivando o cliente de coleção a partir de `RoleManager`, agora por método estático `fromRoleManager(RoleManager)` que usa o builder
- AF-3: `ConfiguracaoServiceConfig` aceita `providers` e demais campos pelo builder, sem os dois construtores telescópicos anteriores
- AF-4: Configurações que já possuíam métodos ou constantes especiais (`getFlyway`, `getRepository`, `TRIGGER_SUFIX`, `DEFAULT_JOB_GROUP`, `getCollectionClient`) preservam esses membros

## Fluxos de exceção
- EX-1: Campo obrigatório da base ausente ou nulo (`repository`, `mapper` ou `translator`) — o `build()` lança `IllegalStateException` antes da criação do serviço
- EX-2: Campo obrigatório da configuração segura ausente (`authorizationManager` ou `logOperationService`) — o `build()` lança `IllegalStateException` com a mensagem obtida do `Translator`, preservando o contrato anterior
- EX-3: Manager sem `useCase` ou configuração de coleção sem `collectionClient` — o `build()` lança `IllegalStateException` com mensagem clara
- EX-4: Dependência obrigatória nula em método `@Bean` — a fábrica falha na inicialização do contexto com indicação do bean e do campo

## Regras de negócio
- RN-CONFIG-BUILDER-001: Configurações imutáveis com SuperBuilder, hierarquia canônica, factories Spring e validação pós-build

## Casos de teste
- TC-CONFIG-BUILDER-001: Refatoração de configurações com SuperBuilder e factories

## Nível de confiança
🟡 INFERRED (plano de refatoração derivado do inventário do código atual em 2026-12-29; baseline conferido em 39 arquivos de configuração top-level, 26 `@Component`, 48 arquivos de teste e 60 chamadas `new *Config` em testes)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-service, ia-core-security-service, ia-core-communication-service, ia-core-flyway-service, ia-core-quartz-service, ia-core-view, ia-core-security-view, ia-core-communication-view, ia-core-llm-view, ia-core-quartz-view, ia-core-flyway-view e ia-core-rest (apenas testes consumidores) |
| Linked OpenSpec change | ia-core-serviceconfig-superbuilder-factory |
