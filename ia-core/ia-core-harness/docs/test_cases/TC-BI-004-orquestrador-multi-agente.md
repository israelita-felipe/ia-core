# TC-BI-004 - Orquestração Multi-agente BI

## Identificador
TC-BI-004

## Título
Orquestração Multi-agente BI

## CDU Relacionado
UC-083 - Gerenciar Orquestração Multi-agente BI

## RN Relacionada
RN-BI-004 - Orquestração multi-agente deve ter isolamento de tenant

## Descrição
Verificar se o sistema coordena múltiplos agentes de IA em tarefas de BI com isolamento de tenant e auditoria de comunicação entre agentes.

## Pré-condições
- Módulo ia-core-bi-service em execução
- Agentes de BI configurados com papéis definidos
- Padrão de orquestração definido (sequencial, paralelo, hierárquico)
- Isolamento de tenant configurado

## Dados de Teste
- Padrão de orquestração: "sequencial"
- Tenant ID: "tenant_empresa_a"
- Agentes: "agente_extracao, agente_validacao, agente_relatorio"
- Protocolo: "langgraph"

## Flogo de Teste

### Cenário de Sucesso - Orquestração Sequencial
1. Enviar POST para `/bi/orquestracao/executar` com padrão sequencial e agentes
2. Sistema deve iniciar os agentes na ordem definida
3. Agente 1 executa extração e passa resultado para agente 2
4. Agente 2 executa validação e passa resultado para agente 3
5. Agente 3 executa geração de relatório
6. Sistema deve retornar status 200 OK com resultado consolidado

### Cenário de Sucesso - Isolamento de Tenant
1. Executar orquestração com tenant_id "tenant_empresa_a"
2. Executar orquestração com tenant_id "tenant_empresa_b"
3. Resultados de cada tenant devem conter apenas dados do próprio tenant
4. Dados de tenant_empresa_a não devem aparecer nos resultados de tenant_empresa_b

### Cenário de Sucesso - Auditoria de Comunicação
1. Consultar GET `/bi/orquestracao/{id}/comunicacao`
2. Sistema deve retornar todas as mensagens trocadas entre agentes
3. Cada mensagem deve conter: origem, destino, conteudo, timestamp, tenant_id

### Cenário de Erro - Agente Indisponível
1. Configurar orquestração com um agente que não responde
2. Sistema deve detectar a falha e tentar reexecução (retry)
3. Se a falha persistir, sistema deve continuar com agentes restantes ou cancelar
4. Sistema deve retornar status 200 OK com aviso de falha parcial ou 503 Service Unavailable

### Cenário de Erro - Protocolo não Aprovado
1. Enviar POST com protocolo "protocolo_nao_aprovado"
2. Sistema deve retornar status 400 Bad Request
3. Mensagem de erro deve indicar protocolo não suportado

### Cenário de Erro - Vazamento de Dados entre Tenants
1. Executar orquestração com tenant_id "tenant_empresa_a"
2. Tentar acessar dados de "tenant_empresa_b" na mesma orquestração
3. Sistema deve bloquear a consulta e retornar status 403 Forbidden
4. Evento de segurança deve ser registrado no log de auditoria
5. DPO deve ser alertado sobre tentativa de vazamento

### Cenário de Sucesso - Quatro Objetivos de Design
1. Executar orquestração multi-agente com semantic-aware design
2. Sistema deve usar knowledge base de domínio para interpretar consultas
3. Executar pipeline autônomo sem intervenção manual
4. Sistema deve decidir fluxo de execução dinamicamente
5. Executar com tool-augmented workflows (agentes com acesso a ferramentas MCP)
6. Sistema deve suportar open-world task (tarefa fora do escopo pré-definido)
7. Sistema deve solicitar esclarecimento ou decompor em subtarefas conhecidas

## Cenário de Teste

**Passos:**
1. Executar a operação descrita.
2. Verificar o resultado.

**Resultado Esperado:**
A operação é executada com sucesso.

## Validações Esperadas
- [ ] Orquestração sequencial executa agentes na ordem definida (RN-BI-004)
- [ ] Isolamento de tenant é mantido entre execuções (RN-BI-004.1)
- [ ] Vazamento de dados entre tenants é bloqueado (RN-BI-004.1)
- [ ] Comunicação entre agentes é auditada com tenant_id (RN-BI-004.2)
- [ ] Protocolo de agente é validado (RN-BI-004.3)
- [ ] Resultado consolidado é específico do tenant (RN-BI-004.4)
- [ ] Semantic-aware design é atendido (RN-BI-004.5)
- [ ] Autonomous pipelines é atendido (RN-BI-004.5)
- [ ] Tool-augmented workflows é atendido (RN-BI-004.5)
- [ ] Open-world tasks é atendido (RN-BI-004.5)



## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-083** e valida a regra de negócio **RN-BI-004**.

## Resultado Esperado
Todos os cenários de teste passam com status esperado, isolamento de tenant garantido, vazamento de dados bloqueado, e quatro objetivos de design atendidos.

---
*Este documento segue o padrao AI Unified Process (AIUP).*


## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

