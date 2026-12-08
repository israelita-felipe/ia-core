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

## Pós-condições
- Pergunta do usuário é interpretada e convertida em consulta analítica
- Resultado é retornado em formato estruturado (tabela, gráfico, métrica)
- Contexto da conversa é mantido para perguntas subsequentes
- Log da interação é gravado para auditoria

## Objetivo
Permitir que usuários de negócio obtenham insights de dados através de consultas em linguagem natural, sem necessidade de conhecimento técnico em SQL ou ferramentas de BI.

## Fluxo principal
1. Usuário de Negócio faz uma pergunta em linguagem natural (ex: "Quais foram as vendas por região no último mês?")
2. Sistema interpreta a pergunta usando processamento de linguagem natural
3. Sistema converte a pergunta em consulta analítica (NL2SQL ou hybrid RAG)
4. Sistema executa a consulta sobre os dados analíticos
5. Sistema formata o resultado em formato estruturado (tabela, gráfico, métrica)
6. Sistema apresenta o resultado ao usuário com contexto da conversa

## Fluxos alternativos
- A1: Pergunta ambígua ou não compreendida
  1. Sistema não consegue interpretar a pergunta com confiança suficiente
  2. Sistema solicita esclarecimento ao usuário com opções de interpretação
  3. Usuário seleciona a interpretação correta ou reformula a pergunta
  4. Sistema reprocessa a consulta com a interpretação selecionada

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Proposed |
| Regra de negocio | RN-BI-003 |
| Caso de teste vinculado | TC-BI-003 |
| Change OpenSpec | ia-core-bi-module |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
