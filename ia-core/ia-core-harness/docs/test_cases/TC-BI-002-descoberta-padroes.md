# TC-BI-002 - Descoberta de Padrões em Dados

## Identificador
TC-BI-002

## Título
Descoberta de Padrões em Dados

## CDU Relacionado
UC-081 - Gerenciar Descoberta de Padrões

## RN Relacionada
RN-BI-002 - Descoberta de padrões deve ser auditável

## Descrição
Verificar se o sistema executa descoberta de padrões com auditoria completa, incluindo algoritmo, parâmetros e métricas de confiança.

## Pré-condições
- Módulo ia-core-bi-service em execução
- Dataset de dados processados disponível
- Algoritmos de descoberta configurados (CLUSTERING, ANOMALY_DETECTION, etc.)

## Dados de Teste
- Algoritmo: "CLUSTERING_KMEANS"
- Parâmetros: {k: 5, max_iter: 300, tol: 0.0001}
- Dataset: "vendas_clientes_2026"
- Limiar de significância: 0.05

## Flogo de Teste

### Cenário de Sucesso - Descoberta de Clusters
1. Enviar POST para `/bi/descoberta-padroes/executar` com algoritmo e parâmetros
2. Sistema deve validar o algoritmo e retornar status 202 Accepted
3. Sistema deve executar o algoritmo sobre o dataset
4. Sistema deve identificar clusters com métricas de confiança
5. Sistema deve retornar status 200 OK com padrões descobertos
6. Cada padrão deve conter metricas_confianca (suporte, confiança, etc.)

### Cenário de Sucesso - Reprodutibilidade
1. Executar a mesma descoberta com os mesmos dados e parâmetros
2. Sistema deve produzir os mesmos resultados
3. Comparar resultados das duas execuções deve mostrar idênticos

### Cenário de Sucesso - Validação de Significância
1. Executar descoberta com padrões abaixo do limiar de significância (p-valor > 0.05)
2. Sistema deve marcar esses padrões como não significativos
3. Apenas padrões significativos devem ser disponibilizados para consumo

### Cenário de Erro - Algoritmo Inválido
1. Enviar POST com algoritmo "ALGORITMO_INEXISTENTE"
2. Sistema deve retornar status 400 Bad Request
3. Mensagem de erro deve indicar algoritmo não suportado

## Cenário de Teste

**Passos:**
1. Executar a operação descrita.
2. Verificar o resultado.

**Resultado Esperado:**
A operação é executada com sucesso.

## Validações Esperadas
- [ ] Algoritmo e parâmetros são registrados (RN-BI-002.1)
- [ ] Métricas de confiança são calculadas para cada padrão (RN-BI-002.2)
- [ ] Execução é reproduzível com mesmos dados e parâmetros (RN-BI-002.3)
- [ ] Padrões abaixo do limiar de significância são filtrados (RN-BI-002.4)
- [ ] Algoritmos inválidos são rejeitados



## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-081** e valida a regra de negócio **RN-BI-002**.

## Resultado Esperado
Todos os cenários de teste passam com status esperado e descoberta de padrões auditável.

---
*Este documento segue o padrao AI Unified Process (AIUP).*


## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

