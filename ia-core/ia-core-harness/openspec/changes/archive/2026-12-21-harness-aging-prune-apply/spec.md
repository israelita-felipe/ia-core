# Spec: Aplicação das Técnicas de Envelhecimento e Prune no Harness

## Resumo Executivo

Change de tooling do harness que aplica R1 (detector de órfãos), R4 (guardrails de prune)
e R5 (templates de gate) especificados na análise `harness-aging-prune-analysis`.
Não remove nenhum elemento e não altera código Java.

## Escopo

### Incluído
- `scripts/detect_harness_orphans.py` (somente leitura, com `--json`, `--min-age-days` e lista de proteção)
- Testes do detector
- Relatório inicial de órfãos
- `.agents/rules/harness-prune-guardrails.md` (PRUNE-001..009)
- `templates/gate-checklists/prune-gate.md` e `templates/prune-plan.md`
- Integração ao `scripts/harness-health.sh` em modo relatório
- Atualização da persona `harness-orchestrator`

### Não Incluído
- Saliência de módulos (R2)
- Loop de envelhecimento no `state.json` (R3)
- Qualquer remoção de elemento do harness

## Critérios de Aceite

- Detector executa sem argumentos, produz relatório textual e `--json`, sem alterar arquivos.
- Elementos essenciais de `.agents/HARNESS.md` nunca são classificados como órfão provável.
- Guardrails cobrem aprovação, dry-run, blast radius, quarentena, rollback e validação pós-prune.
- Templates de gate e de plano permitem registrar evidência, aprovação e rollback.
- `harness-health.sh` continua saudável e exibe o relatório de órfãos.
- Testes do detector passam.

## Dependências

- Change `harness-aging-prune-analysis` (especificações R1–R5)
