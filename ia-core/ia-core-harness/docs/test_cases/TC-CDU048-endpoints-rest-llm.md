# TC-CDU048 - Endpoints REST LLM

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-048-Endpoints-REST-LLM

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-048-Endpoints-REST-LLM |
| Modulo | ia-core-llm-rest |
| Versao | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-CDU048-001: Fluxo Principal - Endpoint de Conversacao LLM

**Cenario:** Verificar o endpoint REST de conversacao LLM com autenticacao JWT.

**Pre-condicoes:**
- Modulo ia-core-llm-rest em execucao
- Usuario autenticado com token JWT valido
- Modulo ia-core-llm-service em execucao

**Passos:**
1. Enviar requisicao POST para o endpoint de conversacao LLM com corpo valido
2. Incluir token JWT no cabecalho de autorizacao
3. Verificar que o endpoint processa a requisicao com sucesso
4. Verificar que a resposta e retornada no formato JSON padronizado

**Resultado Esperado:**
- Endpoint responde com status HTTP 200
- Resposta contem dados da conversacao LLM em JSON
- Autenticacao JWT validada com sucesso

**Referencia CDU:** UC-048-Endpoints-REST-LLM
**Referencia RN:** RN-MANTER-REST
**Regra de negocio:** RN-JWT

### TC-CDU048-002: Fluxo de Excecao - Autenticacao Falha

**Cenario:** Verificar a rejeicao de requisicoes sem autenticacao JWT valida.

**Pre-condicoes:**
- Modulo ia-core-llm-rest em execucao

**Passos:**
1. Enviar requisicao para o endpoint de conversacao LLM sem token JWT
2. Verificar que o sistema rejeita a requisicao

**Resultado Esperado:**
- Endpoint responde com status HTTP 401 (nao autorizado)
- Mensagem de erro clara sobre autenticacao necessaria
- Nenhum dado processado sem autenticacao

**Referencia CDU:** UC-048-Endpoints-REST-LLM
**Referencia RN:** RN-MANTER-REST
**Regra de negocio:** RN-JWT
