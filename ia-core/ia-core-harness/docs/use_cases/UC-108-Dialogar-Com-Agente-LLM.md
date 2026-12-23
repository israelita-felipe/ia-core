# UC-108 - Dialogar com agente LLM (fluxo base)

## Identificador
UC-108

## Titulo
Dialogar com agente LLM (fluxo base)

## Objetivo
Permitir o diálogo do usuário com o agente LLM em uma sessão identificada, usando o ACP como mecanismo padrão de comunicação, com histórico e resposta.

## Rastreabilidade
- Fonte: change `llm-dialogue-ontology-flows`
- Artefato OpenSpec: change `llm-dialogue-ontology-flows`
- Documento AUP: este arquivo
- RN vinculados: RN-LLM-001
- TC vinculados: TC-LLM-001
- ADRs relacionados: ADR-003 (Translator), ADR-005 (Domain Events), ADR-040 (CAMPOS)

## Atores
- Usuário
- Agente LLM (ACP)
- Sistema ia-core

## Pré-condições
- ACP habilitado e configurado (ia-core.llm.acp.enabled)
- Sessão LLM criável/persistível

## Pós-condições
- Mensagem do usuário e resposta do agente registradas no histórico da sessão
- Resposta retornada ao usuário
- Nenhuma chamada direta a provider LLM fora do ACP

## Fluxo principal
1. Usuário envia uma mensagem pela view de diálogo
2. A view chama o endpoint REST de diálogo
3. O serviço valida o texto e garante a sessão existente
4. O serviço monta o prompt (template/system prompt quando houver)
5. O serviço envia a requisição pelo AcpClient
6. O ACP retorna a resposta do agente
7. O serviço persiste pergunta e resposta no histórico da sessão
8. O serviço retorna o DTO de resposta e a view o exibe

## Fluxos alternativos
- AF-1: sem sessionId - uma sessão é criada automaticamente
- AF-2: com templateId - o prompt é montado a partir do template e seus parâmetros
- AF-3: com system prompt - o prompt de sistema sobrescreve o padrão

## Fluxos de exceção
- EX-1: texto vazio - erro de validação, nada é enviado
- EX-2: ACP indisponível - erro de serviço propagado ao usuário
- EX-3: sessão inexistente e não criável - erro de sessão

## Regras de negócio
- RN-LLM-001

## Casos de teste
- TC-LLM-001

## Nivel de confiança
🟢 CONFIRMED (baseado no código atual e nos requisitos da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-llm-model, ia-core-llm-service-model, ia-core-llm-service, ia-core-llm-rest, ia-core-llm-view |
| Linked OpenSpec change | llm-dialogue-ontology-flows |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
