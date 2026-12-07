# TC-CDU051 - Endpoints REST de Comunicacao

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-051-Endpoints-REST-de-Comunicacao

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-051-Endpoints-REST-de-Comunicacao |
| Modulo | ia-core-communication-rest |
| Versao | 1.0 |
| Status | Proposed |

## Cenarios de Teste

### TC-CDU051-001: Fluxo Principal - Envio de Email via REST

**Cenario:** Verificar o endpoint REST de envio de email com autenticacao JWT.

**Pre-condicoes:**
- Modulo ia-core-communication-rest em execucao
- Usuario autenticado com token JWT valido
- Modulo ia-core-communication-service em execucao

**Passos:**
1. Enviar requisicao POST para o endpoint de envio de email com corpo valido
2. Incluir token JWT no cabecalho de autorizacao
3. Verificar que o endpoint processa a requisicao com sucesso
4. Verificar que a resposta e retornada no formato JSON padronizado

**Resultado Esperado:**
- Endpoint responde com status HTTP 200
- Resposta contem SendResultDTO em JSON
- Autenticacao JWT validada com sucesso

**Referencia CDU:** UC-051-Endpoints-REST-de-Comunicacao
**Regra de negocio:** RN-JWT

### TC-CDU051-002: Fluxo de Excecao - Falha no Envio

**Cenario:** Verificar o tratamento de falha no envio de email via REST.

**Pre-condicoes:**
- Modulo ia-core-communication-rest em execucao

**Passos:**
1. Enviar requisicao com dados de email invalidos
2. Verificar que o sistema trata a falha adequadamente

**Resultado Esperado:**
- Endpoint responde com status de erro adequado (4xx ou 5xx)
- Mensagem de erro clara sobre a falha de envio
- Nenhum email parcial enviado

**Referencia CDU:** UC-051-Endpoints-REST-de-Comunicacao
**Regra de negocio:** RN-JWT
