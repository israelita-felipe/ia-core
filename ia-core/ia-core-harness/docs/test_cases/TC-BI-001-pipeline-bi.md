# TC-BI-001 - Execução de Pipeline de BI

## Identificador
TC-BI-001

## Título
Execução de Pipeline de BI

## CDU Relacionado
UC-080 - Gerenciar Pipeline de BI

## RN Relacionada
RN-BI-001 - Pipeline de BI deve ter rastreabilidade completa

## Descrição
Verificar se o sistema executa pipelines de BI com rastreabilidade completa, incluindo linhagem de dados, versionamento e métricas de qualidade.

## Pré-condições
- Módulo ia-core-bi-service em execução
- Configuração de pipeline definida (fontes, transformações, destinos)
- Dados de origem disponíveis para ingestão

## Dados de Teste
- Nome do pipeline: "vendas_mensal_2026"
- Versão: "1.0"
- Fonte: "tabela_vendas_postgresql"
- Destino: "data_warehouse_vendas"
- Transformações: "filtro_data, agregacao_regional, calculo_kpi"

## Flogo de Teste

### Cenário de Sucesso - Execução Completa do Pipeline
1. Enviar POST para `/bi/pipelines/executar` com configuração do pipeline
2. Sistema deve validar a configuração e retornar status 202 Accepted
3. Sistema deve executar ingestão, validação, perfilagem e transformação
4. Sistema deve gravar dados no destino configurado
5. Sistema deve retornar status 200 OK com ID da execução e métricas de qualidade
6. Consultar GET `/bi/pipelines/execucoes/{id}` deve retornar detalhes completos

### Cenário de Sucesso - Rastreabilidade de Linhagem
1. Consultar GET `/bi/pipelines/execucoes/{id}/linhagem`
2. Sistema deve retornar a linhagem completa: origem → transformações → destino
3. Cada transformação deve estar documentada com parâmetros utilizados

### Cenário de Sucesso - Versionamento
1. Modificar a configuração do pipeline (adicionar nova transformação)
2. Executar o pipeline novamente
3. Sistema deve criar uma nova versão (ex: 1.1)
4. Ambas as versões devem estar disponíveis para consulta

### Cenário de Erro - Falha na Validação de Qualidade
1. Executar pipeline com dados abaixo do limiar de qualidade (completude < 80%)
2. Sistema deve suspender o pipeline e retornar status 422 Unprocessable Entity
3. Sistema deve notificar o analista sobre os dados fora do parâmetro

## Cenário de Teste

**Passos:**
1. Executar a operação descrita.
2. Verificar o resultado.

**Resultado Esperado:**
A operação é executada com sucesso.

## Validações Esperadas
- [ ] Pipeline é executado com todas as etapas (ingestão, validação, perfilagem, transformação)
- [ ] Linhagem de dados é registrada (RN-BI-001.1)
- [ ] Versionamento de pipeline funciona (RN-BI-001.2)
- [ ] Métricas de qualidade são calculadas (RN-BI-001.3)
- [ ] Execução é auditável com usuário, timestamp, parâmetros (RN-BI-001.4)
- [ ] Dados abaixo do limiar de qualidade suspendem o pipeline



## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-080** e valida a regra de negócio **RN-BI-001**.

## Resultado Esperado
Todos os cenários de teste passam com status esperado e rastreabilidade completa do pipeline.

---
*Este documento segue o padrao AI Unified Process (AIUP).*


## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

