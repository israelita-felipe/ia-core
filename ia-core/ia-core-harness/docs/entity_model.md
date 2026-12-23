# Entity Model do Projeto ia-core

Este documento define o modelo de entidades do domínio do projeto ia-core, extraído dos CDU e regras de negócio originais.

## Entidades de Domínio

| Entidade | Descrição | Atributos Principais |
|----------|-----------|---------------------|
| Agente | Entidade autônoma executando tarefas via LLM | id, nome, instruções, modelo, ativo |
| Sessão de Chat | Sessão de conversação com agente LLM | id, usuário, data criação, status |
| Mensagem | Mensagem trocada em uma sessão | id, sessão, conteúdo, autor, timestamp |
| Ferramenta | Capacidade executável por agente | id, nome, descrição, tipo |
| Skill | Habilidade especializada | id, identificador, título, descrição, ativo |
| Configuração Flyway | Versão de migração de banco | versão, descrição, checksum |
| Entidade NLP | Nó ou termo processado por NLP | id, texto, vetor, tipo quantificador |
| JwtTokenRecord | Registro persistente de metadados de token JWT emitido (revogação, rotação, validação offline e auditoria) | id, version, jti, sub, clientId, iat, exp, scopes, status, revokedAt, revokedReason, revokedBy, tokenHash, metadata |

> Nota: `JwtTokenRecord` estende `BaseEntity` (id TSID + version, ADR-015/ADR-020) e usa `jti` como chave funcional única. O atributo `tokenType` (ACCESS/REFRESH) é exigido por OQ-JWT-001 e ainda não existe na entidade. `sub` referencia o usuário do token, que não é uma entidade deste modelo.

## Relacionamentos

- Agente 1:N Sessão (um agente pode ter múltiplas sessões)
- Sessão 1:N Mensagem (uma sessão contém múltiplas mensagens)
- Agente 1:N Ferramenta (um agente pode usar múltiplas ferramentas)
- Agente 1:N Skill (um agente pode ter múltiplas skills)
