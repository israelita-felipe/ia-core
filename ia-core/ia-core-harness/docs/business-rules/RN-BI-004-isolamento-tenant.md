# RN-BI-004 - Orquestração multi-agente deve ter isolamento de tenant

## Visão Geral
Regra de negócio que define a obrigatoriedade de isolamento de tenant em orquestrações multi-agente de BI, garantindo que dados de um tenant não sejam acessíveis por agentes de outro tenant.

## Referência
- CDU: UC-BI-004 (Gerenciar Orquestração Multi-agente BI)
- Módulo: ia-core-bi-service
- Change: ia-core-bi-module

## Regras de Negócio

### RN-BI-004.1 - Isolamento de Dados por Tenant
Agentes de BI só podem acessar dados do tenant ao qual estão associados. Dados de outros tenants são invisíveis e inacessíveis.

**Critério:** Toda consulta executada por um agente deve incluir o filro de tenant_id automaticamente.

### RN-BI-004.2 - Comunicação Entre Agentes com Auditoria
Comunicação entre agentes na orquestração deve ser registrada com origem, destino, mensagem e timestamp, para auditoria completa.

**Critério:** Cada mensagem entre agentes deve gerar um registro de auditoria com tenant_id de ambos os agentes envolvidos.

### RN-BI-004.3 - Protocolo de Agente Validado
Agentes só podem participar de orquestração se seu protocolo for válido e aprovado (CrewAI, LangGraph, custom registrado).

**Critério:** O campo protocolo_do_agente deve estar em uma lista de protocolos aprovados.

### RN-BI-004.4 - Resultado Consolidado por Tenant
O resultado consolidado da orquestração deve ser específico do tenant e não deve vazar dados de outros tenants.

**Critério:** O resultado final deve ser filtrado pelo tenant_id antes de ser disponibilizado.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras: validar tenant → validar protocolo → executar orquestração → auditar comunicação → consolidar resultado. Usar Domain Events (ADR-005) para eventos de orquestração.

## Referências
- Change OpenSpec: ia-core-bi-module
- CDU vinculado: UC-BI-004
