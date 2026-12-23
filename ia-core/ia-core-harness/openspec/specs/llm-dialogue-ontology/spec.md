# llm-dialogue-ontology Specification

## Purpose

Define os fluxos de diálogo LLM do ia-core em três níveis encadeados: diálogo base, diálogo com ontologia de entendimento (contexto interno, nunca produto) e construção de ontologia de domínio como produto; cobre também ACP como mecanismo padrão, persistência OWL em banco, configuração de agentes por tipo/provider, remoção do caminho legado e testes Vaadin.

## Requirements

### Requirement: Fluxo de diálogo base
O sistema SHALL oferecer um fluxo de diálogo do usuário com o agente LLM em uma sessão identificada, com histórico persistido e resposta retornada pela view.

#### Scenario: Diálogo em sessão existente
- **WHEN** o usuário envia uma mensagem com `sessionId` válido
- **THEN** a mensagem e a resposta são registradas no histórico da sessão
- **AND** a resposta do agente é retornada ao usuário

#### Scenario: Sessão criada automaticamente
- **WHEN** o usuário envia a primeira mensagem sem `sessionId`
- **THEN** uma sessão é criada e retornada na resposta
- **AND** o diálogo prossegue normalmente

### Requirement: ACP como mecanismo padrão de LLM
O sistema SHALL usar o ACP como único mecanismo de acesso ao LLM nos três fluxos de diálogo, sem chamadas diretas a provider LLM.

#### Scenario: Chamada de modelo nos fluxos
- **WHEN** um dos fluxos (diálogo, entendimento ou construção) precisa do modelo
- **THEN** a chamada é feita via `AcpClient`
- **AND** nenhum provider LLM direto é invocado

#### Scenario: ACP indisponível
- **WHEN** o ACP está indisponível
- **THEN** a operação falha com erro de serviço e nada é marcado como sucesso

### Requirement: Ontologia de entendimento como estado interno
O sistema SHALL manter, durante o diálogo, uma ontologia de entendimento dos assuntos, ideias e fluxos conversados, usada apenas para contextualizar a conversa e nunca retornada como produto ao usuário.

#### Scenario: Atualização por turno
- **WHEN** o usuário envia uma mensagem no fluxo de entendimento
- **THEN** a ontologia de entendimento da sessão é atualizada
- **AND** a resposta retornada contém apenas a resposta conversacional

#### Scenario: Falha ao atualizar
- **WHEN** a atualização da ontologia de entendimento falha
- **THEN** o diálogo continua com a última versão válida
- **AND** o erro é registrado

### Requirement: Construção de ontologia de domínio como produto
O sistema SHALL conduzir o usuário em um diálogo que produz uma ontologia de domínio como resultado final, usando a ontologia de entendimento somente para direcionar a conversação.

#### Scenario: Construção guiada
- **WHEN** o usuário inicia uma sessão de construção com um objetivo de domínio
- **THEN** o sistema propõe perguntas direcionadas pela ontologia de entendimento
- **AND** os axiomas extraídos compõem a ontologia produto

#### Scenario: Inconsistência detectada
- **WHEN** a ontologia em construção fica inconsistente
- **THEN** o sistema reporta a inconsistência e solicita esclarecimento antes de concluir

### Requirement: Persistência OWL somente em banco de dados
O sistema SHALL persistir o conteúdo OWL gerado pelos fluxos exclusivamente no banco de dados, sem criar arquivos `.owl`/`.ttl` em filesystem ou TDB.

#### Scenario: Ontologia persistida no banco
- **WHEN** a ontologia produto é concluída
- **THEN** o conteúdo serializado é gravado em `Ontologia.conteudo` e/ou no contexto da sessão
- **AND** nenhum arquivo OWL é criado no filesystem

### Requirement: Remoção do caminho legado de acesso ao LLM

O sistema SHALL remover as classes de acesso ao LLM que ficarem sem uso após o ACP se tornar padrão, e SHALL analisar as migrations Flyway do módulo antes de qualquer limpeza de schema. A remoção SHALL ocorrer somente depois de os fluxos ACP estarem estáveis e testados.

#### Scenario: Classe legada sem uso
- **WHEN** os fluxos ACP estão estáveis e uma classe legada (ex.: `LLMCommunicator`, `ChatResponseAdapter`) não tem referências em main/test
- **THEN** a classe é removida e os testes/documentos afetados são atualizados

#### Scenario: Migration de limpeza
- **WHEN** uma tabela do módulo LLM está órfã (ex.: `CONTEXTO_CONVERSACAO`)
- **THEN** a limpeza é feita por migration versionada, compatível com HSQLDB e PostgreSQL
- **AND** somente após plano de dados (backup/arquivamento) aprovado

### Requirement: Configuração de agentes por tipo e provider
O sistema SHALL permitir configurar no cadastro de agentes o tipo de agente (`CONVERSACIONAL`, `CONVERSACIONAL_COM_CONTEXTO`, `ONTOLOGIA`), o tipo de provider (`OPENCODE`, `KILO`, `OPENAPI`, ...) e os recursos do agente (persona, ferramentas, skills), com URL padrão do provider definida em código e token obtido do ambiente.

#### Scenario: Tipo do agente define o fluxo
- **WHEN** um agente do tipo `CONVERSACIONAL_COM_CONTEXTO` é usado
- **THEN** o fluxo F2 é aplicado (entendimento como contexto)
- **AND** um agente do tipo `ONTOLOGIA` aplica o fluxo F3 (ontologia produto)

#### Scenario: Token do provider
- **WHEN** o agente é configurado com um provider
- **THEN** a URL padrão vem do tipo do provider
- **AND** `Agente.acpApiKey` recebe o token, com precedência sobre `ACP_API_KEY`
- **AND** o token é mascarado em UI/API e não aparece em logs

### Requirement: SDK ACP oficial
O sistema SHALL usar o SDK Java oficial do Agent Client Protocol (`com.agentclientprotocol`) para a comunicação ACP, em vez de um adapter HTTP próprio, e SHALL realizar o tool calling dos agentes pelo ACP.

#### Scenario: Comunicação pelo SDK
- **WHEN** um fluxo precisa do modelo
- **THEN** a chamada usa o cliente do SDK ACP oficial
- **AND** o adapter HTTP legado não é usado (salvo compatibilidade explícita)

#### Scenario: Tool calling via ACP
- **WHEN** o agente precisa executar uma ferramenta
- **THEN** a execução e a permissão passam pelo ACP
- **AND** `ChatApplicationService`/spring-ai-agent-utils é removido quando não houver mais uso

### Requirement: Testes Vaadin dos fluxos
O sistema SHALL ter testes Vaadin cobrindo os três fluxos, com o ACP substituído por stub determinístico.

#### Scenario: Teste de view do fluxo
- **WHEN** o teste Vaadin executa o fluxo pela view
- **THEN** valida a resposta exibida e o estado persistido
- **AND** não faz chamada real ao ACP
