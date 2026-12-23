# Ordem de Prioridade da Revisão

Change `ia-core-clean-code-javadoc-review` (design D-03). Revisar na ordem abaixo; cada fase só avança após a anterior estar concluída e o build verde.

| # | Grupo | Módulos | Justificativa |
|---|-------|---------|---------------|
| 1 | Modelo base | `ia-core-model`, `ia-core-service-model`, `ia-core-model-test`, `ia-core-grammar` | Base de todos os outros módulos; mudanças aqui propagam |
| 2 | Serviço base | `ia-core-service`, `ia-core-service-test` | Contratos de serviço/validação usados por todas as camadas |
| 3 | Segurança | `ia-core-security-model`, `ia-core-security-service-model`, `ia-core-security-service`, `ia-core-security-view` | Núcleo de auditoria/LGPD e autorização |
| 4 | LLM | `ia-core-llm-model`, `ia-core-llm-service-model`, `ia-core-llm-service`, `ia-core-llm-rest`, `ia-core-llm-view` | Maior volume de classes de serviço |
| 5 | Comunicação | `ia-core-communication-model`, `ia-core-communication-service-model`, `ia-core-communication-service`, `ia-core-communication-rest`, `ia-core-communication-view` | Integrações externas |
| 6 | Quartz | `ia-core-quartz-model`, `ia-core-quartz-service-model`, `ia-core-quartz-service`, `ia-core-quartz-view` | Agendamento |
| 7 | Flyway | `ia-core-flyway-model`, `ia-core-flyway-service-model`, `ia-core-flyway-service`, `ia-core-flyway-view` | Migrações |
| 8 | Outros | `ia-core-report`, `ia-core-nlp`, `ia-core-resilience4j` | Utilitários e integrações |
| 9 | Harness e testes | `ia-core-harness`, `ia-core-test`, `ia-core-view-test` | Ferramentas de apoio |

## Regra de parada

- Uma fase é concluída quando todos os módulos do grupo têm o checklist preenchido e o relatório do `scripts/analyze-code-quality.py` não aponta violações Alta em aberto.
- O build (`./mvnw clean install`) deve permanecer verde ao final de cada fase.
- Após cada fase, registrar o resultado no `tasks.md` da change e no `state.json`.
