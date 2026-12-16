# Tasks: Revisão de Clean Code e Javadoc em todos os módulos ia-core-*

## Fase 1: Preparação e Padrões

- [ ] T-010 Criar `docs/reviews/clean-code-javadoc-checklist.md` com checklist padronizado de revisão por classe [CDU-CCJD-001] [RN-CCJD-001] [TC-CCJD-001]
- [ ] T-011 Criar `docs/reviews/naming-convention.md` com convenções de命名 por camada e tipo de classe [CDU-CCJD-001] [RN-CCJD-001] [TC-CCJD-001]
- [ ] T-012 Criar `checkstyle/checkstyle.xml` na raiz de cada módulo para validação automática de imports e formatação [CDU-CCJD-002] [RN-CCJD-002] [TC-CCJD-002]
- [ ] T-013 Criar script `scripts/analyze-code-quality.py` para contagem de classes sem javadoc, métodos longos, mágic numbers, código morto [CDU-CCJD-002] [RN-CCJD-002] [TC-CCJD-002]
- [ ] T-014 Definir ordem de prioridade de revisão dos módulos (model → service → rest → view → security → llm → outros) [CDU-CCJD-001] [RN-CCJD-001] [TC-CCJD-001]

**Gate 1:** Checklist, convenções, checkstyle e script de análise criados; ordem de prioridade definida.

## Fase 2: Módulos de Modelo (Model)

- [ ] T-020 Revisar `ia-core-model`: javadoc em entidades, DTOs, enums; clean code em classes públicas [CDU-CCJD-003] [RN-CCJD-003] [TC-CCJD-003]
- [ ] T-021 Revisar `ia-core-service-model`: javadoc em modelos de serviço [CDU-CCJD-003] [RN-CCJD-003] [TC-CCJD-003]
- [ ] T-022 Revisar `ia-core-model-test`: javadoc em classes de teste utilitárias [CDU-CCJD-003] [RN-CCJD-003] [TC-CCJD-003]
- [ ] T-023 Revisar `ia-core-grammar`: javadoc em classes de gramática [CDU-CCJD-003] [RN-CCJD-003] [TC-CCJD-003]

**Gate 2:** Módulos de modelo revisados com javadoc e clean code aplicados.

## Fase 3: Módulos de Serviço (Service)

- [ ] T-030 Revisar `ia-core-service`: javadoc em serviços de negócio, validadores, mappers [CDU-CCJD-004] [RN-CCJD-004] [TC-CCJD-004]
- [ ] T-031 Revisar `ia-core-service-test`: javadoc em classes de teste de serviço [CDU-CCJD-004] [RN-CCJD-004] [TC-CCJD-004]

**Gate 3:** Módulos de serviço revisados com javadoc e clean code aplicados.

## Fase 4: Módulos de Segurança (Security)

- [ ] T-040 Revisar `ia-core-security-model`: javadoc em entidades de segurança, JWT, LGPD [CDU-CCJD-005] [RN-CCJD-005] [TC-CCJD-005]
- [ ] T-041 Revisar `ia-core-security-service`: javadoc em handlers, filtros, configurações, serviços de auditoria [CDU-CCJD-005] [RN-CCJD-005] [TC-CCJD-005]
- [ ] T-042 Revisar `ia-core-security-service-model`: javadoc em modelos de segurança [CDU-CCJD-005] [RN-CCJD-005] [TC-CCJD-005]
- [ ] T-043 Revisar `ia-core-security-view`: javadoc em views de segurança [CDU-CCJD-005] [RN-CCJD-005] [TC-CCJD-005]

**Gate 4:** Módulos de segurança revisados com javadoc e clean code aplicados.

## Fase 5: Módulos de LLM

- [ ] T-050 Revisar `ia-core-llm-model`: javadoc em modelos de LLM, OWL, ferramentas [CDU-CCJD-006] [RN-CCJD-006] [TC-CCJD-006]
- [ ] T-051 Revisar `ia-core-llm-service`: javadoc em serviços OWL, LLM, agentes, ponte ontológica [CDU-CCJD-006] [RN-CCJD-006] [TC-CCJD-006]
- [ ] T-052 Revisar `ia-core-llm-service-model`: javadoc em modelos de serviço LLM [CDU-CCJD-006] [RN-CCJD-006] [TC-CCJD-006]
- [ ] T-053 Revisar `ia-core-llm-rest`: javadoc em controllers REST de LLM [CDU-CCJD-006] [RN-CCJD-006] [TC-CCJD-006]
- [ ] T-054 Revisar `ia-core-llm-view`: javadoc em views de LLM [CDU-CCJD-006] [RN-CCJD-006] [TC-CCJD-006]

**Gate 5:** Módulos de LLM revisados com javadoc e clean code aplicados.

## Fase 6: Módulos de Comunicação

- [ ] T-060 Revisar `ia-core-communication-model`: javadoc em modelos de comunicação [CDU-CCJD-007] [RN-CCJD-007] [TC-CCJD-007]
- [ ] T-061 Revisar `ia-core-communication-service`: javadoc em serviços de envio, templates, contatos [CDU-CCJD-007] [RN-CCJD-007] [TC-CCJD-007]
- [ ] T-062 Revisar `ia-core-communication-service-model`: javadoc em modelos de serviço de comunicação [CDU-CCJD-007] [RN-CCJD-007] [TC-CCJD-007]
- [ ] T-063 Revisar `ia-core-communication-rest`: javadoc em controllers REST de comunicação [CDU-CCJD-007] [RN-CCJD-007] [TC-CCJD-007]
- [ ] T-064 Revisar `ia-core-communication-view`: javadoc em views de comunicação [CDU-CCJD-007] [RN-CCJD-007] [TC-CCJD-007]

**Gate 6:** Módulos de comunicação revisados com javadoc e clean code aplicados.

## Fase 7: Módulos de Quartz, Flyway e Outros

- [ ] T-070 Revisar `ia-core-quartz-model`: javadoc em modelos de Quartz [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]
- [ ] T-071 Revisar `ia-core-quartz-service`: javadoc em jobs, schedulers, triggers [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]
- [ ] T-072 Revisar `ia-core-quartz-service-model`: javadoc em modelos de serviço Quartz [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]
- [ ] T-073 Revisar `ia-core-quartz-view`: javadoc em views de Quartz [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]
- [ ] T-074 Revisar `ia-core-flyway-model`: javadoc em modelos de Flyway [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]
- [ ] T-075 Revisar `ia-core-flyway-service`: javadoc em serviços de migração [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]
- [ ] T-076 Revisar `ia-core-flyway-service-model`: javadoc em modelos de serviço Flyway [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]
- [ ] T-077 Revisar `ia-core-flyway-view`: javadoc em views de Flyway [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]
- [ ] T-078 Revisar `ia-core-report`: javadoc em serviços de relatório [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]
- [ ] T-079 Revisar `ia-core-nlp`: javadoc em classes de NLP [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]
- [ ] T-080 Revisar `ia-core-resilience4j`: javadoc em classes de resiliência [CDU-CCJD-008] [RN-CCJD-008] [TC-CCJD-008]

**Gate 7:** Módulos de Quartz, Flyway e outros revisados com javadoc e clean code aplicados.

## Fase 8: Módulo Harness e Testes

- [ ] T-081 Revisar `ia-core-harness`: javadoc em classes de harness, OpenSpec, skills [CDU-CCJD-009] [RN-CCJD-009] [TC-CCJD-009]
- [ ] T-082 Revisar `ia-core-test`: javadoc em classes utilitárias de teste [CDU-CCJD-009] [RN-CCJD-009] [TC-CCJD-009]
- [ ] T-083 Revisar `ia-core-view-test`: javadoc em classes de teste de view [CDU-CCJD-009] [RN-CCJD-009] [TC-CCJD-009]
- [ ] T-084 Executar script de análise de qualidade em todos os módulos e gerar relatório final [CDU-CCJD-010] [RN-CCJD-010] [TC-CCJD-010]

**Gate 8:** Todos os módulos revisados; relatório final de qualidade gerado.

## Fase 9: Métricas e Observabilidade

- [ ] T-090 Definir métricas de qualidade: cobertura de javadoc, número de violações clean code, métodos longos, mágic numbers [CDU-CCJD-010] [RN-CCJD-010] [TC-CCJD-010]
- [ ] T-091 Gerar relatório de métricas antes e depois da revisão [CDU-CCJD-010] [RN-CCJD-010] [TC-CCJD-010]
- [ ] T-092 Documentar lições aprendidas e recomendações para futuras revisões [CDU-CCJD-010] [RN-CCJD-010] [TC-CCJD-010]

**Gate 9:** Métricas definidas e relatório final entregue.

---

## Workflow de Execução

1. **Validar readiness:** `python3 scripts/validate_change_readiness.py ia-core-clean-code-javadoc-review`
2. **Sincronizar tasks:** `scripts/update_change_task.py` a cada task concluída
3. **Ao concluir Fase 9:** Declarar change concluída
4. **Arquivar:** Somente com consentimento explícito via `scripts/archive_change.py`

---

## Referências CDU/RN/TC

| CDU | Descrição |
|-----|-----------|
| CDU-CCJD-001 | Checklist de revisão, convenções de命名, ordem de prioridade |
| CDU-CCJD-002 | Configuração Checkstyle, script de análise de qualidade |
| CDU-CCJD-003 | Revisão de módulos de modelo (model, service-model, model-test, grammar) |
| CDU-CCJD-004 | Revisão de módulos de serviço (service, service-test) |
| CDU-CCJD-005 | Revisão de módulos de segurança (security-model, security-service, security-service-model, security-view) |
| CDU-CCJD-006 | Revisão de módulos de LLM (llm-model, llm-service, llm-service-model, llm-rest, llm-view) |
| CDU-CCJD-007 | Revisão de módulos de comunicação (communication-model, communication-service, communication-service-model, communication-rest, communication-view) |
| CDU-CCJD-008 | Revisão de módulos de Quartz, Flyway, report, NLP, resilience4j |
| CDU-CCJD-009 | Revisão de módulos de harness, testes (harness, test, view-test) |
| CDU-CCJD-010 | Métricas de qualidade, relatório final |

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
