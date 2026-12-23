# UC-018 - Orquestrar Sessao Agentes

## Identificador
UC-018

## Título
Orquestrar Sessao Agentes

## Descrição
Caso de uso migrado do CDU original. Consulte a fonte para detalhes completos.

## Rastreabilidade
- Fonte: CDU original migrado para padrão AIUP
- Artefato OpenSpec: corresponde a change de implementação
- Documento AUP: este arquivo

## Atores
- Usuário Final

## Pré-condições
- Sistema em execução

## Pós-condições
- Caso de uso executado com sucesso

## Objetivo
Avaliar remoção de classes legadas de sessão/agente (`ContextoConversacao`, `AgentSession`, `AgentOrchestratorService`) garantindo que a orquestração de sessões continue usando `LlmSession` e `LlmSessionService`.

## Fluxo principal
1. Identificar chamadores de classes legadas em serviço, repositório, adaptador, testes e views.
2. Migrar chamadores para `LlmSession`/`LlmSessionService` ou demonstrar equivalência funcional.
3. Remover classes legadas somente após compilação e testes aprovados.

## Fluxos alternativos
- Nenhum; classes com chamadores em runtime permanecem bloqueadas até migração aprovada.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Regra de negocio | RN-ORQUESTRAR-SESSAO-AGENTES |
| Caso de teste vinculado | TC-CDU018-cdu018-orquestrar-sessao-agentes |
| Regra vinculada | docs/business-rules/RN-Orquestrar-Sessao-Agentes.md |

---
*Este documento segue o padrão AI Unified Process (AIUP).*

## Rastreabilidade complementar (ia-core-ports-adapters-padronizacao)

- RN: RN-LLM-003, RN-PA-002, RN-PA-004, RN-VIEW-009, RN-VIEW-018
- TC: TC-LLM-003, TC-PA-002, TC-PA-004, TC-VIEW-009, TC-VIEW-018
