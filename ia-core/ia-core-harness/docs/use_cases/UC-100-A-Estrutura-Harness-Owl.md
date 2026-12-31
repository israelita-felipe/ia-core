# UC-100 - Estrutura de Harness com Ontologia OWL 2 DL

## Identificador
UC-100

## Título
Definir Estrutura de Harness via Ontologia OWL 2 DL

## Descrição
Caso de uso para modelar, validar e governar a estrutura completa do harness de agentes ia-core-harness através de uma ontologia OWL 2 DL. A ontologia define classes, propriedades e axiomas que governam: personas, skills, fluxos de extração (Reversa), fases do ciclo de vida, checkpoints de confirmação humana, tasks OpenSpec, artefatos AIUP (CDU/RN/TC), roteamento Alethe, state.json, config.toml, plan.md, rastreabilidade e blast radius. Serve como fonte de verdade semântica para todo o ecossistema do harness.

## Objetivo
Publicar e carregar uma ontologia OWL 2 DL (`harness-estrutura.owl`) que defina a estrutura completa do harness, servindo como fonte de verdade semântica para governança, validação de blast radius, roteamento Alethe, rastreabilidade AIUP↔OpenSpec↔código↔teste, e confiança por afirmação. A ontologia deve ser validada por reasoner (OpenLlet) e SHACL, com consultas SPARQL para geração de matrizes de rastreabilidade.

## Rastreabilidade
- Fonte: Novo caso de uso para governança de estrutura de harness
- Artefato OpenSpec: change `ia-core-ontology-harness-estrutura`
- Documento AUP: este arquivo
- Linked OpenSpec change: ia-core-ontology-harness-estrutura
- Regras vinculadas: RN-HARNESS-OWL-001, RN-HARNESS-OWL-002, RN-HARNESS-OWL-003, RN-HARNESS-OWL-004, RN-HARNESS-OWL-005, RN-HARNESS-OWL-006, RN-HARNESS-OWL-007, RN-HARNESS-OWL-008, RN-HARNESS-OWL-009, RN-HARNESS-OWL-010
- Casos de teste vinculados: TC-HARNESS-OWL-001, TC-HARNESS-OWL-002, TC-HARNESS-OWL-003, TC-HARNESS-OWL-004, TC-HARNESS-OWL-005, TC-HARNESS-OWL-006, TC-HARNESS-OWL-007, TC-HARNESS-OWL-008, TC-HARNESS-OWL-009, TC-HARNESS-OWL-010

## Atores
- Orquestrador de Harness
- Explorador de Conhecimento
- Extrator de Conhecimento
- Validador de Confiança
- Analista de Requisitos
- Gerador OpenSpec
- Codificador
- CodeReview
- Arquiteto
- Sincronizador de Rastreabilidade

## Pré-condições
- Harness ia-core-harness instalado e funcional
- state.json e config.toml existentes
- Alethe global configurado
- OpenSpec CLI disponível
- OWL API + OpenLlet disponíveis (módulo ia-core-llm-service)

## Pós-condições
- Ontologia OWL 2 DL `harness-estrutura.owl` publicada e carregada
- Estrutura do harness definida semanticamente (classes, propriedades, axiomas)
- Regras de negócio ontológicas validadas por reasoner e SHACL
- Consultas SPARQL pré-definidas para governança do harness
- Rastreabilidade entre ontologia, code e specs

## Fluxo Principal
1. O Orquestrador inicia a definição da estrutura de harness
2. O sistema carrega a ontologia OWL 2 DL base no reasoner (OpenLlet)
3. O sistema popula indivíduos OWL a partir de state.json, config.toml, plan.md
4. O sistema valida consistência da ontologia (reasoner + SHACL)
5. O sistema expõe consultas SPARQL para governança do harness
6. O Orquestrador consulta a ontologia antes de cada decisão de fluxo
7. O sistema registra alterações de estrutura como indivíduos OWL (PROV-O)

## Fluxos Alternativos
- AF-1: Ontologia inconsistente - o sistema rejeita a mudança e reporta classes insatisfatíveis
- AF-2: Alethe indisponível - o sistema mantém a ontologia carregada localmente e aguarda reconexão
- AF-3: Dados de estado ausentes - o sistema marca indivíduos como GAP (confiança 🔴) e requer validação humana

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Linked OpenSpec change | ia-core-ontology-harness-estrutura |

---
*Este documento segue o padrão AI Unified Process (AIUP).*