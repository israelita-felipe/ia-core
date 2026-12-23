# Design: Fluxos de Diálogo e Construção de Ontologia via LLM

## Contexto: estado atual do código

| Camada | O que existe hoje | Lacuna |
|---|---|---|
| Chat LLM | `LlmChatService` (unificado), `LlmChatController` (`/ask`, `/template`, `/system-prompt`, `/skills`), `ChatDialog`/`ChatManager`/`ChatClient` (Vaadin) | Sem modelo de fluxo/modo extensível |
| Sessão | `LlmSessionService` (sessão, histórico, status, sessão de ontologia, `contextoOntologia`) | Serviço grande, mistura sessão + ontologia |
| Entendimento | `AgenteConversacionalOntologiaService` cria sessão de ontologia e mantém `contextoOntologia` na sessão | Nada garante que a ontologia de entendimento não seja devolvida como produto |
| Construção | `AgenteConstrutorOntologiaService` (estende o conversacional) + `OntologyBuilderService` (jobs com progresso/resultado/cancelamento) | Não separa ontologia de entendimento (direciona) de ontologia produto |
| Persistência OWL | `Ontologia.conteudo` (String) e `LlmSession.contextoOntologia` (String) no banco; sem TDB no código main | Falta política e teste que garantam "somente banco" |
| ACP | `AcpClientImpl` faz POST HTTP com headers `acp-model`/`acp-api-type`/`acp-session-mode` e Bearer; `EnableAcp`/`AcpAutoConfiguration` | Adapter não segue o ACP oficial (JSON-RPC 2.0); OWL ainda usa `LLMCommunicator` (Spring AI) |
| Testes Vaadin | `ia-core-view-test` com bases TestBench (browser) e bases unitárias de UI mockada | `ia-core-llm-view` não tem testes |

## Consonância com o pedido

| Pedido | Estado | Gap a tratar |
|---|---|---|
| Fluxo de diálogo LLM (base) | Parcial (chat existe) | Modelo de fluxo reutilizável e testável |
| Fluxo que cria ontologia do diálogo sem ser produto | Parcial (contexto na sessão) | Contrato que impeça expô-la como produto |
| Fluxo de construção com ontologia produto | Parcial (`AgenteConstrutorOntologiaService`) | Separação explícita entendimento × produto |
| OWL em banco | Atendido (String no banco) | Política + teste de ausência de arquivos |
| ACP padrão | Parcial | Caminho único nos fluxos + alinhamento do protocolo |
| Testes Vaadin | Infra existe, testes não | Testes dos 3 fluxos |

## Decisions

### D-01: Três fluxos em camadas, um pipeline comum
`DialogoService` (F1) expõe o pipeline: validar → garantir sessão → montar prompt → ACP → persistir → responder.
O modo é explícito (`FlowMode`: `DIALOGO`, `ENTENDIMENTO`, `CONSTRUCAO`) nos DTOs e o mesmo pipeline atende F1/F2 por composição de serviços especializados: `EntendimentoOntologiaService` (F2) mantém a ontologia de contexto usada no prompt; a fase de construção (F3) adicionará `ConstrucaoOntologiaService`.

### D-02: A ontologia de entendimento é estado interno
Ela vive na sessão (`LlmSession.contextoEntendimento`, serializada em Manchester/OWL), é usada apenas para montar o prompt e **nunca** aparece nos DTOs de resposta de F1/F2. Em F3, só a ontologia produto é retornada.

### D-03: OWL somente em banco
Nenhum fluxo grava `.owl`/`.ttl` em filesystem ou TDB. O conteúdo serializado vai para `Ontologia.conteudo` e/ou `LlmSession.contextoOntologia`/`contextoEntendimento`. Teste de integração verifica que nenhum arquivo é criado.

### D-04: ACP como mecanismo padrão, usando o SDK Java oficial
O ACP oficial é JSON-RPC 2.0 bidirecional (`initialize`, `session/new`, `session/prompt`, `session/update`, permissões), com transportes stdio, Streamable HTTP e WebSocket.
Existe SDK Java oficial: `com.agentclientprotocol:acp-core` (0.84.0) + módulo JSON (`acp-json-jackson3` para Spring Boot 4/Jackson 3) ou `acp-spring-boot-starter`. O `acp-test` traz `MockAcpAgent`/`MockAcpClient`.
A change deve:
1. substituir o adapter HTTP próprio (`AcpClientImpl`) pelo SDK oficial;
2. usar `AcpClient` como único caminho LLM nos três fluxos;
3. manter o endpoint legado por configuração apenas se necessário para compatibilidade.

Configuração: `ia-core.llm.acp.api-key` lida de `ACP_API_KEY` (e `base-url` separada de `workingDirectory`). O token é usado **apenas** via variável de ambiente em execuções locais de teste; nunca gravado em código, teste, configuração ou commit.

### D-05: Testes Vaadin
Usar a suíte gratuita já existente baseada em Spring (`ia-core-view-test` + dependências de teste do `ia-core-llm-view`), reaproveitando as bases e testes atuais. O ACP é substituído pelos mocks oficiais do `acp-test` (`MockAcpAgent`/`MockAcpClient`) para testes determinísticos; TestBench (browser) só se estritamente necessário.

### D-06: Reuso do OWL existente
F3 reutiliza `DefaultOwlService` (parse, axioms, consistência) e a entidade `Ontologia`; não cria um segundo mecanismo de serialização.

## Legado e migrations Flyway

Com ACP como padrão, os candidatos a legado (remoção **somente após** os fluxos ACP estarem estáveis e testados):

| Elemento | Situação | Ação proposta |
|---|---|---|
| `owl/service/LLMCommunicator` (Spring AI `ChatClient`) | `LoopLLMRaciocinador` migrado para `LlmChatService`; `TextExtractionService` e `ChatResponseAdapter` removidos | **Removido** |
| `chat/ChatResponseAdapter` | Sem uso real (só Javadoc) | **Removido** |
| `chat/ChatApplicationService` (spring-ai-agent-utils) | `AgentOrchestratorService` migrado para `LlmChatService` | **Removido**, junto das dependências agent-utils |
| `chat/AcpCommunicator` | Sem uso em produção (só testes) | **Removido** |
| `transform/TextExtractionService` | Sem consumidores; extração de mídia fica para change dedicada | **Removido** |
| `LlmModuleProperties.Acp.kilocodeCliPath`/`workingDirectory` | Config do adapter ACP legado por CLI | Mantidos por compatibilidade até decisão do transporte stdio |

Migrations existentes do módulo LLM (8): `create_schema`, `create_prompt_ferramenta_skill_tables`, `create_template_table`, `create_agente_table`, `create_contexto_conversacao_table`, `create_skill_table`, `add_acp_fields_to_llm_agente_table`, `add_ontology_fields_to_llm_session`.

- **`CONTEXTO_CONVERSACAO`**: a entidade `ContextoConversacao` não existe mais (substituída por `LlmSession`); a tabela criada por `VLLM20250210140000` é órfã.
- A remoção da tabela `CONTEXTO_CONVERSACAO` foi aprovada: plano de dados (backup/arquivamento) seguido de migration de `DROP` em HSQLDB (sintaxe PostgreSQL), nunca no mesmo passo da remoção das classes.

### D-07: Tipos de agente e registro de providers
O cadastro de agentes (CRUD de `Agente`) passa a ser a fonte de configuração dos fluxos:

- **`TipoAgente`**: `CONVERSACIONAL` (F1), `CONVERSACIONAL_COM_CONTEXTO` (F2, ontologia de contexto), `ONTOLOGIA` (F3, ontologia como produto).
- **`ProviderType`**: `OPENCODE`, `KILO`, `OPENAPI`, ... Cada tipo tem a URL padrão definida em código; o token vem do ambiente.
- **Configuração do agente**: persona/instruções, ferramentas permitidas, skills e provider.

`Agente.acpApiKey` recebe o token conforme o `ProviderType` definido no cadastro. Precedência: token do cadastro do agente > `ACP_API_KEY` (fallback para execuções locais/testes). A URL padrão é derivada do `ProviderType` em código.
O token é persistido **cifrado** no banco (mascarado em UI/API, nunca em logs) e descriptografado apenas no uso pelo cliente ACP.

## Providers ACP: pesquisa oficial

O ACP é stdio-first: o cliente (IntelliJ, Zed, etc.) lança o agente como subprocesso (`command` + `args` + `env` em `acp.json`), com JSON-RPC sobre stdin/stdout. Não existe URL ACP oficial por provider; URLs existentes são dos servidores HTTP dos próprios CLIs:

| Provider | Comando ACP | Servidor HTTP (não-ACP) | Autenticação |
|---|---|---|---|
| OpenCode | `opencode acp` | `http://127.0.0.1:4096` (`opencode serve`) | `opencode auth login` ou chave do provider |
| Kilo Code | `kilo acp` | `http://127.0.0.1:4096` (`kilo serve`) | `kilo auth login` |
| Gemini CLI | `gemini --acp` | - | `GEMINI_API_KEY`/OAuth |
| Claude Code | `claude-agent-acp` | - | `ANTHROPIC_API_KEY`/login |
| Codex | `codex-acp` | - | `OPENAI_API_KEY`/login |
| Junie (JetBrains) | `junie --acp true` | - | conta JetBrains/BYOK |

O transporte web ACP (Streamable HTTP em `/acp`, com `Authorization: Bearer`) exige um bridge; a autenticação é ortogonal ao protocolo.

## Skills e ferramentas no ACP

| Item | Estado atual | Conclusão |
|---|---|---|
| `Ferramenta` (JPA) + `FerramentaDTO`/`MetadataDTO`/`ActivationDTO` | Existem em `ia-core-llm-model`/`-service-model` | **Manter**: são o registro das tools |
| `FerramentaService` (`@Tool` sync/list), `FerramentaDiscoveryService` | Descobrem beans `@Tool` e persistem metadados | **Manter**: tools são implementadas em código e registradas |
| `OwlTool` | Tool Java de OWL | **Manter**: usado pelo `LlmOntologyController` |
| `FerramentaResolver` / `LlmToolCatalog` | Resolvem ferramentas por ID/identificador | **Manter**: é o vínculo do agente por IDs |
| `PromptService` / `PromptTemplateService` | Usados pelo chat e pelo controller de prompts | **Manter** |
| `TemplateService` | Sem consumidor em produção | **Remover candidato** |
| Skills | Entidade/DTO/repositório; agentes carregam `skills`; `AcpChatRequest.skills` (IDs) | Precisa de decisão de propagação |

O SDK ACP permite passar **servidores MCP** no `session/new` (`McpServerStdio`, `McpServerHttp`, `McpServerSse`) e metadados `_meta` no prompt. As tools do projeto (Java `@Tool`) podem ser expostas ao agente ACP por um servidor MCP, com os IDs das `Ferramenta` vinculando o agente. Alternativa mais simples: injetar skills/instruções no prompt. O `AcpSdkClient` atual envia apenas o texto; esta fase define e implementa a propagação.

## Inventário completo das tools

| Origem | Tools (`@Tool`) | Modelo/registro |
|---|---|---|
| `ia-core-communication-service` | WhatsApp (1), Telegram (3), Email (2), SMS (1), Mensagem (3) | `Ferramenta` + `FerramentaDTO`/`MetadataDTO`/`ActivationDTO` |
| `ia-core-flyway-service` | `AbstractFlywayExecutionService`: count, find, findAll, listSuccessful, listFailed, migrate, migrateToVersion, repair, baseline, clean, validate | `Ferramenta` |
| `ia-core-llm-service` | `FerramentaService`: syncFromDiscovery, listAvailable | `Ferramenta` |
| `ia-core-llm-service` | `OwlTool`: modelo de operações OWL (`subclassOf`, `classAssertion`, ...) | `LlmToolDTO`/`LlmToolCatalog` |
| demais serviços | Nenhum `@Tool` | - |

Descoberta: `FerramentaDiscoveryService` escaneia pacotes configurados e registra beans `@Tool` no banco; agentes se vinculam por IDs (`FerramentaResolver`, `FerramentaActivationDTO.loadForActivation`).

## Decisão: remover a modelagem JPA de Prompt, Template e Ferramenta

Decisão do usuário (2026-12-21): **remover** as entidades `Prompt`, `Template`, `TemplateParameter` e `Ferramenta` e todas as derivadas (DTOs, repositórios, serviços, mappers, controllers e views). Todo texto de configuração passa a vir diretamente do cadastro do `Agente` (classe JPA e derivadas).

Impactos mapeados:
- `LlmChatService` deixa de usar `PromptTemplateService`; o texto vem de `Agente.instrucoes`/campos do agente.
- `LlmPromptController`, `PromptService`, `TemplateService`, `PromptTemplateService`, `LlmToolCatalog`, `FerramentaResolver`, `FerramentaDiscoveryService`, `FerramentaActivationDTO` (que referencia `TemplateDTO`) e as views de prompt/template/ferramenta saem da stack.
- `Skill` não faz parte da decisão e permanece.
- Migrations de drop exigem plano de dados antes (mesma disciplina de `CONTEXTO_CONVERSAO`).

## Servidor MCP com camada de segurança

O SDK ACP aceita servidores MCP no `session/new` (`McpServerStdio/Http/Sse`). O servidor MCP do projeto expõe as tools Java e deve ter:

- **autenticação** do cliente MCP (token por agente/sessão, enviado por header);
- **autorização** por escopo/ferramenta (somente as ferramentas vinculadas ao agente);
- **rate limit** e timeout por chamada;
- **auditoria** (quem, qual ferramenta, argumentos resumidos, resultado/erro) na trilha de log;
- **isolamento por sessão/tenant** - sem compartilhar estado entre sessões;
- **higienização** dos argumentos (sem segredos em log) e validação do JSON de entrada.

## Architecture

```
Vaadin View (F1/F2/F3)
    │
    ▼
REST Controller ──► DialogoService (F1)
                       │  └─► LlmSessionService
                       │  └─► AcpClient (padrão)
                       ▼
                    DialogoComEntendimentoService (F2)
                       │  └─► EntendimentoOntologiaService
                       ▼
                    ConstrucaoOntologiaService (F3)
                       └─► DefaultOwlService + OntologiaRepository (banco)
```

## Riscos e mitigação

| Risco | Mitigação |
|---|---|
| A ontologia de entendimento vazar como produto | D-02 + testes que inspecionam os DTOs de resposta |
| Arquivo OWL gravado em disco | D-03 + teste de integração de ausência de arquivos |
| Divergência do ACP oficial | D-04 com handshake mínimo e compatibilidade configurável |
| Custos de chamadas reais nos testes | Stub ACP nos testes; execução real somente manual com token em env |
| `LlmSessionService` continuar acoplado | Extrair `EntendimentoOntologiaService`/`OntologiaSessaoService` como parte das tasks |
