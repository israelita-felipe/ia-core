# TC-BI-003 - Análise Conversacional BI

## Identificador
TC-BI-003

## Título
Análise Conversacional BI

## CDU Relacionado
UC-BI-003 - Gerenciar Análise Conversacional BI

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

## Validações Esperadas
- [ ] Pergunta em linguagem natural é interpretada e convertida em consulta (RN-BI-003.1)
- [ ] Contexto da sessão é mantido entre perguntas (RN-BI-003.1)
- [ ] Referências contextuais são resolvidas (RN-BI-003.2)
- [ ] Sessões de usuários diferentes são isoladas (RN-BI-003.4)
- [ ] Perguntas ambíguas solicitam esclarecimento

## Resultado Esperado
Todos os cenários de teste passam com status esperado e contexto de conversa mantido corretamente.

---
*Este documento segue o padrao AI Unified Process (AIUP).*
