# Regras de Negócio - Simplificação dos Módulos LLM

## RN001 - Sessão de chat automática

**Descrição:** Se uma sessão de chat não existir para o ID informado, o sistema deve criá-la automaticamente ao receber uma mensagem.

**Escopo:** `LlmChatService.ask()`

**Implementação:**
- Verificar se sessão existe via `LlmSessionService.findBySessionId()`
- Se não existir, criar nova sessão com `LlmSessionService.createSession()`
- Prosseguir com o processamento da mensagem normalmente

## RN002 - Formato de resposta conforme finalidade

**Descrição:** A resposta do LLM deve ser formatada conforme a finalidade especificada (texto simples, JSON, objeto estruturado).

**Escopo:** `LlmChatService.ask()`, `LlmChatService.askWithSystemPrompt()`

**Implementação:**
- Se `finalidade` for nula, retornar `response.content()` (texto simples)
- Se `finalidade` tiver `returnType`, converter resposta para esse tipo e serializar como JSON
- Se conversão falhar, retornar `response.content()` com aviso de log

## RN003 - Agente ativo para execução

**Descrição:** Somente agentes com status ATIVO podem ser executados.

**Escopo:** `LlmAgentService.run()`

**Implementação:**
- Verificar se `agente.ativo == true` antes de executar
- Lançar exceção se agente estiver inativo

## RN004 - Ferramentas autorizadas para agente

**Descrição:** Um agente só pode usar ferramentas que estejam explicitamente associadas a ele.

**Escopo:** `LlmAgentService.run()`, `LlmChatService.askWithSkills()`

**Implementação:**
- Buscar ferramentas associadas ao agente no `LlmAgentRepository`
- Passar apenas ferramentas autorizadas para o `LLMCommunicator`
- Rejeitar ferramentas não associadas ao agente

## RN005 - Sessão de agente requer confirmação para operações críticas

**Descrição:** Operações que podem alterar estado significativo requerem confirmação do usuário.

**Escopo:** `LlmAgentService.run()`, `LlmAgentService.confirm()`

**Implementação:**
- Se resposta contiver marcador `[[CONFIRM]]`, criar sessão pendente
- Aguardar confirmação do usuário antes de prosseguir
- Se usuário cancelar, encerrar execução

## RN006 - Ontologia de contexto isolada por sessão

**Descrição:** Cada sessão conversacional possui sua própria ontologia de contexto isolada.

**Escopo:** `LlmSession.contextoOntologia`

**Implementação:**
- Armazenar ontologia como campo na entidade `LlmSession`
- Isolar por `sessionId`
- Não compartilhar ontologia entre sessões diferentes

## RN007 - Validação de configuração LLM

**Descrição:** Configurações de LLM devem ser validadas antes de serem aplicadas.

**Escopo:** `LlmConfig`

**Implementação:**
- Validar temperaturas entre 0 e 2
- Validar max tokens positivo
- Validar URLs de endpoints (Ollama, MCP)
- Validar chaves de API não vazias quando exigido

## RN008 - Tool OWL genérica

**Descrição:** Todas as operações OWL devem ser executadas através da classe `OwlTool` genérica.

**Escopo:** `OwlTool`, `OwlToolType`

**Implementação:**
- Todas as 60+ classes antigas `Owl*Tool` são substituídas por `OwlTool` com `OwlToolType`
- Novas operações OWL são adicionadas como valores do enum `OwlToolType`
- Não criar novas classes individuais para operações OWL

## RN009 - Configuração centralizada

**Descrição:** Todas as configurações de LLM devem ser acessadas através de `LlmConfig`.

**Escopo:** `LlmConfig`, `LlmModuleProperties`, `SpringAiProperties`

**Implementação:**
- Todas as classes antigas de configuração são marcadas como `@Deprecated`
- Novas leituras de configuração usam `LlmConfig`
- Validação de propriedades obrigatórias na inicialização

## RN010 - Retrocompatibilidade de endpoints REST

**Descrição:** Endpoints REST antigos devem continuar funcionando delegando para os novos.

**Escopo:** `LlmAgentController`, `LlmChatController`, `LlmPromptController`, `LlmOntologyController`, `LlmToolController`

**Implementação:**
- Manter controllers antigos como `@Deprecated`
- Delegar chamadas para os novos controllers
- Log de aviso quando endpoint antigo é usado

## RN011 - Retrocompatibilidade de classes Java

**Descrição:** Classes Java antigas devem continuar funcionando delegando para as novas.

**Escopo:** `ChatService`, `ChatApplicationService`, `ChatOrchestrator`, `ChatContextResolver`, `ChatResponseAdapter`, `AgentSession`, `ContextoConversacao`, etc.

**Implementação:**
- Manter classes antigas como `@Deprecated`
- Delegar chamadas para as novas classes unificadas
- Log de aviso quando classe antiga é instanciada

## RN012 - Testes de unidade obrigatórios

**Descrição:** Toda nova classe deve ter testes de unidade com cobertura mínima de 85%.

**Escopo:** Todas as classes novas criadas na simplificação

**Implementação:**
- Criar testes para `LlmChatService`, `LlmSessionService`, `LlmAgentService`, `OwlTool`, `LlmToolCatalog`
- Manter testes existentes para classes antigas (como referência)
- Executar todos os testes antes de cada fase de migração
