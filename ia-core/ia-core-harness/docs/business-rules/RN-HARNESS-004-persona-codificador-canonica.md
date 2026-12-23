# RN-HARNESS-004-persona-codificador-canonica - Persona Codificador canônica

## Metadados
- ID: RN-HARNESS-004
- Nome: Persona Codificador canônica
- Severidade: BLOQUEANTE
- Referência CDU: UC-075
- Versão: 1.0.0
- Status: Approved

## Regra
`codificador.md` MUST ser a definição canônica que consolida as responsabilidades úteis de implementação Java, especialização ia-core e governança OpenSpec/AIUP/Alethe. Após a migração, `code-implementer.md` e `java-ia-core-especialista.md` MUST ser removidos, sem aliases, e as validações MUST reconhecer somente o perfil canônico consolidado.

## Critérios
- A persona canônica preserva as responsabilidades de implementar tasks aprovadas, Reversa, TDD, testes, revisão e rastreabilidade.
- Mantém padrões Java/ia-core relevantes sem impor stack ou regras que contrariem os artefatos aprovados.
- Toda delegação continua exclusivamente via Alethe global; a persona não fixa provider/modelo.
- Regras, skills, validadores e documentação não exigem os arquivos removidos.

## Nível de confiança
🟢 CONFIRMED (a decisão de `codificador.md` canônico e remoção dos outros perfis foi explícita do usuário; `.agents/agents/codificador.md:21-28` define o escopo consolidado; `scripts/validate_engineering_governance.py:68-70` e `scripts/test_engineering_governance.py:38-61` verificam a ausência dos perfis legados).

## Rastreabilidade
- CDU: `docs/use_cases/UC-075-governanca-harness-agentes.md`
- TC: `docs/test_cases/TC-CDU075-harness-governance.md`
- Change OpenSpec: `openspec/changes/2026-12-08-harness-governance-agent-consolidation/`