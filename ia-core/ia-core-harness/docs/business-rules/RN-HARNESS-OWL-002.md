# RN-HARNESS-OWL-002 - Fluxo de Extração Governado por Ontologia

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| CDU vinculado | UC-100 |

## Visão Geral
O fluxo de extração do harness (descricao → extracao_conhecimento → validacao_confianca → especificar_aup → gerar_openspec → implementar → code_review → sincronizar_rastreabilidade → aprovado) deve ser modelado na ontologia OWL 2 DL e validado por reasoner.

## Regra

O fluxo de extração deve ser uma sequência ordenada de fases na ontologia, com transições validadas por reasoner e SHACL.

## Critérios

- 9 fases definidas como indivíduos ou classes com ordem
- Não é possível pular fases
- Cada fase tem checkpoints associados

## Referência
- CDU: UC-100 - Estrutura de Harness com Ontologia OWL 2 DL
- Serviço: HarnessFlowValidator (ia-core-service)
- Módulo: ia-core-harness

## Regras de Negócio

| Nome | Descrição | Critérios | Severidade | Referência CDU |
|------|-----------|-----------|------------|----------------|
| HARNESS-OWL-002.1 | O fluxo de extração deve ser uma sequência ordenada de fases na ontologia | 9 fases definidas como indivíduos ou classes com ordem | CRITICAL | UC-100 |
| HARNESS-OWL-002.2 | Transições entre fases devem respeitar axiomas de precedência | Não é possível pular fases; validação por reasoner | CRITICAL | UC-100 |
| HARNESS-OWL-002.3 | Cada fase deve ter checkpoints associados na ontologia | Checkpoint vinculado à fase via propriedade `temCheckpoint` | HIGH | UC-100 |
| HARNESS-OWL-002.4 | Checkpoint de confirmação humana (G-017) deve ser modelado como classe `CheckpointHumano` | Estado confirmado/pendente rastreável na ontologia | CRITICAL | UC-100 |
| HARNESS-OWL-002.5 | A fase_atual em state.json deve ser consistente com a ontologia | Diferença entre state.json e ontologia gera violação SHACL | HIGH | UC-100 |

## Padrão de Implementação
- Validar transições de fase com SHACL shapes
- Reasoner verifica consistência da sequência de fases
- SPARQL consulta qual é a próxima fase válida

## Referências
- docs/use_cases/UC-100-A-Estrutura-Harness-Owl.md
- .agents/HARNESS.md
- config.toml (seção fluxo)