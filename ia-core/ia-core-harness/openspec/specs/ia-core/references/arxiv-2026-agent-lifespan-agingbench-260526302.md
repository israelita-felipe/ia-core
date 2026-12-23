# Referência: Your Agents Are Aging Too - Agent Lifespan Engineering for Deployed Systems

## Metadados

| Campo | Valor |
|-------|-------|
| Título | Your Agents Are Aging Too: Agent Lifespan Engineering for Deployed Systems |
| Autores | Jianing Zhu, Yeonju Ro, John T. Robertson, Kevin Wang, Junbo Li, Haris Vikalo, Aditya Akella, Zhangyang Wang |
| Afiliações | The University of Texas at Austin |
| arXiv ID | 2605.26302 |
| Versão | v2 |
| Data | 07 Nov 2026 |
| DOI | https://doi.org/10.48550/arXiv.2605.26302 |
| Link PDF | https://arxiv.org/pdf/2605.26302v2 |
| Link HTML | https://arxiv.org/html/2605.26302 |
| Projeto | https://agingbench.github.io |
| Área | cs.AI |

## Resumo

O artigo introduz AgingBench, um benchmark de confiabilidade longitudinal para engenharia de lifespan de agentes. Propõe que a confiabilidade de agentes longos-de-prazo seja uma propriedade de *lifespan* de todo o harness do agente, não apenas um snapshot do modelo base. Organiza o envelhecimento de agentes em quatro mecanismos.

## Taxonomia de Envelhecimento (4 Mecanismos)

| Mecanismo | Tipo | Descrição | Estágio do Pipeline |
|-----------|------|-----------|---------------------|
| **Compression aging** | Acumulação-driven | Detalhes relevantes para o futuro são perdidos à medida que a memória é escrita e reescrita | Write/Compress (𝒲) |
| **Interference aging** | Acumulação-driven | Fatos relevantes são enterrados atrás de entradas similares à medida que o estado cresce | Read/Retrieval (ℛ) |
| **Revision aging** | Event-driven | Estado alterado ou derivado não é atualizado corretamente; valor superseded é retornado | Utilize (𝒰) |
| **Maintenance aging** | Event-driven | Regressão silenciosa após eventos de ciclo de vida (ex.: troca de modelo, flush de memória) | Memory Store (𝒮) |

## Pipeline de Memória e Atribuição de Componente

O agente é decomposto em um dataflow:

```
History → 𝒲(Write/Compress) → 𝒮(Store) → ℛ(Read/Retrieval) → 𝒰(Utilize) → Answer
```

Quatro condições de diagnóstico contra-factual:

| Condição | Write | Read | Utilize | Descrição |
|----------|-------|------|---------|-----------|
| P1 (baseline) | Agent | Agent | Agent | Execução normal |
| P2 (oracle retrieval) | Agent | Oracle | Agent | Substitui leitura por oracle |
| P3 (oracle context) | Oracle | Oracle | Agent | Substitui escrita e leitura por oracle |

A partir dessas condições, deriva-se um diagnóstico:
- **Utilization error** = 1 − Acc_P3: evidência está visível mas resposta está errada
- **Write error** = Acc_P3 − Acc_P2: resposta recuperável do histórico mas não do armazenado
- **Read error** = Acc_P2 − Acc_P1: itens armazenados são suficientes mas não chegam ao leitor

## Achados Principais

| Finding | Descrição |
|---------|-----------|
| Finding I | Envelhecimento é multidimensional; nenhum sistema de memória domina em todos os mecanismos. Rank reversals recorrentes. |
| Finding II | Interference pode degradar acurácia sem sinal visível; o agente continua produzindo respostas bem-formadas com valores errados. |
| Finding III | Revision aging depende da arquitetura; derived state falha mesmo com histórico completo. |
| Finding IV | Quando o agent gerencia sua própria memória, o gap write-read persiste. |
| Finding V | Aging pode esconder-se atrás de respostas bem-formadas; monitoramento comportamental sozinho não detecta degradação. |

## Relevância para o Harness ia-core

A taxonomia de 4 mecanismos de envelhecimento fornece base para:
- **Detectar envelhecimento do harness**: skills, personas, regras e scripts acumulam-se ao longo do tempo sem revisão de uso
- **Diagnosticar componentes obsoletos**: usar condições contra-factual para identificar quais elementos do harness não contribuem mais
- **Planejar prune**: classificar elementos por mecanismo de envelhecimento antes de remover
- **Manter estado físico**: detectar artefatos em `docs/` que não são mais referenciados por changes ativas

## Confiança

🟢 CONFIRMED - Artigo acessado diretamente em https://arxiv.org/html/2605.26302

## Referências Cruzadas

- SHarP (arXiv:2610.04178) - pruning baseado em saliência
- Agent Drift (arXiv:2601.04170) - degradação comportamental ao longo do tempo
- HarnessFix (arXiv:2606.06324) - diagnóstico de falhas de harness
- AgingBench (projeto): https://agingbench.github.io
