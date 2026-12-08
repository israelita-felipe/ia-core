# RN-BI-003 - Análise conversacional deve manter contexto

## Visão Geral
Regra de negócio que define a obrigatoriedade de manutenção de contexto em sessões de análise conversacional de BI, permitindo perguntas subsequentes baseadas em interações anteriores.

## Referência
- CDU: UC-BI-003 (Gerenciar Análise Conversacional BI)
- Módulo: ia-core-bi-service
- Change: ia-core-bi-module

## Regras de Negócio

### RN-BI-003.1 - Contexto de Sessão
Cada sessão de análise conversacional deve manter um contexto que inclui: perguntas anteriores, respostas fornecidas, filtros aplicados e entidades mencionadas.

**Critério:** O contexto da sessão deve ser persistido e disponível para perguntas subsequentes dentro da mesma sessão.

### RN-BI-003.2 - Interpretação de Referências
Pronomes e referências em perguntas subsequentes (ex: "e no mês anterior?", "e para a região sul?") devem ser resolvidos com base no contexto da sessão.

**Critário:** O sistema deve resolver referências contextuais com precisão mínima de 90% em perguntas subsequentes.

### RN-BI-003.3 - Limite de Contexto
O contexto da sessão deve ter um tamanho máximo configurável. Quando excedido, as interações mais antigas devem ser descartadas (FIFO).

**Critério:** O tamanho máximo do contexto deve ser configurável via application.yml (padrão: 10 interações).

### RN-BI-003.4 - Isolamento de Sessão
Sessões de diferentes usuários devem ter contextos isolados. Um usuário não deve acessar o contexto de outra sessão.

**Critério:** O contexto deve ser associado ao ID do usuário autenticado e validado a cada requisição.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras: resolver referências contextuais → interpretar pergunta → executar consulta → atualizar contexto → retornar resultado. Usar Translator (ADR-003) para mensagens internacionalizadas.

## Referências
- Change OpenSpec: ia-core-bi-module
- CDU vinculado: UC-BI-003
