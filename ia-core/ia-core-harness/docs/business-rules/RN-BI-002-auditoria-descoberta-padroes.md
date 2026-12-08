# RN-BI-002 - Descoberta de padrões deve ser auditável

## Visão Geral
Regra de negócio que define a obrigatoriedade de auditoria em processos de descoberta de padrões, incluindo algoritmos utilizados, parâmetros e resultados com métricas de confiança.

## Referência
- CDU: UC-081 (Gerenciar Descoberta de Padrões)
- Módulo: ia-core-bi-service
- Change: ia-core-bi-module

## Regras de Negócio

### RN-BI-002.1 - Registro de Algoritmo e Parâmetros
Cada execução de descoberta de padrões deve registrar o algoritmo utilizado, seus parâmetros e a versão do algoritmo.

**Critério:** O registro de descoberta deve conter: algoritmo_utilizado, parametros_algoritmo, versao_algoritmo.

### RN-BI-002.2 - Métricas de Confiança
Cada padrão descoberto deve ter métricas de confiança calculadas (suporte, confiança, elevação, p-valor, etc.) de acordo com o tipo de algoritmo.

**Critério:** Cada padrão descoberto deve conter metricas_confianca com valores válidos para o algoritmo utilizado.

### RN-BI-002.3 - Reprodutibilidade
Execuções de descoberta de padrões com os mesmos dados e parâmetros devem produzir os mesmos resultados, garantindo reprodutibilidade científica.

**Critério:** Dados de entrada, parâmetros e versão do algoritmo devem ser armazenados para permitir reprodutibilidade.

### RN-BI-002.4 - Limiar de Significância
Padrões descobertos devem ser validados contra um limiar de significância estatística antes de serem considerados válidos para consumo.

**Critério:** Apenas padrões com p-valor abaixo do limiar configurado (padrão: 0.05) devem ser marcados como significativos.

## Regra

Esta regra define os requisitos de negócio aplicáveis.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras: validar algoritmo → executar descoberta → calcular métricas → validar significância → registrar auditoria.

## Critérios

| Critério | Valor |
|----------|-------|
| Conformidade | 100% |
| Aplicabilidade | Todas as instâncias |

## Referências
- Change OpenSpec: ia-core-bi-module
- CDU vinculado: UC-081



## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

