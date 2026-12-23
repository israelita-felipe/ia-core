# Elementos Históricos do Harness

Este documento documenta elementos marcados como HISTORICO pelo detector de órfãos (14+ dias sem uso) e justifica sua manutenção.

## Persona: sincronizador-rastreabilidade

**Status**: HISTORICO (14 dias sem uso)
**Classificação**: NECESSÁRIO - manter

**Justificativa**:
- Persona crítica para a fase `sincronizar_rastreabilidade` do fluxo de adaptação de conceitos de engenharia
- Responsável por manter matrizes de rastreabilidade bidirecional (spec ↔ código ↔ teste)
- Documentação completa e atualizada em `.agents/agents/sincronizador-rastreabilidade.md`
- Integrada ao fluxo oficial conforme `state.json` → `personas`
- A falta de uso recente indica que nenhuma change atingiu a fase de sincronização nos últimos 14 dias, não que a persona seja obsoleta

**Quando é usada**:
- Após aprovação do CodeReview
- Fase `sincronizar_rastreabilidade` do fluxo
- Atualização de matrizes `spec-impact-matrix.md` e `code-spec-matrix.md`
- Migração de artefatos legados OpenSpec para AIUP (com aprovação explícita)

## Script: refresh_kilo_pricing.py

**Status**: HISTORICO (14 dias sem uso)
**Classificação**: NECESSÁRIO - manter

**Justificativa**:
- Utilitário para atualizar o preço do modelo free do Kilo no arquivo global `alethe-prices.json`
- Tem testes unitários robustos (`test_refresh_kilo_pricing.py`)
- Valida catálogo do Kilo antes de atualizar (garante que modelo é free e preço é 0)
- Preserva outros modelos, billing e metadados existentes
- A falta de uso recente indica que os preços não precisaram de atualização, não que o script seja obsoleto

**Quando é usado**:
- Execução manual quando necessário atualizar preços do Kilo
- Possível integração em job periódico (cron, GitHub Actions)
- Após mudanças na API de preços do Kilo

## Conclusão

Ambos os elementos são **necessários e devem ser mantidos**. O status HISTORICO indica ausência de uso recente, não obsolescência. Não há ação de remoção necessária.

## Recomendação de Uso

Para garantir que estes elementos permaneçam ativos e validados:

1. **sincronizador-rastreabilidade**: Será usado automaticamente quando changes atingirem a fase de sincronização
2. **refresh_kilo_pricing**: Considerar adicionar a job periódico (mensal ou trimestral) para atualizar preços do Kilo automaticamente
