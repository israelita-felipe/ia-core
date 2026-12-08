# RN-BI-001 - Pipeline de BI deve ter rastreabilidade completa

## Visão Geral
Regra de negócio que define a obrigatoriedade de rastreabilidade completa em pipelines de Business Intelligence, desde a ingestão até a entrega dos resultados analíticos.

## Referência
- CDU: UC-080 (Gerenciar Pipeline de BI)
- Módulo: ia-core-bi-service
- Change: ia-core-bi-module

## Regras de Negócio

### RN-BI-001.1 - Rastreabilidade de Linhagem de Dados
Cada etapa do pipeline de BI deve registrar a origem dos dados, transformações aplicadas e destino final, permitindo rastrear a linhagem completa dos dados.

**Critério:** Cada registro de execução de pipeline deve conter: origem_dados, transformacoes_aplicadas, destino_dados, versao_pipeline.

### RN-BI-001.2 - Versionamento de Pipeline
Pipelines de BI devem ser versionados. Alterações na configuração do pipeline devem gerar uma nova versão, mantendo o histórico de execuções por versão.

**Critério:** O campo `versao_pipeline` deve ser incrementado a cada alteração na configuração. Execuções devem estar vinculadas à versão utilizada.

### RN-BI-001.3 - Métricas de Qualidade
Cada execução de pipeline deve calcular e registrar métricas de qualidade de dados (completude, consistência, precisão, atualidade).

**Critério:** O registro de execução deve conter metricas_qualidade com pelo menos: taxa_completude, taxa_consistencia, taxa_precisao.

### RN-BI-001.4 - Auditoria de Execuções
Todas as execuções de pipeline devem ser auditáveis, incluindo: quem iniciou, quando, com quais parâmetros, qual foi o resultado e quanto tempo demorou.

**Critério:** O registro de execução deve conter: usuario_iniciador, timestamp_inicio, timestamp_fim, parametros_execucao, resultado, duracao_ms.

## Regra

Esta regra define os requisitos de negócio aplicáveis.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras: validar configuração → executar pipeline → calcular métricas → registrar auditoria. Usar Domain Events (ADR-005) para notificar conclusão do pipeline.

## Critérios

| Critério | Valor |
|----------|-------|
| Conformidade | 100% |
| Aplicabilidade | Todas as instâncias |

## Referências
- Change OpenSpec: ia-core-bi-module
- CDU vinculado: UC-080



## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

