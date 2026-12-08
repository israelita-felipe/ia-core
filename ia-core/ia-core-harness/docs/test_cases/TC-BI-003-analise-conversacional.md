# TC-BI-003 - Análise Conversacional BI

## Identificador
TC-BI-003

## Título
Análise Conversacional BI

## CDU Relacionado
UC-082 - Gerenciar Análise Conversacional BI

## RN Relacionada
RN-BI-003 - Análise conversacional deve manter contexto

## Descrição
Verificar se o sistema permite consultas analíticas em linguagem natural com manutenção de contexto entre perguntas subsequentes.

## Pré-condições
- Módulo ia-core-bi-service em execução
- Serviço de análise conversacional configurado com LLM integrado
- Dados analíticos disponíveis para consulta
- Usuário autenticado no sistema

## Dados de Teste
- Pergunta 1: "Quais foram as vendas por região no último mês?"
- Pergunta 2: "E para a região sudeste?"
- Pergunta 3: "Qual foi o ticket médio?"
- Usuário: "analista.vendas@empresa.com"
- Sessão ID: "sessao_bi_001"

## Flogo de Teste

### Cenário de Sucesso - Consulta em Linguagem Natural
1. Enviar POST para `/bi/conversacional/consultar` com pergunta 1 e sessão ID
2. Sistema deve interpretar a pergunta e converter em consulta analítica
3. Sistema deve executar a consulta e retornar resultado estruturado
4. Sistema deve retornar status 200 OK com dados e visualização sugerida

### Cenário de Sucesso - Manutenção de Contexto
1. Enviar POST para `/bi/conversacional/consultar` com pergunta 2 e mesma sessão ID
2. Sistema deve resolver a referência "regiao sudeste" com base no contexto da pergunta 1
3. Sistema deve executar consulta filtrada por região sudeste
4. Sistema deve retornar resultado correto para a região sudeste

### Cenário de Sucesso - Pergunta Subsequente sem Contexto
1. Enviar POST para `/bi/conversacional/consultar` com pergunta 3 e mesma sessão ID
2. Sistema deve manter o contexto de filtros aplicados (região sudeste, último mês)
3. Sistema deve calcular ticket médio para o contexto atual

### Cenário de Erro - Pergunta Ambigua
1. Enviar POST com pergunta ambigua ("Quanto foi?") sem contexto prévio
2. Sistema deve solicitar esclarecimento com opções de interpretação
3. Sistema deve retornar status 400 Bad Request com sugestões

### Cenário de Erro - Isolamento de Sessão
1. Enviar consulta com sessão ID de outro usuário
2. Sistema deve retornar status 403 Forbidden
3. Contexto da sessão do outro usuário não deve ser acessível

### Cenário de Sucesso - Single View Selection
1. Enviar POST para `/bi/conversacional/consultar` com pergunta sobre vendas em tabela com 100+ colunas
2. Sistema deve aplicar Single View Selection antes do schema linking
3. Sistema deve reduzir o número de colunas expostas ao LLM para apenas as relevantes
4. Sistema deve retornar status 200 OK com resultado correto
5. Custo de tokens deve ser reduzido em comparação com envio de schema completo

### Cenário de Sucesso - Seleção Seletiva de Meta-informação
1. Enviar POST para `/bi/conversacional/consultar` com pergunta específica sobre um pequeno subconjunto de dados
2. Sistema deve usar loop interativo para solicitar apenas meta-informação necessária
3. Sistema não deve enviar schema completo ao LLM de uma vez
4. Sistema deve retornar status 200 OK com resultado correto
5. Número de tokens usados deve ser significativamente menor que envio de schema completo

### Cenário de Sucesso - Limite de Contexto de Sessão
1. Executar 12 perguntas em sequência na mesma sessão (limite padrão: 10 interações)
2. Sistema deve descartar as 2 interações mais antigas (estratégia FIFO)
3. Sistema deve manter as 10 interações mais recentes no contexto
4. Pergunta 12 deve ser respondida com base nas 10 interações mais recentes

## Cenário de Teste

**Passos:**
1. Executar a operação descrita.
2. Verificar o resultado.

**Resultado Esperado:**
A operação é executada com sucesso.

## Validações Esperadas
- [ ] Pergunta em linguagem natural é interpretada e convertida em consulta (RN-BI-003.1)
- [ ] Contexto da sessão é mantido entre perguntas (RN-BI-003.1)
- [ ] Referências contextuais são resolvidas (RN-BI-003.2)
- [ ] Sessões de usuários diferentes são isoladas (RN-BI-003.4)
- [ ] Single View Selection reduz colunas expostas ao LLM (RN-BI-003.5)
- [ ] Seleção seletiva de meta-informação reduz custo de tokens (RN-BI-003.6)
- [ ] Limite de contexto com FIFO é respeitado (RN-BI-003.3)
- [ ] Perguntas ambíguas solicitam esclarecimento



## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-082** e valida a regra de negócio **RN-BI-003**.

## Resultado Esperado
Todos os cenários de teste passam com status esperado, contexto de conversa mantido corretamente, Single View Selection aplicado e custo de tokens otimizado.

---
*Este documento segue o padrao AI Unified Process (AIUP).*


## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

