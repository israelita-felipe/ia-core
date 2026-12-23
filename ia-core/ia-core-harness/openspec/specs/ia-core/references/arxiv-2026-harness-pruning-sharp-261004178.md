# Referência: SHarP - Saliency-based Pruning of Agent Harnesses

## Metadados

| Campo | Valor |
|-------|-------|
| Título | SHarP: Saliency-based Pruning of Agent Harnesses |
| Autores | Xinyi Gao, Qiucheng Wu, Kaizhi Qian, Handong Zhao, Shiyu Chang, Yang Zhang |
| Afiliações | UCSB, MIT-IBM Watson AI Lab, Adobe Research |
| arXiv ID | 2610.04178 |
| Versão | v1 |
| Data | 03 Oct 2026 |
| DOI | https://doi.org/10.48550/arXiv.2610.04178 |
| Link PDF | https://arxiv.org/pdf/2610.04178v1 |
| Link HTML | https://arxiv.org/html/2610.04178 |
| Código | https://github.com/UCSB-NLP-Chang/SHarP |
| Área | cs.AI |

## Resumo

O artigo propõe SHarP (Saliency-based Harness Pruning), uma estratégia de poda de harnesses de agentes baseada na saliência de cada módulo em relação a performance e eficiência (custo de token). A premissa central é que harnesses de agentes tendem a crescer monotonicamente em tamanho e complexidade por meio de iterações de refinamento (adição de instruções, ferramentas, exemplos in-context, etapas de processamento), resultando em "harness bloat" com redundância substancial.

## Metodologia SHarP

O método segue quatro etapas:

1. **Identificação de módulos**: Particionar o harness em módulos individuais passíveis de remoção (ferramentas, blocos de instrução, mecanismos de suporte, skills). Elementos fortemente acoplados (ex.: ferramenta + suas instruções de uso) são particionados como um único módulo.

2. **Cálculo de saliência**: Para cada módulo, desabilitá-lo (single-module ablation) e medir o impacto em:
   - Performance da tarefa (score 0-1)
   - Custo de token (input + output)
   
   A saliência é calculada como diferença em relação à mediana de todas as ablações de um único módulo, com teste de significância estatística (paired t-test, α=0.05).

3. **Poda guiada por saliência**: Duas estratégias:
   - **Efficiency-oriented pruning**: Poda módulos com pior saliência de eficiência, protegendo módulos críticos para performance (p-perf ≤ 0.05).
   - **Performance-oriented pruning**: Poda módulos com pior saliência de performance, protegendo módulos críticos para eficiência.

4. **Avaliação de poda**: Avaliar cada configuração podada em conjunto de validação separado, com múltiplas tentativas por tarefa.

## Achados Principais

| Achado | Descrição |
|--------|-----------|
| Redundância substancial | Todos os 4 harnesses estudados mantêm performance comparável após poda de ≥10% dos módulos |
| Performance pode melhorar | Dois dos harnesses melhoram task performance enquanto reduzem custo de token através da poda |
| Poda nem sempre melhora eficiência | Remover mais módulos nem sempre reduz custo (ex.: remover ferramenta de término pode prolongar execução) |
| Trade-off performance-eficiência | Existe uma fronteira de Pareto; a configuração ótima depende do domínio da tarefa |

## Exemplos Qualitativos

- **OpenHands/GAIA**: Maior taxa de sucesso com 24 de 27 módulos podados (29.44% → 35.00%)
- **PaperQA2/LitQA2**: Remoção da ferramenta de completion prolonga execução após resposta gerada; remoção de evidence retrieval aumenta texto processado
- **JIT agentfold/DeepPlanning-Shopping**: Remoção de módulo de estratégia de custo de compras reduziu chamadas de modelo de 43 para 14 (-74% token cost)

## Relevância para o Harness ia-core

O SHarP fornece uma metodologia sistemática para:
- Identificar módulos órfãos/desnecessários no harness (skills, personas, regras, scripts)
- Calcular saliência de cada componente através de ablação controlada
- Proteger módulos críticos (root invariants: state.json, coding-methodology-governance.md, etc.)
- Podar elementos de baixo impacto com validação de regressão

## Confiança

🟢 CONFIRMED - Artigo acessado diretamente em https://arxiv.org/html/2610.04178

## Referências Cruzadas

- Neuro-symbolic pruning (Han et al., 2015; Lee et al., 2018)
- AgentSlimming (Chen et al., 2026)
- Meta-harness (Lee et al., 2026)
- Meta-Evolution (este repositório, change evolucao-harness-baseada-literatura)
