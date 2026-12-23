# Tasks: Revisão de Clean Code e Javadoc em todos os módulos ia-core-*

## Fase 1: Preparação e Padrões

- [x] T-010 Criar `docs/reviews/clean-code-javadoc-checklist.md` com checklist padronizado de revisão por classe [UC-092] [RN-CCJD-001] [TC-CCJD-001] (docs/use_cases/UC-092-Preparacao-E-Padroes-De-Revisao.md, docs/business-rules/RN-CCJD-001-Checklist-de-revisao-padronizado-por-classe.md, docs/test_cases/TC-CCJD-001-Checklist-e-convencoes-de-revisao.md)
- [x] T-011 Criar `docs/reviews/naming-convention.md` com convenções de命名 por camada e tipo de classe [UC-092] [RN-CCJD-001] [TC-CCJD-001] (docs/use_cases/UC-092-Preparacao-E-Padroes-De-Revisao.md, docs/business-rules/RN-CCJD-001-Checklist-de-revisao-padronizado-por-classe.md, docs/test_cases/TC-CCJD-001-Checklist-e-convencoes-de-revisao.md)
- [x] T-012 Criar `checkstyle/checkstyle.xml` na raiz de cada módulo para validação automática de imports e formatação [UC-093] [RN-CCJD-002] [TC-CCJD-002] (docs/use_cases/UC-093-Ferramentas-De-Analise-De-Qualidade.md, docs/business-rules/RN-CCJD-002-Checkstyle-e-script-de-analise-configurados.md, docs/test_cases/TC-CCJD-002-Analise-automatizada-de-qualidade.md)
- [x] T-013 Criar script `scripts/analyze-code-quality.py` para contagem de classes sem javadoc, métodos longos, mágic numbers, código morto [UC-093] [RN-CCJD-002] [TC-CCJD-002] (docs/use_cases/UC-093-Ferramentas-De-Analise-De-Qualidade.md, docs/business-rules/RN-CCJD-002-Checkstyle-e-script-de-analise-configurados.md, docs/test_cases/TC-CCJD-002-Analise-automatizada-de-qualidade.md)
- [x] T-014 Definir ordem de prioridade de revisão dos módulos (model → service → rest → view → security → llm → outros) [UC-092] [RN-CCJD-001] [TC-CCJD-001] (docs/use_cases/UC-092-Preparacao-E-Padroes-De-Revisao.md, docs/business-rules/RN-CCJD-001-Checklist-de-revisao-padronizado-por-classe.md, docs/test_cases/TC-CCJD-001-Checklist-e-convencoes-de-revisao.md)

**Gate 1:** Checklist, convenções, checkstyle e script de análise criados; ordem de prioridade definida.

## Fase 2: Módulos de Modelo (Model)

- [x] T-020 Revisar `ia-core-model`: javadoc em entidades, DTOs, enums; clean code em classes públicas [UC-094] [RN-CCJD-003] [TC-CCJD-003] (docs/use_cases/UC-094-Revisao-Dos-Modulos-De-Modelo.md, docs/business-rules/RN-CCJD-003-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-003-Revisao-dos-modulos-de-modelo.md)
- [x] T-021 Revisar `ia-core-service-model`: javadoc em modelos de serviço [UC-094] [RN-CCJD-003] [TC-CCJD-003] (docs/use_cases/UC-094-Revisao-Dos-Modulos-De-Modelo.md, docs/business-rules/RN-CCJD-003-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-003-Revisao-dos-modulos-de-modelo.md)
- [x] T-022 Revisar `ia-core-model-test`: javadoc em classes de teste utilitárias [UC-094] [RN-CCJD-003] [TC-CCJD-003] (docs/use_cases/UC-094-Revisao-Dos-Modulos-De-Modelo.md, docs/business-rules/RN-CCJD-003-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-003-Revisao-dos-modulos-de-modelo.md)
- [x] T-023 Revisar `ia-core-grammar`: javadoc em classes de gramática [UC-094] [RN-CCJD-003] [TC-CCJD-003] (docs/use_cases/UC-094-Revisao-Dos-Modulos-De-Modelo.md, docs/business-rules/RN-CCJD-003-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-003-Revisao-dos-modulos-de-modelo.md)

**Gate 2:** Módulos de modelo revisados com javadoc e clean code aplicados.

## Fase 3: Módulos de Serviço (Service)

- [x] T-030 Revisar `ia-core-service`: javadoc em serviços de negócio, validadores, mappers [UC-095] [RN-CCJD-004] [TC-CCJD-004] (docs/use_cases/UC-095-Revisao-Do-Modulo-De-Servico.md, docs/business-rules/RN-CCJD-004-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-004-Revisao-do-modulo-de-servico.md)
- [x] T-031 Revisar `ia-core-service-test`: javadoc em classes de teste de serviço [UC-095] [RN-CCJD-004] [TC-CCJD-004] (docs/use_cases/UC-095-Revisao-Do-Modulo-De-Servico.md, docs/business-rules/RN-CCJD-004-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-004-Revisao-do-modulo-de-servico.md)

**Gate 3:** Módulos de serviço revisados com javadoc e clean code aplicados.

## Fase 4: Módulos de Segurança (Security)

- [x] T-040 Revisar `ia-core-security-model`: javadoc em entidades de segurança, JWT, LGPD [UC-096] [RN-CCJD-005] [TC-CCJD-005] (docs/use_cases/UC-096-Revisao-Dos-Modulos-De-Seguranca.md, docs/business-rules/RN-CCJD-005-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-005-Revisao-dos-modulos-de-seguranca.md)
- [x] T-041 Revisar `ia-core-security-service`: javadoc em handlers, filtros, configurações, serviços de auditoria [UC-096] [RN-CCJD-005] [TC-CCJD-005] (docs/use_cases/UC-096-Revisao-Dos-Modulos-De-Seguranca.md, docs/business-rules/RN-CCJD-005-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-005-Revisao-dos-modulos-de-seguranca.md)
- [x] T-042 Revisar `ia-core-security-service-model`: javadoc em modelos de segurança [UC-096] [RN-CCJD-005] [TC-CCJD-005] (docs/use_cases/UC-096-Revisao-Dos-Modulos-De-Seguranca.md, docs/business-rules/RN-CCJD-005-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-005-Revisao-dos-modulos-de-seguranca.md)
- [x] T-043 Revisar `ia-core-security-view`: javadoc em views de segurança [UC-096] [RN-CCJD-005] [TC-CCJD-005] (docs/use_cases/UC-096-Revisao-Dos-Modulos-De-Seguranca.md, docs/business-rules/RN-CCJD-005-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-005-Revisao-dos-modulos-de-seguranca.md)

**Gate 4:** Módulos de segurança revisados com javadoc e clean code aplicados.

## Fase 5: Módulos de LLM

- [x] T-050 Revisar `ia-core-llm-model`: javadoc em modelos de LLM, OWL, ferramentas [UC-097] [RN-CCJD-006] [TC-CCJD-006] (docs/use_cases/UC-097-Revisao-Dos-Modulos-De-Llm.md, docs/business-rules/RN-CCJD-006-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-006-Revisao-dos-modulos-de-LLM.md)
- [x] T-051 Revisar `ia-core-llm-service`: javadoc em serviços OWL, LLM, agentes, ponte ontológica [UC-097] [RN-CCJD-006] [TC-CCJD-006] (docs/use_cases/UC-097-Revisao-Dos-Modulos-De-Llm.md, docs/business-rules/RN-CCJD-006-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-006-Revisao-dos-modulos-de-LLM.md)
- [x] T-052 Revisar `ia-core-llm-service-model`: javadoc em modelos de serviço LLM [UC-097] [RN-CCJD-006] [TC-CCJD-006] (docs/use_cases/UC-097-Revisao-Dos-Modulos-De-Llm.md, docs/business-rules/RN-CCJD-006-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-006-Revisao-dos-modulos-de-LLM.md)
- [x] T-053 Revisar `ia-core-llm-rest`: javadoc em controllers REST de LLM [UC-097] [RN-CCJD-006] [TC-CCJD-006] (docs/use_cases/UC-097-Revisao-Dos-Modulos-De-Llm.md, docs/business-rules/RN-CCJD-006-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-006-Revisao-dos-modulos-de-LLM.md)
- [x] T-054 Revisar `ia-core-llm-view`: javadoc em views de LLM [UC-097] [RN-CCJD-006] [TC-CCJD-006] (docs/use_cases/UC-097-Revisao-Dos-Modulos-De-Llm.md, docs/business-rules/RN-CCJD-006-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-006-Revisao-dos-modulos-de-LLM.md)

**Gate 5:** Módulos de LLM revisados com javadoc e clean code aplicados.

## Fase 6: Módulos de Comunicação

- [x] T-060 Revisar `ia-core-communication-model`: javadoc em modelos de comunicação [UC-098] [RN-CCJD-007] [TC-CCJD-007] (docs/use_cases/UC-098-Revisao-Dos-Modulos-De-Comunicacao.md, docs/business-rules/RN-CCJD-007-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-007-Revisao-dos-modulos-de-comunicacao.md)
- [x] T-061 Revisar `ia-core-communication-service`: javadoc em serviços de envio, templates, contatos [UC-098] [RN-CCJD-007] [TC-CCJD-007] (docs/use_cases/UC-098-Revisao-Dos-Modulos-De-Comunicacao.md, docs/business-rules/RN-CCJD-007-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-007-Revisao-dos-modulos-de-comunicacao.md)
- [x] T-062 Revisar `ia-core-communication-service-model`: javadoc em modelos de serviço de comunicação [UC-098] [RN-CCJD-007] [TC-CCJD-007] (docs/use_cases/UC-098-Revisao-Dos-Modulos-De-Comunicacao.md, docs/business-rules/RN-CCJD-007-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-007-Revisao-dos-modulos-de-comunicacao.md)
- [x] T-063 Revisar `ia-core-communication-rest`: javadoc em controllers REST de comunicação [UC-098] [RN-CCJD-007] [TC-CCJD-007] (docs/use_cases/UC-098-Revisao-Dos-Modulos-De-Comunicacao.md, docs/business-rules/RN-CCJD-007-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-007-Revisao-dos-modulos-de-comunicacao.md)
- [x] T-064 Revisar `ia-core-communication-view`: javadoc em views de comunicação [UC-098] [RN-CCJD-007] [TC-CCJD-007] (docs/use_cases/UC-098-Revisao-Dos-Modulos-De-Comunicacao.md, docs/business-rules/RN-CCJD-007-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-007-Revisao-dos-modulos-de-comunicacao.md)

**Gate 6:** Módulos de comunicação revisados com javadoc e clean code aplicados.

## Fase 7: Módulos de Quartz, Flyway e Outros

- [x] T-070 Revisar `ia-core-quartz-model`: javadoc em modelos de Quartz [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)
- [x] T-071 Revisar `ia-core-quartz-service`: javadoc em jobs, schedulers, triggers [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)
- [x] T-072 Revisar `ia-core-quartz-service-model`: javadoc em modelos de serviço Quartz [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)
- [x] T-073 Revisar `ia-core-quartz-view`: javadoc em views de Quartz [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)
- [x] T-074 Revisar `ia-core-flyway-model`: javadoc em modelos de Flyway [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)
- [x] T-075 Revisar `ia-core-flyway-service`: javadoc em serviços de migração [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)
- [x] T-076 Revisar `ia-core-flyway-service-model`: javadoc em modelos de serviço Flyway [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)
- [x] T-077 Revisar `ia-core-flyway-view`: javadoc em views de Flyway [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)
- [x] T-078 Revisar `ia-core-report`: javadoc em serviços de relatório [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)
- [x] T-079 Revisar `ia-core-nlp`: javadoc em classes de NLP [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)
- [x] T-080 Revisar `ia-core-resilience4j`: javadoc em classes de resiliência [UC-099] [RN-CCJD-008] [TC-CCJD-008] (docs/use_cases/UC-099-Revisao-De-Quartz-Flyway-E-Utilitarios.md, docs/business-rules/RN-CCJD-008-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-008-Revisao-de-Quartz-Flyway-e-utilitarios.md)

**Gate 7:** Módulos de Quartz, Flyway e outros revisados com javadoc e clean code aplicados.

## Fase 8: Módulo Harness e Testes

- [x] T-081 Revisar `ia-core-harness`: javadoc em classes de harness, OpenSpec, skills [UC-100] [RN-CCJD-009] [TC-CCJD-009] (docs/use_cases/UC-100-Revisao-De-Harness-E-Modulos-De-Teste.md, docs/business-rules/RN-CCJD-009-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-009-Revisao-de-harness-e-modulos-de-teste.md)
- [x] T-082 Revisar `ia-core-test`: javadoc em classes utilitárias de teste [UC-100] [RN-CCJD-009] [TC-CCJD-009] (docs/use_cases/UC-100-Revisao-De-Harness-E-Modulos-De-Teste.md, docs/business-rules/RN-CCJD-009-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-009-Revisao-de-harness-e-modulos-de-teste.md)
- [x] T-083 Revisar `ia-core-view-test`: javadoc em classes de teste de view [UC-100] [RN-CCJD-009] [TC-CCJD-009] (docs/use_cases/UC-100-Revisao-De-Harness-E-Modulos-De-Teste.md, docs/business-rules/RN-CCJD-009-Revisao-de-modulo-com-relatorio-e-build-verde.md, docs/test_cases/TC-CCJD-009-Revisao-de-harness-e-modulos-de-teste.md)
- [x] T-084 Executar script de análise de qualidade em todos os módulos e gerar relatório final [UC-101] [RN-CCJD-010] [TC-CCJD-010] (docs/use_cases/UC-101-Metricas-E-Relatorio-Final.md, docs/business-rules/RN-CCJD-010-Metricas-de-qualidade-consolidadas.md, docs/test_cases/TC-CCJD-010-Metricas-e-relatorio-final.md)

**Gate 8:** Todos os módulos revisados; relatório final de qualidade gerado.

## Fase 9: Métricas e Observabilidade

- [x] T-090 Definir métricas de qualidade: cobertura de javadoc, número de violações clean code, métodos longos, mágic numbers [UC-101] [RN-CCJD-010] [TC-CCJD-010] (docs/use_cases/UC-101-Metricas-E-Relatorio-Final.md, docs/business-rules/RN-CCJD-010-Metricas-de-qualidade-consolidadas.md, docs/test_cases/TC-CCJD-010-Metricas-e-relatorio-final.md)
- [x] T-091 Gerar relatório de métricas antes e depois da revisão [UC-101] [RN-CCJD-010] [TC-CCJD-010] (docs/use_cases/UC-101-Metricas-E-Relatorio-Final.md, docs/business-rules/RN-CCJD-010-Metricas-de-qualidade-consolidadas.md, docs/test_cases/TC-CCJD-010-Metricas-e-relatorio-final.md)
- [x] T-092 Documentar lições aprendidas e recomendações para futuras revisões [UC-101] [RN-CCJD-010] [TC-CCJD-010] (docs/use_cases/UC-101-Metricas-E-Relatorio-Final.md, docs/business-rules/RN-CCJD-010-Metricas-de-qualidade-consolidadas.md, docs/test_cases/TC-CCJD-010-Metricas-e-relatorio-final.md)

**Gate 9:** Métricas definidas e relatório final entregue.

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py ia-core-clean-code-javadoc-review`
2. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
3. **Ao concluir Fase 9:** Declarar change concluída
4. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| UC | CDU original | Descrição |
|-----|-----------|
| UC-092 | CDU-CCJD-001 | Checklist de revisão, convenções de命名, ordem de prioridade |
| UC-093 | CDU-CCJD-002 | Configuração Checkstyle, script de análise de qualidade |
| UC-094 | CDU-CCJD-003 | Revisão de módulos de modelo (model, service-model, model-test, grammar) |
| UC-095 | CDU-CCJD-004 | Revisão de módulos de serviço (service, service-test) |
| UC-096 | CDU-CCJD-005 | Revisão de módulos de segurança (security-model, security-service, security-service-model, security-view) |
| UC-097 | CDU-CCJD-006 | Revisão de módulos de LLM (llm-model, llm-service, llm-service-model, llm-rest, llm-view) |
| UC-098 | CDU-CCJD-007 | Revisão de módulos de comunicação (communication-model, communication-service, communication-service-model, communication-rest, communication-view) |
| UC-099 | CDU-CCJD-008 | Revisão de módulos de Quartz, Flyway, report, NLP, resilience4j |
| UC-100 | CDU-CCJD-009 | Revisão de módulos de harness, testes (harness, test, view-test) |
| UC-101 | CDU-CCJD-010 | Métricas de qualidade, relatório final |

| RN | Descrição |
|----|-----------|
| RN-CCJD-001 | Checklist de revisão padronizado por classe |
| RN-CCJD-002 | Checkstyle e script de análise configurados |
| RN-CCJD-003 | Módulos de modelo revisados com javadoc e clean code |
| RN-CCJD-004 | Módulos de serviço revisados com javadoc e clean code |
| RN-CCJD-005 | Módulos de segurança revisados com javadoc e clean code |
| RN-CCJD-006 | Módulos de LLM revisados com javadoc e clean code |
| RN-CCJD-007 | Módulos de comunicação revisados com javadoc e clean code |
| RN-CCJD-008 | Módulos de Quartz, Flyway e outros revisados com javadoc e clean code |
| RN-CCJD-009 | Módulos de harness e testes revisados com javadoc e clean code |
| RN-CCJD-010 | Métricas definidas e relatório final entregue |

| TC | Descrição |
|----|-----------|
| TC-CCJD-001 | Checklist e convenções criados e aprovados |
| TC-CCJD-002 | Checkstyle e script de análise funcionais |
| TC-CCJD-003 | Módulos de modelo com javadoc e clean code aplicados |
| TC-CCJD-004 | Módulos de serviço com javadoc e clean code aplicados |
| TC-CCJD-005 | Módulos de segurança com javadoc e clean code aplicados |
| TC-CCJD-006 | Módulos de LLM com javadoc e clean code aplicados |
| TC-CCJD-007 | Módulos de comunicação com javadoc e clean code aplicados |
| TC-CCJD-008 | Módulos de Quartz, Flyway e outros com javadoc e clean code aplicados |
| TC-CCJD-009 | Módulos de harness e testes com javadoc e clean code aplicados |
| TC-CCJD-010 | Relatório de métricas antes e depois entregue |
