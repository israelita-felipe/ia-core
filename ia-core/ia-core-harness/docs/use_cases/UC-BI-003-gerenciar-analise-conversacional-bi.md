# UC-BI-003 - Gerenciar Análise Conversacional BI

## Identificador
UC-BI-003

## Titulo
Gerenciar Análise Conversacional BI

## Descricao
Caso de uso para execução de consultas analíticas em linguagem natural, permitindo que usuários de negócio façam perguntas sobre dados e recebam respostas em formato estruturado.

## Rastreabilidade
- Fonte: change ia-core-bi-module (openspec/changes/ia-core-bi-module/)
- Regra de negocio: RN-BI-003 (Análise conversacional deve manter contexto)
- ADR vinculado: ADR-003 (Translator para i18n), ADR-018 (Business Rule Chain Pattern)
- Change OpenSpec: ia-core-bi-module
- Documento AUP: este arquivo

## Atores
- Usuário de Negócio
- Gerente de Área
- Sistema de Análise Conversacional

## Pré-condições
- Módulo ia-core-bi-service compilado e disponível
- Serviço de análise conversacional configurado com LLM integrado
- Dados analíticos disponíveis para consulta
- Single View Selection configurado para redução de escopo de schema (ChatBI, arXiv:2405.00527)
- Gerenciamento de contexto de sessão com limite configurável (DataLab, arXiv:2412.02205)

## Pós-condições
- Pergunta do usuário é interpretada e convertida em consulta analítica
- Single View Selection aplicado para redução de colunas antes do schema linking
- Resultado é retornado em formato estruturado (tabela, gráfico, métrica)
- Contexto da conversa é mantido para perguntas subsequentes (sessão com limite FIFO)
- Log da interação é gravado para auditoria
- Custo de tokens otimizado via seleção seletiva de meta-informação (Datalake Agent, arXiv:2510.14808)

## Objetivo
Permitir que usuários de negócio obtenham insights de dados através de consultas em linguagem natural, sem necessidade de conhecimento técnico em SQL ou ferramentas de BI, com otimização de custo de tokens e manutenção de contexto de sessão.

## Fluxo principal
1. Usuário de Negócio faz uma pergunta em linguagem natural (ex: "Quais foram as vendas por região no último mês?")
2. Sistema aplica Single View Selection para selecionar view relevante e reduzir escopo de schema
3. Sistema interpreta a pergunta usando processamento de linguagem natural
4. Sistema converte a pergunta em consulta analítica (NL2SQL ou hybrid RAG) com esquema reduzido
5. Sistema executa a consulta sobre os dados analíticos
6. Sistema formata o resultado em formato estruturado (tabela, gráfico, métrica)
7. Sistema atualiza o contexto da sessão com a pergunta e resposta
8. Sistema apresenta o resultado ao usuário com contexto da conversa

## Fluxos alternativos
- A1: Pergunta ambígua ou não compreendida
  1. Sistema não consegue interpretar a pergunta com confiança suficiente
  2. Sistema solicita esclarecimento ao usuário com opções de interpretação
  3. Usuário seleciona a interpretação correta ou reformula a pergunta
  4. Sistema reprocessa a consulta com a interpretação selecionada

- A2: Esquema muito grande (muitas colunas)
  1. Single View Selection identifica view relevante para a pergunta
  2. Sistema reduz o número de colunas expostas ao LLM
  3. Sistema prossegue com schema linking no esquema reduzido
  4. Consulta é executada com custo de tokens reduzido

- A3: Limite de contexto de sessão excedido
  1. Sistema descarta interações mais antigas (estratégia FIFO)
  2. Sistema mantém apenas as interações mais recentes dentro do limite configurável
  3. Contexto é reconstruído com interações restantes

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Proposed |
| Regra de negocio | RN-BI-003 |
| Caso de teste vinculado | TC-BI-003 |
| Change OpenSpec | ia-core-bi-module |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
