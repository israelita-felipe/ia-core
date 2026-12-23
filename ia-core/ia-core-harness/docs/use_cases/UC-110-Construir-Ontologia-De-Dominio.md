# UC-110 - Construir ontologia de domínio por diálogo

## Identificador
UC-110

## Titulo
Construir ontologia de domínio por diálogo

## Objetivo
Estender o fluxo de entendimento para conduzir o usuário em um diálogo cujo produto final é uma ontologia de domínio, usando a ontologia de entendimento apenas para direcionar a conversação.

## Rastreabilidade
- Fonte: change `llm-dialogue-ontology-flows`
- Artefato OpenSpec: change `llm-dialogue-ontology-flows`
- Documento AUP: este arquivo
- RN vinculados: RN-LLM-003
- TC vinculados: TC-LLM-003
- ADRs relacionados: ADR-003 (Translator), ADR-005 (Domain Events), ADR-040 (CAMPOS)

## Atores
- Usuário
- Agente LLM (ACP)
- Sistema ia-core

## Pré-condições
- Fluxo com ontologia de entendimento implementado (UC-103)
- Serviços OWL e persistência de ontologia disponíveis

## Pós-condições
- Ontologia de domínio final gerada e persistida no banco de dados
- Ontologia de entendimento usada apenas para direcionar perguntas, não exposta como produto
- Progresso e resultado do job consultáveis

## Fluxo principal
1. Usuário inicia uma sessão de construção informando o objetivo do domínio
2. O serviço mantém a ontologia de entendimento do que o usuário já explicou
3. O serviço propõe perguntas direcionadoras usando o entendimento como guia
4. Usuário responde e o serviço extrai axiomas candidatos
5. O serviço valida consistência da ontologia em construção
6. Ao final, o serviço serializa a ontologia de domínio e persiste no banco
7. O serviço retorna progresso e resultado ao usuário

## Fluxos alternativos
- AF-1: usuário corrige o rumo - a ontologia de entendimento é atualizada e o fluxo redireciona
- AF-2: ontologia produto pode ser consultada/exportada serializada do banco

## Fluxos de exceção
- EX-1: inconsistência na ontologia em construção - o serviço reporta e pede esclarecimento antes de concluir
- EX-2: tentativa de gravar OWL em filesystem - bloqueada pela política de persistência em banco

## Regras de negócio
- RN-LLM-003

## Casos de teste
- TC-LLM-003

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
