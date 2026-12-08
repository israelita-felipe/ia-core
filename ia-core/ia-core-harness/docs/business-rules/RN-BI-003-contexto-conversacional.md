# RN-BI-003 - Análise conversacional deve manter contexto

## Visão Geral
Regra de negócio que define a obrigatoriedade de manutenção de contexto em sessões de análise conversacional de BI, permitindo perguntas subsequentes baseadas em interações anteriores.

## Referência
- CDU: UC-082 (Gerenciar Análise Conversacional BI)
- Módulo: ia-core-bi-service
- Change: ia-core-bi-module
- Artigo: arXiv:2405.00527 (ChatBI - Single View Selection)
- Artigo: arXiv:2510.14808 (redução de custo de tokens via seleção seletiva de schema)

## Regras de Negócio

### RN-BI-003.1 - Contexto de Sessão
Cada sessão de análise conversacional deve manter um contexto que inclui: perguntas anteriores, respostas fornecidas, filtros aplicados e entidades mencionadas.

**Critério:** O contexto da sessão deve ser persistido e disponível para perguntas subsequentes dentro da mesma sessão.

### RN-BI-003.2 - Interpretação de Referências
Pronomes e referências em perguntas subsequentes (ex: "e no mês anterior?", "e para a região sul?") devem ser resolvidos com base no contexto da sessão.

**Critério:** O sistema deve resolver referências contextuais com precisão mínima de 90% em perguntas subsequentes.

### RN-BI-003.3 - Limite de Contexto
O contexto da sessão deve ter um tamanho máximo configurável. Quando excedido, as interações mais antigas devem ser descartadas (FIFO).

**Critério:** O tamanho máximo do contexto deve ser configurável via application.yml (padrão: 10 interações).

### RN-BI-003.4 - Isolamento de Sessão
Sessões de diferentes usuários devem ter contextos isolados. Um usuário não deve acessar o contexto de outra sessão.

**Critério:** O contexto deve ser associado ao ID do usuário autenticado e validado a cada requisição.

### RN-BI-003.5 - Single View Selection
Antes do schema linking, o sistema deve aplicar Single View Selection para selecionar a view mais relevante para a pergunta, reduzindo o número de colunas expostas ao LLM e evitando limitação de tokens.

**Critério:** O sistema deve selecionar uma única view por pergunta, reduzindo o escopo de schema antes da geração da consulta analítica. Isso reduz custo de tokens e melhora precisão do schema linking.

### RN-BI-003.6 - Seleção Seletiva de Meta-informação
O sistema deve utilizar loop interativo para solicitar seletivamente apenas a meta-informação necessária para resolver a consulta, reduzindo custo de tokens em até 87%.

**Critério:** O sistema não deve enviar todo o schema ao LLM de uma vez. Deve usar loop interativo onde o LLM solicita apenas a informação necessária.

## Regra

Esta regra define os requisitos de negócio aplicáveis.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras: aplicar Single View Selection → resolver referências contextuais → interpretar pergunta → selecionar meta-informação seletiva → executar consulta → atualizar contexto → retornar resultado. Usar Translator (ADR-003) para mensagens internacionalizadas.

## Critérios

| Critério | Valor |
|----------|-------|
| Conformidade | 100% |
| Aplicabilidade | Todas as instâncias |

## Referências
- Change OpenSpec: ia-core-bi-module
- CDU vinculado: UC-082
- Artigo: arXiv:2405.00527 (ChatBI - Single View Selection para redução de colunas)
- Artigo: arXiv:2510.14808 (loop interativo para redução de custo de tokens)



## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

