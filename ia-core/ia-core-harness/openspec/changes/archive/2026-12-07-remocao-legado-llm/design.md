# Design: Remoção de Código Legado LLM (revisada)

## Approach
1. Reconhecimento concluído: varredura de `@Deprecated` e chamadores em `ia-core-llm-*` (fora de `target/`).
2. Escavação: mapear dependências de cada candidato (`ChatSession`, `ContextoConversacao`, `LlmModuleProperties`, serviços/views/controllers).
3. Interpretação: classificar como REMOVER, BLOQUEADO ou MANTER com evidência de arquivo/linha.
4. Geração: apenas para itens REMOVER, atualizar chamadores e testes primeiro (Red → Green → Refactor).
5. Remoção: excluir classe fonte apenas se houver equivalente funcional e, para entidades JPA, migração Flyway e validação de persistência/testes.
6. Verificação: compile e testes dos módulos afetados; nenhum import/reference às classes removidas.

## Risks
- `ContextoConversacao` e `LlmModuleProperties` têm chamadores em serviço/view; remoção quebra build.
- Entidades JPA removidas sem Flyway deixam tabelas/orfãs ou quebram `LlmSession` se houver dados históricos.
- `LlmConfig` não cobre `agent`, `ferramenta`, `audit`, `http`; substituir `LlmModuleProperties` exige nova configuração.
- Contratos REST existentes devem ser preservados (ADR-102); não há justificativa para remover um dos 5 controllers consolidados.

## Decisão de controllers REST
Manter todos os 5 controllers atuais: `LlmAgentCardController` (Agent Card/MCP), `LlmAgentController` (agentes), `LlmChatController` (chat), `LlmOntologyController` (ontologias), `LlmPromptController` (prompts/templates). Cada um cobre um domínio consolidado de UC-048. Não foram encontrados controllers legados duplicados no código-fonte. Se o objetivo for exatamente 4, é necessário especificar qual remover e provar que sua funcionalidade está coberta por outro controller.
