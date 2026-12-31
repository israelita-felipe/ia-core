# RN-HARNESS-OWL-004 - Delegação via Alethe Governada por Ontologia

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| CDU vinculado | UC-100 |

## Visão Geral
Toda delegação de tarefa via Alethe global deve ser precedida por consulta à ontologia OWL 2 DL para validar classificação, especialização do worker e blast radius.

## Regra

Antes de cada despacho, a tarefa deve ser classificada na ontologia; a especialização do worker deve ser derivada da ontologia; o blast radius deve ser calculado e registrado; classificação HARD requer aprovação humana; workers não fazem commit; máximo de uma camada de delegação aninhada.

## Critérios

- Classificação registrada antes de cada despacho
- Especialização do worker correta selecionada
- Aprovação humana registrada para classificação HARD
- Nenhum commit realizado por workers
- Máximo de uma camada de delegação aninhada

## Referência
- CDU: UC-100 - Estrutura de Harness com Ontologia OWL 2 DL
- Serviço: HarnessAletheRouter (ia-core-service)
- Módulo: ia-core-harness

## Regras de Negócio

| Nome | Descrição | Critérios | Severidade | Referência CDU |
|------|-----------|-----------|------------|----------------|
| HARNESS-OWL-004.1 | Antes de cada despacho, a tarefa deve ser classificada (baixa/media/alta/critica) na ontologia | Indivíduo `ClassificacaoTarefa` com nível definido | CRITICAL | UC-100 |
| HARNESS-OWL-004.2 | A especialização do worker (navigator/editor/qa-engineer/executor/opencode) deve ser derivada da ontologia | Propriedade `requerEspecializacao` ligando task tipo à especialização | CRITICAL | UC-100 |
| HARNESS-OWL-004.3 | O blast radius (HARD/SOFT/AUTO) deve ser calculado e registrado na ontologia antes da implementação | Indivíduo `ClassificacaoBlastRadius` vinculado à task | CRITICAL | UC-100 |
| HARNESS-OWL-004.4 | Classificação HARD requer aprovação humana explícita registrada na ontologia | Indivíduo `AprovacaoHumana` com timestamp e decisor | CRITICAL | UC-100 |
| HARNESS-OWL-004.5 | Workers NÃO podem fazer commit; apenas humano ou processo separado | Axioma OWL que impede worker de ter permissão `commit` | CRITICAL | UC-100 |
| HARNESS-OWL-004.6 | Máximo de uma camada de delegação aninhada via Alethe | Restrição de cardinalidade na propriedade `delegadaPara` | HIGH | UC-100 |

## Padrão de Implementação
- Consultar ontologia antes de cada despacho Alethe
- SHACL valida classificação e blast radius
- Registro PROV-O de cada decisão de roteamento

## Referências
- docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- .agents/rules/delegate-tasks-via-alethe.md
- .agents/alethe-worker-config.json
- scripts/blast_radius.py