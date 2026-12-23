# Proposal: Fluxos de Diálogo e Construção de Ontologia via LLM

## Why

A camada de diálogo LLM existe, mas está fragmentada:

- o chat do usuário (`LlmChatService`) não tem um modelo de fluxo extensível;
- o agente conversacional de ontologia (`AgenteConversacionalOntologiaService`) mantém uma ontologia de contexto na sessão, mas nada impede que ela seja devolvida como produto do diálogo;
- o construtor de ontologia (`AgenteConstrutorOntologiaService` + `OntologyBuilderService`) já gera uma ontologia final, porém sem separar explicitamente a ontologia de entendimento (que direciona a conversa) da ontologia produto;
- o acesso ao LLM tem dois caminhos: ACP no chat e `LLMCommunicator`/Spring AI no módulo OWL;
- não há testes Vaadin para esses fluxos.

## What Changes

Três fluxos encadeados, do mais simples para o mais completo:

1. **F1 - Diálogo base** (`UC-108`): conversa com o agente em sessão identificada, via ACP, com histórico.
2. **F2 - Diálogo com ontologia de entendimento** (`UC-109`): estende F1 e, a cada turno, atualiza uma ontologia dos assuntos, ideias e fluxos conversados. Essa ontologia **não é o produto** - é estado interno que contextualiza a conversa.
3. **F3 - Construção de ontologia de domínio** (`UC-110`): estende F2 e conduz o usuário a produzir uma ontologia de domínio como **produto final**, usando a ontologia de entendimento apenas para direcionar perguntas.

Além disso:

- **ACP como mecanismo padrão** para os três fluxos (sem chamadas diretas a provider LLM nos fluxos), com `acp.api-key` lida de `ACP_API_KEY`.
- **Cadastro de agentes por tipo e provider**: `TipoAgente` (conversacional, conversacional com contexto, ontologia) e `ProviderType` (OPENCODE, KILO, OPENAPI...), com URL padrão por provider em código e token via ambiente.
- **OWL persistido em banco** (`Ontologia.conteudo` / `LlmSession.contextoOntologia`), sem arquivos `.owl`/`.ttl` em filesystem.
- **Testes Vaadin** cobrindo os três fluxos.
- **Remoção do legado**: depois de ACP estável, remover as classes que ficam sem uso (`LLMCommunicator`, `ChatResponseAdapter`, demais mortas confirmadas) e analisar as migrations Flyway do módulo (ex.: tabela órfã `CONTEXTO_CONVERSACAO`, substituída por `LLM_SESSION`), com migration de limpeza somente após plano de dados.

## Escopo

- Contratos e serviços dos fluxos F1/F2/F3 em `ia-core-llm-service-model` e `ia-core-llm-service`.
- Endpoints REST em `ia-core-llm-rest`.
- Views Vaadin em `ia-core-llm-view`.
- Testes em `ia-core-llm-view`/`ia-core-view-test`.
- Ajuste do adapter ACP (`AcpClient`) e wiring de configuração.

## Out of Scope

- Substituir toda a stack OWL existente; F3 reutiliza `DefaultOwlService`/`Ontologia`.
- Implementar o protocolo ACP oficial completo se incompatível com o endpoint disponível; a decisão fica registrada no design (D-04).
- Migrar dados históricos de ontologia.

## Impact

| Módulo | Impacto |
|---|---|
| `ia-core-llm-model` | Possível novo campo/entidade de entendimento na sessão |
| `ia-core-llm-service-model` | Novos DTOs de diálogo/entendimento/construção |
| `ia-core-llm-service` | Serviços dos 3 fluxos e separação das ontologias |
| `ia-core-llm-rest` | Endpoints dos fluxos |
| `ia-core-llm-view` | Views de diálogo e construção + testes |
| `ia-core-view-test` | Apoio aos testes Vaadin |

Blast radius esperado: **SOFT** (novos contratos, sem remoção de invariantes), a confirmar com `blast_radius.py`.

## Referências

- Especificação ACP: https://agentclientprotocol.com/protocol/v2/overview
- Change `harness-aging-prune-analysis` (metodologia de referência não se aplica aqui)
- Codebase: `ia-core-llm-service`, `ia-core-llm-view`, `ia-core-llm-rest`
