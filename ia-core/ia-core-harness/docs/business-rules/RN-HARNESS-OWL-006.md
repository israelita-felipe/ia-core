# RN-HARNESS-OWL-006 - Checkpoints de Confirmação Humana (G-017)

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| CDU vinculado | UC-100 |

## Visão Geral
Entre cada fase do fluxo do harness, o state.json deve registrar se o checkpoint foi confirmado ou está pendente, e o agente deve pausar aguardando `CONTINUE` explícito.

## Regra

Cada fase tem checkpoint associado; o estado do checkpoint é registrado em state.json; apenas `CONTINUE` explícito é aceito; o agente pausa após cada checkpoint; timestamps são registrados.

## Critérios

- Checkpoint vinculado a cada fase do fluxo
- Status confirmado/pendente registrado em state.json
- Apenas `CONTINUE` explícito avança para a próxima fase
- Timestamps ISO 8601 registrados para cada checkpoint

## Referência
- CDU: UC-100 - Estrutura de Harness com Ontologia OWL 2 DL
- Serviço: HarnessCheckpointService (ia-core-service)
- Módulo: ia-core-harness

## Regras de Negócio

| Nome | Descrição | Critérios | Severidade | Referência CDU |
|------|-----------|-----------|------------|----------------|
| HARNESS-OWL-006.1 | Cada fase deve ter checkpoint associado na ontologia | Indivíduo `Checkpoint` vinculado à fase via `temCheckpoint` | HIGH | UC-100 |
| HARNESS-OWL-006.2 | O estado do checkpoint (confirmado/pendente) deve ser registrado em state.json | Propriedade `statusCheckpoint` no indivíduo | CRITICAL | UC-100 |
| HARNESS-OWL-006.3 | Respostas vagas ("ok", "certo", "pode continuar") NÃO são aceitas como confirmação | Validação de texto da resposta; apenas `CONTINUE` explícito | CRITICAL | UC-100 |
| HARNESS-OWL-006.4 | O agente deve pausar após cada checkpoint antes de avançar | Bloqueio de execução até confirmação | CRITICAL | UC-100 |
| HARNESS-OWL-006.5 | Timestamps de cada checkpoint devem ser registrados | Propriedade `timestampCheckpoint` no indivíduo | HIGH | UC-100 |

## Padrão de Implementação
- state.json.seção checkpoints com fase, timestamp, descrição, status
- Bloqueio de execução entre fases (await CONTINUE)
- Log de tentativas de confirmação

## Referências
- docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- .agents/rules/coding-methodology-governance.md (Gate 5)
- state.json (seção checkpoints)
- config.toml (seção fluxo, aguardar_continuar_entre_fases)