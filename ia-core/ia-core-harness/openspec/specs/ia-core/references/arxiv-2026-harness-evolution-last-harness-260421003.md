# Referência: The Last Harness You'll Ever Build

## Metadados

| Campo | Valor |
|-------|-------|
| Título | The Last Harness You'll Ever Build |
| Autores | Haebin Seong, Li Yin, Haoran Zhang, Zhan Shi |
| arXiv ID | 2604.21003 |
| Versão | v3 (última revisão: 01 Mai 2026) |
| Data | 22 Abr 2026 |
| DOI | https://doi.org/10.48550/arXiv.2604.21003 |
| Link PDF | https://arxiv.org/pdf/2604.21003 |
| Link HTML | https://arxiv.org/html/2604.21003v3 |
| Área | cs.AI |

## Resumo

O artigo apresenta um framework de dois níveis que automatiza a engenharia de harnesses de agentes. Cada novo domínio de tarefa tradicionalmente requer engenharia de harness especializada (prompts, ferramentas, lógica de orquestração, critérios de avaliação). O framework proposto elimina a necessidade de engenharia manual de harness para novos domínios.

## Dois Níveis de Evolução de Harness

### Nível 1: Harness Evolution Loop

Otimiza o harness $\mathcal{H}$ de um worker agent para uma única tarefa:

- **Worker Agent** $W_{\mathcal{H}}$: Executa a tarefa usando o harness atual
- **Evaluator Agent** $V$: Diagnostica falhas adversarialmente e pontua a performance
- **Evolution Agent** $E$: Modifica o harness com base no histórico completo de tentativas anteriores

### Nível 2: Meta-Evolution Loop

Otimiza o blueprint de evolução $\Lambda = (W_{\mathcal{H}}, \mathcal{H}^{(0)}, V, E)$ em tarefas diversas, aprendendo um blueprint $\Lambda^{(\text{best})}$ que permite convergência rápida do harness em qualquer nova tarefa — de modo que adaptar um agente a um novo domínio não requer engenharia de harness humana.

## Relevância para o Harness ia-core

O conceito de Meta-Evolution Loop já está implementado parcialmente no harness ia-core-harness através da change `evolucao-harness-baseada-literatura` (state.json), que inclui:

- **Harness Evaluator persona** (.agents/agents/harness-evaluator.md): diagnóstico adversarial, pontuação HarnessX em 9 dimensões
- **Harness Evolver persona** (.agents/agents/harness-evolver.md): edições direcionadas, evolução restringida, álgebra de substituição, validação de regressão, gate HARD
- **Meta-evolution loop** (meta_evolution.py): aprende blueprint $\Lambda^{(\text{best})}$ across changes, com álgebra de substituição e fronteira de Pareto
- **Harness Benchmark Suite**: categorias de benchmark (correção funcional, eficiência, qualidade, segurança, usabilidade) e cenários padronizados

## Achados Principais

| Achado | Descrição |
|--------|-----------|
| Automação da engenharia de harness | Shift de engenharia manual para engenharia automatizada de harness |
| Meta-aprendizado de blueprints | Blueprint de evolução aprendido acelera convergência em novos domínios |
| Duplo nível de otimização | Loop de tarefa única + loop meta de múltiplas tarefas |
| Consentimento humano | Gate HARD para mudanças de harness requer aprovação explícita |

## Confiança

🟢 CONFIRMED - Artigo acessado diretamente em https://arxiv.org/abs/2604.21003

## Referências Cruzadas

- Meta-Harness (Lee et al., 2026)
- HarnessFix (arXiv:2606.06324)
- MOSS (arXiv:2605.22794)
- SHarP (arXiv:2610.04178)
- Change evolucao-harness-baseada-literatura (state.json deste repositório)
