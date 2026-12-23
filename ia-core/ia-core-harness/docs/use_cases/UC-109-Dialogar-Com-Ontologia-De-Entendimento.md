# UC-109 - Dialogar mantendo ontologia de entendimento

## Identificador
UC-109

## Titulo
Dialogar mantendo ontologia de entendimento

## Objetivo
Estender o fluxo base para, durante o diálogo, capturar em uma ontologia de entendimento os assuntos conversados, ideias e fluxos seguidos, sem que essa ontologia seja o produto entregue ao usuário.

## Rastreabilidade
- Fonte: change `llm-dialogue-ontology-flows`
- Artefato OpenSpec: change `llm-dialogue-ontology-flows`
- Documento AUP: este arquivo
- RN vinculados: RN-LLM-002
- TC vinculados: TC-LLM-002
- ADRs relacionados: ADR-003 (Translator), ADR-005 (Domain Events), ADR-040 (CAMPOS)

## Atores
- Usuário
- Agente LLM (ACP)
- Sistema ia-core

## Pré-condições
- Fluxo base de diálogo implementado (UC-102)
- Modelo de ontologia de entendimento da sessão disponível

## Pós-condições
- Ontologia de entendimento da sessão atualizada após cada turno
- Ontologia de entendimento persistida e usada apenas como contexto do diálogo
- Resposta ao usuário continua sendo apenas a resposta conversacional

## Fluxo principal
1. Usuário envia mensagem (fluxo base)
2. O serviço obtém a ontologia de entendimento atual da sessão
3. O serviço extrai conceitos/relações dos assuntos, ideias e fluxos mencionados
4. O serviço atualiza a ontologia de entendimento da sessão
5. O serviço contextualiza o próximo prompt com essa ontologia
6. A resposta do ACP é devolvida ao usuário sem expor a ontologia como produto

## Fluxos alternativos
- AF-1: ontologia de entendimento vazia - inicializada a partir da primeira mensagem
- AF-2: conceito repetido - funde o indivíduo/axioma em vez de duplicar

## Fluxos de exceção
- EX-1: falha ao atualizar a ontologia de entendimento - o diálogo continua com a última versão válida e o erro é registrado

## Regras de negócio
- RN-LLM-002

## Casos de teste
- TC-LLM-002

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
