# Casos de Uso - Simplificação dos Módulos LLM

## CDU001 - Enviar mensagem de chat

**ID:** CDU001  
**Título:** Enviar mensagem de chat  
**Descrição:** O usuário envia uma mensagem para um agente LLM e recebe uma resposta.  
**Atores:** Usuário final, Sistema  
**Pré-condições:** Usuário autenticado, agente LLM disponível  
**Pós-condições:** Resposta do LLM retornada ao usuário  

**Fluxo principal:**
1. Usuário envia mensagem via `POST /api/llm/chat/ask`
2. `LlmChatController` recebe a requisição
3. `LlmChatService.ask()` processa a mensagem
4. `LLMCommunicator` envia para o modelo LLM (Ollama/Spring AI)
5. Resposta é retornada ao usuário

**Regras de negócio associadas:**
- RN001: Sessão de chat deve ser criada automaticamente se não existir
- RN002: Resposta deve ser retornada em formato texto ou JSON conforme finalidade

## CDU002 - Criar sessão de chat

**ID:** CDU002  
**Título:** Criar sessão de chat  
**Descrição:** O sistema cria uma nova sessão de chat para um usuário e agente específicos.  
**Atores:** Usuário final, Sistema  
**Pré-condições:** Agente existe no sistema  
**Pós-condições:** Nova sessão de chat criada e ativa  

**Fluxo principal:**
1. Usuário solicita criação de sessão
2. `LlmSessionService.createSession()` cria a sessão
3. Sessão é persistida com status ATIVA
4. ID da sessão é retornado ao usuário

## CDU003 - Encerrar sessão de chat

**ID:** CDU003  
**Título:** Encerrar sessão de chat  
**Descrição:** O sistema encerra uma sessão de chat ativa.  
**Atores:** Usuário final, Sistema  
**Pré-condições:** Sessão de chat ativa existe  
**Pós-condições:** Sessão marcada como ENCERRADA  

**Fluxo principal:**
1. Usuário solicita encerramento da sessão
2. `LlmSessionService.endSession()` é chamado
3. Sessão é marcada como ENCERRADA com data de fim
4. Sessão é removida do cache de sessões ativas

## CDU004 - Criar agente LLM

**ID:** CDU004  
**Título:** Criar agente LLM  
**Descrição:** O sistema cria um novo agente com instruções, modelo e ferramentas associadas.  
**Atores:** Administrador, Desenvolvedor  
**Pré-condições:** Ferramentas e skills disponíveis no sistema  
**Pós-condições:** Novo agente cadastrado e ativo  

**Fluxo principal:**
1. Administrador fornece dados do agente (nome, instruções, modelo, ferramentas)
2. `LlmAgentService.createAgente()` valida e persiste
3. Agente é associado às ferramentas e skills solicitadas
4. Agente é retornado com ID gerado

## CDU005 - Executar agente

**ID:** CDU005  
**Título:** Executar agente  
**Descrição:** O sistema executa um agente com uma mensagem do usuário, podendo usar ferramentas e skills.  
**Atores:** Usuário final  
**Pré-condições:** Agente existe e está ativo  
**Pós-condições:** Resposta do agente retornada  

**Fluxo principal:**
1. Usuário envia mensagem para um agente específico
2. `LlmAgentService.run()` processa a mensagem
3. Sistema constrói prompt do sistema com instruções do agente
4. `LlmChatService.ask()` envia para o LLM
5. Resposta é retornada ao usuário

## CDU006 - Confirmar execução de agente

**ID:** CDU006  
**Título:** Confirmar execução de agente  
**Descrição:** O usuário confirma ou cancela uma execução de agente que requer intervenção humana.  
**Atores:** Usuário final  
**Pré-condições:** Sessão de agente pendente de confirmação  
**Pós-condições:** Execução continua ou é cancelada  

**Fluxo principal:**
1. Usuário recebe solicitação de confirmação
2. Usuário confirma ou cancela
3. `LlmAgentService.confirm()` processa a decisão
4. Se confirmado: execução continua com nova mensagem
5. Se cancelado: execução é encerrada

## CDU007 - Listar ferramentas disponíveis

**ID:** CDU007  
**Título:** Listar ferramentas disponíveis  
**Descrição:** O sistema lista todas as ferramentas e skills disponíveis para uso por agentes.  
**Atores:** Desenvolvedor, Administrador  
**Pré-condições:** Ferramentas cadastradas no sistema  
**Pós-condições:** Lista de ferramentas retornada  

**Fluxo principal:**
1. Usuário solicita lista de ferramentas
2. `LlmToolCatalog.getAllTools()` retorna todas as ferramentas registradas
3. Lista é retornada com metadados (nome, descrição, tipo, parâmetros)

## CDU008 - Extrair conceitos de ontologia

**ID:** CDU008  
**Título:** Extrair conceitos de ontologia  
**Descrição:** O sistema extrai conceitos e relações de uma mensagem do usuário usando ferramentas OWL.  
**Atores:** Usuário, Sistema  
**Pré-condições:** Sessão conversacional ativa com domínio de ontologia  
**Pós-condições:** Conceitos extraídos e adicionados à ontologia de contexto  

**Fluxo principal:**
1. Usuário envia mensagem em uma sessão conversacional
2. `ConversationalAgentService` (agora `LlmAgentService`) processa a mensagem
3. Sistema extrai conceitos usando tools OWL
4. Ontologia de contexto é atualizada
5. Resposta enriquecida é retornada ao usuário

## CDU009 - Consultar estatísticas de ontologia

**ID:** CDU009  
**Título:** Consultar estatísticas de ontologia  
**Descrição:** O sistema retorna estatísticas sobre a ontologia de contexto (número de classes, axiomas, etc.).  
**Atores:** Usuário, Desenvolvedor  
**Pré-condições:** Ontologia de contexto existe  
**Pós-condições:** Estatísticas retornadas  

**Fluxo principal:**
1. Usuário solicita estatísticas
2. Sistema consulta a ontologia de contexto
3. Estatísticas são calculadas e retornadas

## CDU010 - Renovar certificado de agente

**ID:** CDU010  
**Título:** Renovar certificado de agente  
**Descrição:** O sistema renova o certificado digital de um agente (quando aplicável).  
**Atores:** Administrador  
**Pré-condições:** Agente possui certificado existente  
**Pós-condições:** Novo certificado gerado, anterior revogado  

**Fluxo principal:**
1. Administrador solicita renovação
2. Sistema gera novo par de chaves e certificado
3. Novo certificado é associado ao agente
4. Certificado anterior é marcado como REVOKED
