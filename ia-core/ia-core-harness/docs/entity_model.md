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

## Relacionamentos

- Agente 1:N Sessão (um agente pode ter múltiplas sessões)
- Sessão 1:N Mensagem (uma sessão contém múltiplas mensagens)
- Agente 1:N Ferramenta (um agente pode usar múltiplas ferramentas)
- Agente 1:N Skill (um agente pode ter múltiplas skills)
