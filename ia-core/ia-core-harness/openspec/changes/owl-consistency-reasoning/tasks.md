# Tasks: Consistência e Raciocínio das Ontologias de Diálogo e Produto

## Fase 1: Contrato e Serviço de Consistência

- [ ] T-001 Definir `ConsistenciaResultDTO` (status, classes insatisfatíveis, axiomas conflitantes, explicações, tipo de ontologia, timestamp) em `ia-core-llm-service-model` [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P0]
- [ ] T-002 Implementar `ConsistenciaOntologiaService` sobre `OpenlletReasonerService`/`DefaultOwlService`, com cache por hash do conteúdo e timeout [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P0]

## Fase 2: Consistência da Ontologia de Entendimento

- [ ] T-010 Gate de consistência após cada atualização da ontologia de entendimento, revertendo o axioma inconsistente [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md) [P1]
- [ ] T-011 Gerar pergunta de esclarecimento a partir da explicação, sem expor a ontologia de entendimento ao usuário [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md) [P1]
- [ ] T-012 Testes do entendimento: axioma consistente aceito, inconsistente revertido e explicado [UC-109] [RN-LLM-002] [TC-LLM-002] (docs/use_cases/UC-109-Dialogar-Com-Ontologia-De-Entendimento.md, docs/business-rules/RN-LLM-002-Ontologia-De-Entendimento-Nao-E-Produto.md, docs/test_cases/TC-LLM-002-Dialogo-Com-Ontologia-De-Entendimento.md) [P1]

## Fase 3: Consistência da Ontologia Produto

- [ ] T-020 Gate de consistência antes de persistir cada axioma da ontologia produto [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P2]
- [ ] T-021 Resultado do job com status de consistência e conclusão somente se a ontologia produto estiver consistente [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P2]
- [ ] T-022 Limite de tentativas de axioma por turno e mensagem de encerramento [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P2]
- [ ] T-023 Testes do produto: consistente conclui, inconsistente bloqueia e explica [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P2]

## Fase 4: Raciocinador

- [ ] T-030 Revisar `OpenlletReasonerService`: timeout, cache e tipos de explicação disponíveis [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P2]
- [ ] T-031 Validar desempenho em ontologias maiores e registrar métricas [UC-110] [RN-LLM-003] [TC-LLM-003] (docs/use_cases/UC-110-Construir-Ontologia-De-Dominio.md, docs/business-rules/RN-LLM-003-Persistencia-Owl-Em-Banco.md, docs/test_cases/TC-LLM-003-Construcao-De-Ontologia.md) [P2]


## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `ConsistenciaOntologia`: 5 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/owl-consistency-reasoning/specs/owl-consistency/spec.md
- `OpenlletReasoner`: 30 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/specs/ia-core/ia-core/llm/cdu/agentes-guiados-por-ontologias.md
