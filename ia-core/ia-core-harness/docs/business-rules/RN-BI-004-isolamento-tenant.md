# RN-BI-004 - Orquestração multi-agente deve ter isolamento de tenant

## Visão Geral
Regra de negócio que define a obrigatoriedade de isolamento de tenant em orquestrações multi-agente de BI, garantindo que dados de um tenant não sejam acessíveis por agentes de outro tenant.

## Referência
- CDU: UC-083 (Gerenciar Orquestração Multi-agente BI)
- Módulo: ia-core-bi-service
- Change: ia-core-bi-module
- Artigo: arXiv:2509.23988 (LLM/Agent-as-Data-Analyst - 4 objetivos de design)

## Regras de Negócio

### RN-BI-004.1 - Isolamento de Dados por Tenant
Agentes de BI só podem acessar dados do tenant ao qual estão associados. Dados de outros tenants são invisíveis e inacessíveis.

**Critério:** Toda consulta executada por um agente deve incluir o filtro de tenant_id automaticamente. Consultas sem tenant_id são rejeitadas.

### RN-BI-004.2 - Comunicação Entre Agentes com Auditoria
Comunicação entre agentes na orquestração deve ser registrada com origem, destino, mensagem e timestamp, para auditoria completa.

**Critério:** Cada mensagem entre agentes deve gerar um registro de auditoria com tenant_id de ambos os agentes envolvidos. Mensagens entre tenants diferentes são bloqueadas.

### RN-BI-004.3 - Protocolo de Agente Validado
Agentes só podem participar de orquestração se seu protocolo for válido e aprovado (CrewAI, LangGraph, custom registrado).

**Critério:** O campo protocolo_do_agente deve estar em uma lista de protocolos aprovados. Agentes com protocolo não aprovado são impedidos de executar.

### RN-BI-004.4 - Resultado Consolidado por Tenant
O resultado consolidado da orquestração deve ser específico do tenant e não deve vazar dados de outros tenants.

**Critério:** O resultado final deve ser filtrado pelo tenant_id antes de ser disponibilizado. Nenhum dado de outro tenant pode aparecer no resultado.

### RN-BI-004.5 - Quatro Objetivos de Design para Agentes de Análise
A orquestração multi-agente deve atender aos quatro objetivos de design para agentes de análise de dados inteligentes (arXiv:2509.23988):

**a) Semantic-aware design:** O sistema deve entender a semântica dos dados de negócio, não apenas a estrutura técnica.
**Critério:** Agentes devem usar knowledge base de domínio empresarial para interpretar consultas.

**b) Autonomous pipelines:** Pipelines devem executar de forma autônoma sem intervenção manual contínua.
**Critério:** Orquestrador deve decidir fluxo de execução dinamicamente com base nos resultados intermediários.

**c) Tool-augmented workflows:** Agentes devem ter acesso a ferramentas externas via MCP (Model Context Protocol).
**Critério:** Cada agente pode invocar ferramentas externas registradas no MCP para ampliar suas capacidades.

**d) Open-world tasks:** Sistema deve suportar tarefas fora do escopo pré-definido.
**Critério:** Quando uma tarefa não corresponde a nenhum padrão conhecido, sistema deve solicitar esclarecimento ou decompor em subtarefas conhecidas.

## Regra

Esta regra define os requisitos de negócio aplicáveis.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras: validar tenant → validar protocolo → executar orquestração com 4 objetivos de design → auditar comunicação → consolidar resultado filtrado por tenant. Usar Domain Events (ADR-005) para eventos de orquestração.

## Critérios

| Critério | Valor |
|----------|-------|
| Conformidade | 100% |
| Aplicabilidade | Todas as instâncias |

## Caso de Teste Vinculado

TC-BI-004 - Orquestração Multi-agente BI

## Referências
- Change OpenSpec: ia-core-bi-module
- CDU vinculado: UC-083
- Artigo: arXiv:2509.23988 (LLM/Agent-as-Data-Analyst - 4 objetivos de design)



## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

