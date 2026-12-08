# TC-CDU050 - DTOs de Comunicacao

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-050-DTOs-de-Comunicacao

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-050-DTOs-de-Comunicacao |
| Modulo | ia-core-communication-service-model |
| Versao | 1.0 |
| Status | Proposed |

## Cenarios de Teste

### TC-CDU050-001: Fluxo Principal - Envio de Email via DTO

**Cenario:** Verificar a conversao de SendEmailRequest DTO para entidade de email.

**Pre-condicoes:**
- Modulo ia-core-communication-service-model compilado
- Entidades Email, Notification, Channel definidas em ia-core-communication-model
- Mappers MapStruct configurados

**Passos:**
1. Instanciar um SendEmailRequest DTO com dados validos (destinatario, assunto, corpo)
2. Chamar o mapper para converter DTO em entidade Email
3. Verificar que os campos foram mapeados corretamente
4. Converter a entidade de volta para SendResultDTO
5. Verificar que o DTO de resultado contem o status do envio

**Resultado Esperado:**
- A conversao DTO<->Entidade e realizada sem erros
- Campos de email (destinatario, assunto, corpo) estao consistentes
- SendResultDTO disponível para uso pelo servico de comunicacao

**Referencia CDU:** UC-050-DTOs-de-Comunicacao
**Regra de negocio:** RN-MAPPER

### TC-CDU050-002: Fluxo de Excecao - DTO de Comunicacao Invalido

**Cenario:** Verificar o tratamento de DTOs de comunicacao com dados invalidos.

**Pre-condicoes:**
- Modulo ia-core-communication-service-model em execucao

**Passos:**
1. Enviar um SendEmailRequest com destinatario invalido ou ausente
2. Tentar converter DTO em entidade Email
3. Verificar que o sistema trata a invalidez adequadamente

**Resultado Esperado:**
- Erro de validacao lancado com mensagem clara
- Nenhum email enviado com dados invalidos
- Sistema permanece em estado consistente

**Referencia CDU:** UC-050-DTOs-de-Comunicacao
**Regra de negocio:** RN-MAPPER
