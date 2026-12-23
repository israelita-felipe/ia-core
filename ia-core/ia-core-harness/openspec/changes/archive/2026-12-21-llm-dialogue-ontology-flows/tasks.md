# Tasks: Fluxos de Diálogo e Construção de Ontologia via LLM

## Fase 1: Fluxo de Diálogo Base (F1)

- [x] T-001 Definir contratos do fluxo base (`DialogoRequestDTO`/`DialogoResponseDTO`, `FlowMode` DIALOGO/ENTENDIMENTO/CONSTRUCAO) em `ia-core-llm-service-model` [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-002 Implementar `DialogoService` sobre `AcpClient` com garantia de sessão, histórico e formatação de resposta em `ia-core-llm-service` [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-003 Expor endpoint REST do fluxo base em `ia-core-llm-rest` [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-004 Criar view Vaadin do diálogo base (histórico + envio) em `ia-core-llm-view` [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-005 Escrever testes Vaadin do fluxo base com stub ACP em `ia-core-llm-view` [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)

## Fase 2: Fluxo com Ontologia de Entendimento (F2)

- [x] T-010 Definir modelo e persistência da ontologia de entendimento na sessão (`LlmSession.contextoEntendimento`) [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md)
- [x] T-011 Implementar `EntendimentoOntologiaService` (extração de assuntos/ideias/fluxos e atualização por turno) [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md)
- [x] T-012 Garantir que o entendimento não aparece nos DTOs de resposta e é usado apenas para contextualizar o prompt [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md)
- [x] T-013 Criar view Vaadin do fluxo com entendimento em `ia-core-llm-view` [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md)
- [x] T-015 Criar a migration HSQLDB `add_entendimento_fields_to_llm_session` para `LlmSession.contextoEntendimento` [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md)
- [x] T-014 Escrever testes Vaadin do fluxo F2 (atualização do entendimento e não exposição) [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md)

## Fase 3: Fluxo de Construção de Ontologia (F3)

- [x] T-020 Definir contrato do job de construção (progresso/resultado/cancelamento) e modos de fluxo [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md)
- [x] T-021 Implementar `ConstrucaoOntologiaService` usando a ontologia de entendimento como direcionador da conversa [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md)
- [x] T-022 Persistir o OWL exclusivamente no banco (`Ontologia.conteudo`/sessão) e cobrir com teste de ausência de arquivos em filesystem [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md)
- [x] T-023 Criar view Vaadin do fluxo de construção em `ia-core-llm-view` [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md)
- [x] T-024 Escrever testes Vaadin do fluxo F3 (construção guiada e persistência em banco) [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md)

## Fase 4: ACP e Infraestrutura

- [x] T-030 Adicionar o SDK Java oficial do ACP (`acp-core` + `acp-json-jackson3`, ou `acp-spring-boot-starter`) e substituir o adapter HTTP próprio pelo cliente oficial [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-031 Tornar ACP o mecanismo padrão dos três fluxos (properties, wiring) e remover o caminho direto de LLM neles [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-032 Executar a validação manual com token de API via variável de ambiente (nunca gravado no repositório) e registrar as evidências [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)

## Fase 5: Remoção do Legado e Migrations

> Executar somente depois de F1-F3 e ACP estáveis (Gates 1-4). Nada é removido antes da correção do fluxo.

- [x] T-040 Inventariar as classes que viram legado com ACP padrão (`LLMCommunicator`, `ChatResponseAdapter`, `ChatApplicationService`, configs CLI) e decidir manter/remover por item [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-041 Migrar os usos restantes de `LLMCommunicator` (`LoopLLMRaciocinador`, `TextExtractionService`) para `AcpClient` e remover `LLMCommunicator` após o fluxo ACP estar estável [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-042 Remover `ChatResponseAdapter` e demais classes mortas confirmadas (sem referências em main/test), atualizando testes e docs afetados [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-043 Elaborar o plano de dados (backup/arquivamento) da tabela órfã `CONTEXTO_CONVERSACAO` nas 8 migrations Flyway do módulo LLM [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md)
- [x] T-044 Criar a migration HSQLDB (sintaxe PostgreSQL) de `DROP` da tabela `CONTEXTO_CONVERSACAO` após o plano de dados aprovado [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md)
- [x] T-045 Atualizar `.agents/HARNESS.md`, documentação e catálogo se o legado removido estiver referenciado [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)

## Fase 6: Cadastro de Agentes e Providers

- [x] T-050 Definir `TipoAgente` (`CONVERSACIONAL`, `CONVERSACIONAL_COM_CONTEXTO`, `ONTOLOGIA`) e mapear aos fluxos F1/F2/F3 [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-051 Definir `ProviderType` (`OPENCODE`, `KILO`, `OPENAPI`, ...) com URL padrão por tipo em código e token via ambiente [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-052 Ajustar o CRUD de agentes (persona, ferramentas, skills, tipo e provider) em modelo, serviço e view [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-053 Garantir que `Agente.acpApiKey` recebe o token conforme o `ProviderType`, persistido cifrado no banco (máscara na UI/API, sem exposição em logs, precedência sobre `ACP_API_KEY`) [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-054 Configurar `acp.api-key` a partir de `ACP_API_KEY` e `base-url` por provider no `AcpAutoConfiguration` [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)

- [x] T-055 Migrar o tool calling dos agentes para o SDK ACP (tools/permissões) e remover `ChatApplicationService`/spring-ai-agent-utils quando concluído [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-056 Usar os mocks oficiais do `acp-test` (`MockAcpAgent`/`MockAcpClient`) nos testes dos fluxos em vez de stub próprio [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)

**Gate 1:** F1 funcional e testado na view.
**Gate 2:** F2 atualiza o entendimento sem expô-lo.
**Gate 3:** F3 gera e persiste a ontologia produto em banco.
**Gate 4:** ACP único caminho e testes Vaadin verdes.

## Fase 7: Consolidação dos Agentes Legados

- [x] T-060 Remover os services legados de agentes sem consumidores na nova arquitetura (`ConversationalAgentService`, `AgenteConversacionalOntologiaService`, `AgenteConstrutorOntologiaService`, `LoopLLMRaciocinador`, `ExplicadorInconsistencia`, `AnaliseCorpus`, `ExtratorEntidadesRelacoes`, `OntologyBuilderService`, `OntologyMapper`, `ChatContextResolver`) e seus testes [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-061 Remover as views/managers/clientes antigos dos agentes de ontologia (`agenteconversacional/**`, `agenteconstrutor/**`) [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-062 Validar build, testes e gate após a consolidação [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)

## Fase 8: Skills e Ferramentas no ACP

- [x] T-063 Inventariar as ferramentas/tools implementadas (`OwlTool`, metodos `@Tool` do `FerramentaService`, `FerramentaDiscoveryService`, `LlmToolCatalog`, vinculo por IDs do `FerramentaResolver`) e decidir manter/remover [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-064 Avaliar a modelagem de prompt/template/ferramenta e remover o que não é necessário (`TemplateService` sem consumidor, campos sem uso), mantendo `PromptService`, `PromptTemplateService` e `FerramentaService` [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-065 Definir como o `AcpSdkClient` recebe skills/tools: `_meta` no prompt/sessão e/ou servidores MCP no `session/new` [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-066 Implementar a execução das tools do projeto no contexto ACP (servidor MCP das `Ferramenta` registradas ou bridge de execução) e vincular pelos IDs do agente [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-067 Testes cobrindo skills/tools na sessão ACP (transporte em memória / `MockAcpAgent`) [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)

## Fase 9: Servidor MCP com Segurança e Remoção da Modelagem de Prompt/Template/Ferramenta

- [x] T-068 Implementar o servidor MCP expondo as tools Java do projeto, com camada de segurança (autenticação do cliente MCP, autorização por agente/escopo, rate limit, auditoria e isolamento por sessão) [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-069 Remover a modelagem JPA de `Prompt`, `Template`, `TemplateParameter` e `Ferramenta` e derivadas (DTOs, repositórios, serviços, mappers, controllers, views), passando todo texto para o cadastro do `Agente` [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-070 Ajustar consumidores remanescentes (`LlmChatService`, `LlmToolCatalog`, `FerramentaResolver`, `OwlTool`, views) ao cadastro do `Agente` [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-071 Criar migrations Flyway de drop das tabelas de prompt/template/ferramenta após plano de dados [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)
- [x] T-072 Testes dos fluxos e do MCP (com autenticação/autorização) após as remoções [UC-108] [RN-LLM-001] [TC-LLM-001] (docs/use_cases/UC-108-Dialogar-Com-Agente-LLM.md, docs/business-rules/RN-LLM-001-Dialogo-Via-Acp-Com-Sessao.md, docs/test_cases/TC-LLM-001-Dialogo-Base.md)

## Fase 10: Polimento de Modelagem e Segurança de Dados

- [x] T-073 Padronizar a entidade `Ontologia` para `LLM_ONTOLOGIA` com migration e plano de dados [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md)
- [x] T-074 Separar `LlmSessionService` em `LlmSessionService` (ciclo de vida) + `OntologiaSessaoService` (ontologia) + `LlmSessionMapper` [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md)
- [x] T-075 Aplicar `TextLimits`/`@Size` nos campos `@Lob` sem tamanho e anotar contexto/histórico da sessão com LGPD [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md)
