# Especificação Mestre dos Submódulos ia-core

## Visão Geral

Este documento fornece uma análise abrangente de todos os submódulos ia-core, incluindo sua arquitetura, componentes, fluxos, preocupações de segurança e orientação para caça a bugs.

## Grupos de Submódulos

### 1. ia-core-communication* (5 módulos)
**Propósito:** Gerenciamento de email, SMS e notificações

**Módulos:**
- `ia-core-communication-model` - Entidades (ContatoMensagem, GrupoContato, Mensagem, ModeloMensagem)
- `ia-core-communication-service` - Lógica de negócio com Service Validator e Business Rule Chain
- `ia-core-communication-service-model` - DTOs e mappers
- `ia-core-communication-rest` - Endpoints REST
- `ia-core-communication-view` - UI Vaadin

**Componentes Chave:**
- `ContatoMensagemService` - Gerenciamento de contatos e mensagens
- `GrupoContatoService` - Gerenciamento de grupos de contatos
- `MensagemService` - Envio e rastreamento de mensagens
- `ModeloMensagemService` - Gerenciamento de modelos de mensagem
- `EmailService` - Envio de email SMTP
- `EstrategiaEnvio` - Estratégias de envio específicas por canal
- `MensagemProvider` - Interface de provedor de mensagem
- `WebhookEventListener` - Tratamento de eventos de webhook

**Arquitetura:**
```
ia-core-communication-view
    ↓
ia-core-communication-rest
    ↓
ia-core-communication-service
    ↓
ia-core-communication-model
```

**Fluxos Chave:**
1. **Fluxo de Envio de Email:** Template → Mensagem → SMTP → Rastreamento de Entrega
2. **Fluxo de Envio de SMS:** Mensagem → Gateway SMS → Rastreamento de Entrega
3. **Fluxo de Grupo de Contatos:** Grupo → Contatos → Envio em Massa
4. **Fluxo de Webhook:** Evento → Webhook → Sistema Externo

**Preocupações de Segurança:**
- **ALTA:** Injeção de template de email (XSS via templates)
- **ALTA:** Exposição de chave de API SMS
- **MÉDIA:** Sem limitação de taxa no envio de mensagens
- **MÉDIA:** Sem validação de conteúdo de mensagem
- **BAIXA:** Sem criptografia de conteúdo de mensagem em repouso

**Lista de Verificação para Caça a Bugs:**
- [ ] Verificar se templates de email são sanitizados
- [ ] Verificar se chaves de API SMS são protegidas
- [ ] Verificar se limitação de taxa é implementada
- [ ] Verificar se conteúdo de mensagem é validado
- [ ] Verificar se assinaturas de webhook são validadas
- [ ] Verificar se status de entrega é rastreado corretamente
- [ ] Verificar se lógica de retry funciona corretamente
- [ ] Verificar se mensagens falhadas são registradas

---

### 2. ia-core-flyway* (4 módulos)
**Propósito:** Gerenciamento de migrações de banco de dados

**Módulos:**
- `ia-core-flyway-model` - Entidades de migração
- `ia-core-flyway-service` - Execução e validação de migração
- `ia-core-flyway-service-model` - DTOs de migração
- `ia-core-flyway-view` - UI de migração

**Componentes Chave:**
- Serviço de execução de migração
- Validação de schema
- Rastreamento de histórico de migração
- Gerenciamento de versão

**Arquitetura:**
```
ia-core-flyway-view
    ↓
ia-core-flyway-service
    ↓
ia-core-flyway-model
```

**Fluxos Chave:**
1. **Fluxo de Execução de Migração:** Script SQL → Flyway → Banco de Dados → Histórico
2. **Fluxo de Validação:** Verificação de Schema → Relatório de Validação
3. **Fluxo de Rollback:** Migração → Script de Rollback → Banco de Dados

**Preocupações de Segurança:**
- **CRÍTICA:** Injeção SQL em scripts de migração
- **ALTA:** Sem validação de script de migração
- **MÉDIA:** Sem mecanismo de rollback
- **MÉDIA:** Sem workflow de aprovação de migração
- **BAIXA:** Sem registro de auditoria de migração

**Lista de Verificação para Caça a Bugs:**
- [ ] Verificar se scripts de migração são parametrizados
- [ ] Verificar se scripts de migração são validados
- [ ] Verificar se scripts de rollback existem
- [ ] Verificar se histórico de migração é rastreado
- [ ] Verificar se validação de schema funciona
- [ ] Verificar se migrações concorrentes são prevenidas
- [ ] Verificar se migrações falhadas são tratadas
- [ ] Verificar se permissões de migração são aplicadas

---

### 3. ia-core-llm* (5 módulos)
**Propósito:** Integração LLM com Spring AI (Ollama, OpenAI)

**Módulos:**
- `ia-core-llm-model` - Entidades LLM (Conversation, ChatMessage, Prompt)
- `ia-core-llm-service` - Implementação de serviço LLM (496 arquivos - maior módulo)
- `ia-core-llm-service-model` - DTOs LLM
- `ia-core-llm-rest` - Endpoints REST LLM
- `ia-core-llm-view` - UI Vaadin LLM

**Componentes Chave:**
- `ChatService` - Gerenciamento de conversação de chat
- `PromptService` - Gerenciamento de templates de prompt
- `LlmConfigurationProvider` - Configuração LLM
- `AgentService` - Orquestração multi-agente
- `ToolService` - Ferramentas customizadas para agentes
- `SkillService` - Skills de agentes
- `McpServer` - Servidor Model Context Protocol
- `SessionAuditor` - Auditoria de sessão

**Arquitetura:**
```
ia-core-llm-view
    ↓
ia-core-llm-rest
    ↓
ia-core-llm-service
    ↓
ia-core-llm-model
```

**Fluxos Chave:**
1. **Fluxo de Chat:** Entrada do Usuário → LLM → Resposta → Histórico
2. **Fluxo de Orquestração de Agente:** Tarefa → Agente → Ferramentas → LLM → Resultado
3. **Fluxo de Prompt:** Template → Variáveis → Prompt Renderizado → LLM
4. **Fluxo MCP:** Cliente → Servidor MCP → Ferramentas → Resposta

**Preocupações de Segurança:**
- **CRÍTICA:** Ataques de injeção de prompt
- **ALTA:** Exposição de chave de API LLM
- **ALTA:** Sem limitação de taxa em chamadas LLM
- **ALTA:** Sem filtragem de conteúdo em respostas LLM
- **MÉDIA:** Sem timeout de sessão
- **MÉDIA:** Sem validação de template de prompt
- **BAIXA:** Sem limites de tamanho de resposta LLM

**Lista de Verificação para Caça a Bugs:**
- [ ] Verificar se entrada do usuário é sanitizada antes do LLM
- [ ] Verificar se chaves de API LLM são protegidas
- [ ] Verificar se limitação de taxa é implementada
- [ ] Verificar se filtragem de conteúdo é implementada
- [ ] Verificar se timeout de sessão é aplicado
- [ ] Verificar se templates de prompt são validados
- [ ] Verificar se ferramentas de agente são validadas
- [ ] Verificar se servidor MCP é protegido
- [ ] Verificar se auditoria de sessão funciona
- [ ] Verificar se histórico de conversação é limitado

---

### 4. ia-core-quartz* (4 módulos)
**Propósito:** Agendamento de jobs com Quartz

**Módulos:**
- `ia-core-quartz-model` - Entidades de job (JobDetail, JobExecution)
- `ia-core-quartz-service` - Agendamento e execução de jobs
- `ia-core-quartz-service-model` - DTOs de job
- `ia-core-quartz-view` - UI de gerenciamento de jobs

**Componentes Chave:**
- `JobService` - Gerenciamento de jobs
- `SchedulerService` - Gerenciamento de scheduler Quartz
- `JobExecutionService` - Rastreamento de execução
- `TriggerService` - Gerenciamento de triggers

**Arquitetura:**
```
ia-core-quartz-view
    ↓
ia-core-quartz-service
    ↓
ia-core-quartz-model
```

**Fluxos Chave:**
1. **Fluxo de Agendamento de Job:** Definição de Job → Trigger → Scheduler → Execução
2. **Fluxo de Execução de Job:** Trigger → Job → Executar → Resultado → Histórico
3. **Fluxo de Trigger:** Expressão Cron → Trigger → Agendamento

**Preocupações de Segurança:**
- **ALTA:** Sem validação de permissão de execução de job
- **MÉDIA:** Sem validação de parâmetros de job
- **MÉDIA:** Sem timeout de execução de job
- **MÉDIA:** Sem limite de jobs concorrentes
- **BAIXA:** Sem registro de auditoria de execução de job

**Lista de Verificação para Caça a Bugs:**
- [ ] Verificar se permissões de execução de job são validadas
- [ ] Verificar se parâmetros de job são validados
- [ ] Verificar se timeout de execução de job é aplicado
- [ ] Verificar se jobs concorrentes são limitados
- [ ] Verificar se execução de job é auditada
- [ ] Verificar se jobs falhados são retryados corretamente
- [ ] Verificar se expressões cron são validadas
- [ ] Verificar se histórico de job é rastreado

---

### 5. ia-core-security* (4 módulos) - Já Documentado
**Propósito:** Autenticação e autorização

**Status:** Especificações abrangentes já criadas na alteração `ia-core-security-specs`

**Principais Problemas Encontrados:**
- Armazenamento de senha em texto plano
- Chave JWT hardcoded
- Vazamentos de estado thread-local
- Sem aplicação automática de autorização

---

### 6. ia-core-grammar (1 módulo)
**Propósito:** Gramáticas ANTLR para parsing

**Componentes Chave:**
- Arquivos de gramática ANTLR (.g4)
- Parsers e lexers gerados
- Implementações customizadas de visitor/listener

**Arquitetura:**
```
Arquivos de Gramática (.g4)
    ↓
Ferramenta ANTLR
    ↓
Parser/Lexer Gerado
    ↓
Visitor/Listener Customizado
```

**Fluxos Chave:**
1. **Fluxo de Parsing:** String de Entrada → Lexer → Parser → AST → Visitor → Resultado

**Preocupações de Segurança:**
- **MÉDIA:** Sem limites de tamanho de entrada (risco de DoS)
- **MÉDIA:** Sem timeout de parsing
- **BAIXA:** Sem validação de gramática

**Lista de Verificação para Caça a Bugs:**
- [ ] Verificar se tamanho de entrada é limitado
- [ ] Verificar se timeout de parsing é aplicado
- [ ] Verificar se gramática é validada
- [ ] Verificar se tratamento de erros é robusto
- [ ] Verificar se travessia de AST é segura

---

### 7. ia-core-nlp (1 módulo)
**Propósito:** Processamento de linguagem natural

**Componentes Chave:**
- Integração OpenNLP
- Integração Stanford CoreNLP
- Serviços de processamento de texto
- Extração de entidades
- Análise de sentimento

**Arquitetura:**
```
Entrada de Texto
    ↓
Serviço NLP
    ↓
Biblioteca NLP (OpenNLP/CoreNLP)
    ↓
Saída Processada
```

**Fluxos Chave:**
1. **Fluxo de Extração de Entidades:** Texto → NLP → Entidades
2. **Fluxo de Análise de Sentimento:** Texto → NLP → Sentimento
3. **Fluxo de Tokenização:** Texto → NLP → Tokens

**Preocupações de Segurança:**
- **BAIXA:** Sem sanitização de entrada
- **BAIXA:** Sem validação de saída

**Lista de Verificação para Caça a Bugs:**
- [ ] Verificar se entrada é sanitizada
- [ ] Verificar se saída é validada
- [ ] Verificar se modelos NLP são carregados corretamente
- [ ] Verificar se uso de memória é controlado
- [ ] Verificar se timeout de processamento é aplicado

---

### 8. ia-core-report (1 módulo)
**Propósito:** Integração com JasperReports

**Componentes Chave:**
- Gerenciamento de templates de relatório
- Serviço de geração de relatório
- Exportação de relatório (PDF, Excel, etc.)

**Arquitetura:**
```
Template de Relatório (.jrxml)
    ↓
JasperReports
    ↓
Fonte de Dados
    ↓
Relatório Gerado
```

**Fluxos Chave:**
1. **Fluxo de Geração de Relatório:** Template → Dados → JasperReports → Saída
2. **Fluxo de Exportação de Relatório:** Relatório → Formato de Exportação → Arquivo

**Preocupações de Segurança:**
- **MÉDIA:** Sem validação de template de relatório
- **MÉDIA:** Sem validação de parâmetros de relatório
- **BAIXA:** Sem limites de tamanho de relatório

**Lista de Verificação para Caça a Bugs:**
- [ ] Verificar se templates de relatório são validados
- [ ] Verificar se parâmetros de relatório são validados
- [ ] Verificar se tamanho de relatório é limitado
- [ ] Verificar se fonte de dados é protegida
- [ ] Verificar se formatos de exportação são validados
- [ ] Verificar se timeout de geração de relatório é aplicado

---

### 9. ia-core-resilience4j (1 módulo)
**Propósito:** Padrões de resiliência (Circuit Breaker, Retry, Rate Limiter, Time Limiter)

**Componentes Chave:**
- Configuração de Circuit Breaker
- Configuração de Retry
- Configuração de Rate Limiter
- Configuração de Time Limiter
- Integração AOP

**Arquitetura:**
```
Chamada de Método
    ↓
AOP Resilience4j
    ↓
Padrão de Resiliência (CB/Retry/RL/TL)
    ↓
Método Alvo
```

**Fluxos Chave:**
1. **Fluxo de Circuit Breaker:** Chamada → Verificação CB → Executar → Atualizar Estado
2. **Fluxo de Retry:** Chamada → Falha → Retry → Sucesso/Falha
3. **Fluxo de Rate Limiter:** Chamada → Verificação de Taxa → Executar/Rejeitar
4. **Fluxo de Time Limiter:** Chamada → Verificação de Timeout → Executar/Timeout

**Preocupações de Segurança:**
- **BAIXA:** Sem validação de configuração
- **BAIXA:** Sem segurança de métricas

**Lista de Verificação para Caça a Bugs:**
- [ ] Verificar se configuração é validada
- [ ] Verificar se circuit breaker abre corretamente
- [ ] Verificar se lógica de retry funciona corretamente
- [ ] Verificar se limitação de taxa funciona corretamente
- [ ] Verificar se timeout funciona corretamente
- [ ] Verificar se métricas são coletadas
- [ ] Verificar se fallback é executado

---

### 10. Módulos Base

#### ia-core-model
**Propósito:** Entidades e modelos base

**Componentes Chave:**
- `BaseEntity` - Entidade base com TSID, campos de auditoria
- `AbstractEntity` - Implementação de entidade abstrata
- Geração de TSID
- Base de padrão Specification

**Preocupações de Segurança:**
- **BAIXA:** Sem validação em nível de entidade

#### ia-core-service
**Propósito:** Serviços base

**Componentes Chave:**
- `AbstractCrudService` - Serviço CRUD base
- `AbstractService` - Serviço base
- Configuração de serviço
- Publicação de eventos

**Preocupações de Segurança:**
- **MÉDIA:** Sem autorização automática em serviços base

#### ia-core-service-model
**Propósito:** DTOs base

**Componentes Chave:**
- DTOs base
- DTOs de filtro
- DTOs de requisição de busca
- DTOs de resposta

**Preocupações de Segurança:**
- **BAIXA:** Sem validação de DTO por padrão

#### ia-core-rest
**Propósito:** Controllers REST base

**Componentes Chave:**
- Controllers base
- Tratadores de exceção
- Documentação OpenAPI

**Preocupações de Segurança:**
- **MÉDIA:** Sem autorização automática em controllers base

#### ia-core-view
**Propósito:** Componentes Vaadin base

**Componentes Chave:**
- Views base
- Views de formulário
- Views de grade
- Views de diálogo

**Preocupações de Segurança:**
- **MÉDIA:** Sem autorização automática em views base

---

## Preocupações de Segurança Transversais

### 1. Validação de Entrada
- **ALTA:** Muitos módulos carecem de validação de entrada abrangente
- **ALTA:** Sem framework de validação centralizado
- **MÉDIA:** Validação de DTO inconsistente entre módulos

### 2. Sanitização de Saída
- **MÉDIA:** Sem codificação de saída por padrão
- **MÉDIA:** Risco de XSS em templates de comunicação
- **BAIXA:** Sem limites de tamanho de saída

### 3. Autenticação/Autorização
- **CRÍTICA:** Sem autorização automática em serviços base
- **ALTA:** Verificações de autorização manuais e propensas a erros
- **MÉDIA:** Sem framework de autorização centralizado

### 4. Proteção de Dados
- **MÉDIA:** Sem criptografia em repouso por padrão
- **MÉDIA:** Dados sensíveis em logs
- **BAIXA:** Sem mascaramento de dados

### 5. Segurança de API
- **ALTA:** Sem limitação de taxa por padrão
- **MÉDIA:** Sem gerenciamento de chaves de API
- **BAIXA:** Sem aplicação de versionamento de API

### 6. Segurança de Dependências
- **MÉDIA:** Sem verificação automatizada de dependências
- **BAIXA:** Sem geração de SBOM

---

## Estratégia de Caça a Bugs

### Fase 1: Problemas de Segurança Críticos
1. Revisar todos os módulos para armazenamento de senha em texto plano
2. Revisar todos os módulos para secrets hardcoded
3. Revisar todos os módulos para riscos de injeção SQL
4. Revisar todos os módulos para vulnerabilidades XSS
5. Revisar todos os módulos para bypass de autenticação

### Fase 2: Problemas de Alta Prioridade
1. Revisar validação de entrada em todos os módulos
2. Revisar sanitização de saída em todos os módulos
3. Revisar verificações de autorização em todos os módulos
4. Revisar limitação de taxa em todos os módulos
5. Revisar tratamento de erros em todos os módulos

### Fase 3: Problemas de Prioridade Média
1. Revisar logging para exposição de dados sensíveis
2. Revisar caching para problemas de segurança
3. Revisar operações assíncronas para problemas de segurança
4. Revisar operações de arquivo para problemas de segurança
5. Revisar operações de rede para problemas de segurança

### Fase 4: Problemas de Baixa Prioridade
1. Revisar qualidade de código e manutenibilidade
2. Revisar problemas de performance
3. Revisar completude de documentação
4. Revisar cobertura de testes

---

## Prioridade de Módulos para Especificações Detalhadas

### Alta Prioridade (Complexo + Crítico para Segurança)
1. **ia-core-llm*** - Integração LLM, riscos de injeção de prompt
2. **ia-core-communication*** - Email/SMS, riscos de injeção de template
3. **ia-core-security*** - Já documentado

### Prioridade Média (Complexo)
4. **ia-core-quartz*** - Agendamento de jobs
5. **ia-core-flyway*** - Migrações de banco de dados

### Baixa Prioridade (Mais Simples)
6. **ia-core-resilience4j** - Padrões de resiliência
7. **ia-core-report** - Geração de relatórios
8. **ia-core-nlp** - Processamento NLP
9. **ia-core-grammar** - Gramáticas ANTLR

### Módulos Base (Fundação)
10. **ia-core-model** - Entidades base
11. **ia-core-service** - Serviços base
12. **ia-core-rest** - Controllers base
13. **ia-core-view** - Componentes UI base

---

## Próximos Passos

1. Criar especificações detalhadas para ia-core-communication*
2. Criar especificações detalhadas para ia-core-llm*
3. Criar especificações detalhadas para ia-core-quartz*
4. Criar especificações detalhadas para ia-core-flyway*
5. Criar especificações para módulos únicos (grammar, nlp, report, resilience4j)
6. Criar especificações para módulos base
