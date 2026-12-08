# TC-BI-004 - Orquestração Multi-agente BI

## Identificador
TC-BI-004

## Título
Orquestração Multi-agente BI

## CDU Relacionado
UC-BI-004 - Gerenciar Orquestração Multi-agente BI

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

## Validações Esperadas
- [ ] Orquestração sequencial executa agentes na ordem definida (RN-BI-004)
- [ ] Isolamento de tenant é mantido entre execuções (RN-BI-004.1)
- [ ] Comunicação entre agentes é auditada (RN-BI-004.2)
- [ ] Protocolo de agente é validado (RN-BI-004.3)
- [ ] Resultado consolidado é específico do tenant (RN-BI-004.4)

## Resultado Esperado
Todos os cenários de teste passam com status esperado e isolamento de tenant garantido.

---
*Este documento segue o padrao AI Unified Process (AIUP).*
