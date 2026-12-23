# Glossário de Termos de Domínio

Este documento contém os termos de domínio e sinônimos usados no projeto ia-core, extraídos dos CDU e regras de negócio originais.

## Termos de Domínio

| Termo | Definição | Sinônimos |
|-------|-----------|-----------|
| Agente | Entidade autônoma capaz de executar tarefas específicas com base em instruções e contexto | LLM Agent, IA Agent |
| Conversa | Interação sequencial entre usuário e sistema via chat | Chat, Conversation |
| Ferramenta | Capacidade específica executável por um agente | Tool, Function |
| Skill | Habilidade especializada de um agente | Competency |
| Ontologia | Modelo formal de conhecimento sobre um domínio específico | Ontology Model |
| Fluxo de Trabalho | Sequência de etapas para realizar um processo de negócio | Workflow, Processo |
| Requisito Funcional | Capacidade que o sistema deve fornecer | Funcional Requirement |
| Regra de Negócio | Restrição ou diretriz que governa uma operação de negócio | Business Rule |
| JWT | Token assinado usado para autenticação, contendo claims como sub, iat, exp e jti | JSON Web Token |
| Access Token | Token JWT de curta duração usado para acessar recursos protegidos | Token de acesso |
| Refresh Token | Token JWT usado para renovar o access token | Token de renovação |
| jti | Identificador único do token JWT (claim "jti"), usado como chave funcional do registry | JWT ID |
| Token Registry | Registro persistente dos metadados dos tokens emitidos (`JwtTokenRecord`) | Registro de tokens |
| Revogação de Token | Invalidação lógica de um token antes da expiração natural (`status=REVOKED`) | Token revocation |
| Rotação de Token | Renovação de um token com novo prazo ou novo identificador (`jti`) | Token rotation |
| Token Legado | Token emitido antes do registry, sem `jti` ou sem registro correspondente | Legacy token |
