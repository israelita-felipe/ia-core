# Tasks: Cobertura de Testes do ia-core

## Fase 1: Configuração do Gate

- [x] T-001 Definir metas de cobertura por módulo e exclusões justificadas no pom pai [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-002 Vincular `jacoco:check` ao `verify` com a meta mínima por módulo [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)

## Fase 2: Serviços

- [x] T-010 Ampliar testes do `ia-core-service` (base de serviços, validação e specifications) [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-011 Ampliar testes do `ia-core-security-service` (regras, validadores, adapters, JWT) [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-012 Ampliar testes do `ia-core-communication-service` (envio, estratégias, contatos) [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-013 Ampliar testes do `ia-core-llm-service` (chat, sessão, ontologia, ACP, MCP) [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)

## Fase 3: Views

- [x] T-020 Ampliar testes do `ia-core-security-view` (view models, managers) [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-021 Ampliar testes do `ia-core-communication-view` [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-022 Ampliar testes do `ia-core-quartz-view` [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-023 Ampliar testes do `ia-core-llm-view` (diálogo, construção e formulários) [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)

## Fase 4: Medição

- [x] T-030 Executar `jacoco:report`/`jacoco:check` e registrar a tabela antes/depois por módulo [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)
- [x] T-031 Publicar o relatório de cobertura em `docs/reviews/` [UC-019] [RN-PA-001] [TC-PA-001] (docs/use_cases/UC-019-operacoescrudservico.md, docs/business-rules/RN-PA-001-dependencia-inward.md, docs/test_cases/TC-PA-001-port-adapter-compliance.md)
