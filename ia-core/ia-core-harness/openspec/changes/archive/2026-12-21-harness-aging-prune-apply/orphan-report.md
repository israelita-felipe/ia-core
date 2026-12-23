# Relatório Inicial de Órfãos do Harness

- Change: `harness-aging-prune-apply` (T-003)
- Data: 2026-12-21
- Comando: `python3 scripts/detect_harness_orphans.py --min-age-days 90`
- Somente leitura: nenhum elemento foi movido ou removido.

## Resumo

- **AMBIGUO**: 4
- **HISTORICO**: 2
- **VIVO**: 155
- **Total de elementos**: 161

## Elementos não vivos

| Tipo | Elemento | Classificação | Idade (dias) | Evidência |
|------|----------|---------------|-------------:|-----------|
| persona | `sincronizador-rastreabilidade` | HISTORICO | 13 | openspec/changes/archive/2026-12-05-fluxo-desenvolvimento-multiagente-alethe/.openspec.yaml:29 |
| script | `refresh_kilo_pricing` | HISTORICO | 13 | openspec/changes/archive/2026-12-21-harness-aging-prune-analysis/specifications.md:42 |
| script | `test-scan-secrets` | AMBIGUO | 13 | - |
| script | `test-validate-skills` | AMBIGUO | 13 | - |
| script | `test_alethe_routing_config` | AMBIGUO | 13 | - |
| script | `test_refresh_kilo_pricing` | AMBIGUO | 13 | - |

## Leitura

- Nenhum elemento foi classificado como `ORFAO_PROVAVEL`: o harness é recente (idade máxima ~14 dias) e o limiar padrão é 90 dias.
- Os `AMBIGUO` são scripts de teste sem referência textual direta; só entram em prune após avaliação de saliência (R2) e aprovação humana.
- Os `HISTORICO` são referenciados apenas por changes arquivadas.
- Relatórios `orphan-report.md` são excluídos do corpus para não tornar elementos vivos artificialmente.
