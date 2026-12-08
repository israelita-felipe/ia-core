# Casos de Teste - Simplificação dos Módulos LLM

## TC001 - Enviar mensagem de chat simples

**ID:** TC001  
**Cenário:** Usuário envia mensagem e recebe resposta  
**Pré-condições:** Agente LLM disponível, sessão não existe  
**Passos:**
1. Chamar `LlmChatService.ask("Olá", "sessao123", "agente1")`
2. Verificar resposta

**Resultado esperado:**
- Sessão é criada automaticamente (RN001)
- Resposta do LLM é retornada como String
- Nenhuma exceção lançada

## TC002 - Enviar mensagem com template de banco

**ID:** TC002  
**Cenário:** Usar template salvo no banco de dados  
**Pré-condições:** Template existe no banco  
**Passos:**
1. Chamar `LlmChatService.askWithTemplate("template1", parametros, "sessao123")`
2. Verificar resposta

**Resultado esperado:**
- Template é carregado do banco
- Parâmetros são injetados no template
- Resposta do LLM é retornada

## TC003 - Criar sessão de chat

**ID:** TC003  
**Cenário:** Criar nova sessão  
**Pré-condições:** Nenhuma  
**Passos:**
1. Chamar `LlmSessionService.createSession("sessao456", "CHAT", "usuario1", "agente1")`
2. Verificar sessão criada

**Resultado esperado:**
- Sessão é criada com status ATIVA
- ID da sessão é "sessao456"
- Tipo é CHAT
- Usuário é "usuario1"

## TC004 - Encerrar sessão de chat

**ID:** TC004  
**Cenário:** Encerrar sessão ativa  
**Pré-condições:** Sessão ativa existe  
**Passos:**
1. Chamar `LlmSessionService.endSession("sessao456")`
2. Verificar status da sessão

**Resultado esperado:**
- Sessão está com status ENCERRADA
- Data de fim é preenchida
- `isSessionActive("sessao456")` retorna false

## TC005 - Criar agente LLM

**ID:** TC005  
**Cenário:** Criar novo agente  
**Pré-condições:** Ferramentas disponíveis  
**Passos:**
1. Chamar `LlmAgentService.createAgente()` com dados válidos
2. Verificar agente criado

**Resultado esperado:**
- Agente é persistido com ID gerado
- Agente tem status ativo
- Ferramentas estão associadas

## TC006 - Executar agente

**ID:** TC006  
**Cenário:** Executar agente com mensagem  
**Pré-condições:** Agente ativo, ferramentas associadas  
**Passos:**
1. Chamar `LlmAgentService.run()` com mensagem e ID do agente
2. Verificar resposta

**Resultado esperado:**
- Resposta do agente é retornada
- Sessão de agente é criada
- Ferramentas autorizadas são usadas

## TC007 - Confirmar execução de agente

**ID:** TC007  
**Cenário:** Confirmar execução pendente  
**Pré-condições:** Sessão de agente pendente de confirmação  
**Passos:**
1. Chamar `LlmAgentService.confirm()` com confirmação=true
2. Verificar resultado

**Resultado esperado:**
- Execução continua
- Nova resposta é retornada

## TC008 - Listar ferramentas disponíveis

**ID:** TC008  
**Cenário:** Listar ferramentas registradas  
**Pré-condições:** Ferramentas registradas no catálogo  
**Passos:**
1. Chamar `LlmToolCatalog.getAllTools()`
2. Verificar lista retornada

**Resultado esperado:**
- Lista de ferramentas é retornada
- Cada ferramenta tem nome, descrição e tipo

## TC009 - Extrair conceitos de ontologia

**ID:** TC009  
**Cenário:** Extrair conceitos de mensagem  
**Pré-condições:** Sessão conversacional ativa  
**Passos:**
1. Chamar serviço de agente conversacional com mensagem
2. Verificar ontologia atualizada

**Resultado esperado:**
- Conceitos são extraídos da mensagem
- Ontologia de contexto é atualizada
- Resposta enriquecida é retornada

## TC010 - Consultar estatísticas de ontologia

**ID:** TC010  
**Cenário:** Consultar estatísticas  
**Pré-condições:** Ontologia de contexto existe  
**Passos:**
1. Solicitar estatísticas da ontologia
2. Verificar retorno

**Resultado esperado:**
- Número de classes é retornado
- Número de axiomas é retornado
- Outras estatísticas relevantes

## TC011 - OwlTool subclassOf

**ID:** TC011  
**Cenário:** Criar ferramenta OWL para subclasse  
**Pré-condições:** Nenhuma  
**Passos:**
1. Chamar `OwlTool.subclassOf("ClasseA", "ClasseB")`
2. Verificar ferramenta criada

**Resultado esperado:**
- `OwlTool` é criada com tipo SUBCLASS_OF
- Parâmetros contêm subClass="ClasseA" e superClass="ClasseB"

## TC012 - OwlTool equivalentClasses

**ID:** TC012  
**Cenário:** Criar ferramenta OWL para classes equivalentes  
**Pré-condições:** Nenhuma  
**Passos:**
1. Chamar `OwlTool.equivalentClasses("ClasseA", "ClasseB")`
2. Verificar ferramenta criada

**Resultado esperado:**
- `OwlTool` é criada com tipo EQUIVALENT_CLASSES
- Parâmetros contêm class1="ClasseA" e class2="ClasseB"

## TC013 - Endpoint REST de chat

**ID:** TC013  
**Cenário:** Chamar endpoint REST de chat  
**Pré-condições:** Servidor rodando  
**Passos:**
1. Chamar `POST /api/llm/chat/ask` com JSON de requisição
2. Verificar resposta HTTP

**Resultado esperado:**
- Status HTTP 200
- Resposta contém texto do LLM
- Cabeçalhos de resposta estão corretos

## TC014 - Endpoint REST de agente

**ID:** TC014  
**Cenário:** Chamar endpoint REST de agente  
**Pré-condições:** Servidor rodando, agente existe  
**Passos:**
1. Chamar `POST /api/llm/agentes/{id}/executar` com mensagem
2. Verificar resposta HTTP

**Resultado esperado:**
- Status HTTP 200
- Resposta contém resposta do agente
- Sessão de agente é criada

## TC015 - Retrocompatibilidade de endpoint antigo

**ID:** TC015  
**Cenário:** Chamar endpoint antigo  
**Pré-condições:** Endpoint antigo ainda existe como @Deprecated  
**Passos:**
1. Chamar endpoint antigo (ex: `/api/chat-sessions/*`)
2. Verificar resposta

**Resultado esperado:**
- Status HTTP 200
- Resposta é processada pelo novo controller
- Log de aviso é gerado (endpoint antigo)
