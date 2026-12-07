# TC-CDU047 - DTOs e Mappers LLM

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-047-DTOs-e-Mappers-LLM

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-047-DTOs-e-Mappers-LLM |
| Modulo | ia-core-llm-service-model |
| Versao | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-CDU047-001: Fluxo Principal - Conversao DTO<->Entidade LLM

**Cenario:** Verificar a conversao de DTOs LLM para entidades de dominio via MapStruct.

**Pre-condicoes:**
- Modulo ia-core-llm-service-model compilado
- Entidades LLM (Conversation, ChatMessage, Prompt, Agente) definidas em ia-core-llm-model
- Mappers MapStruct configurados (componentModel=spring)

**Passos:**
1. Instanciar um ChatRequestDTO com dados validos
2. Chamar o mapper para converter DTO em entidade de dominio
3. Verificar que os campos foram mapeados corretamente
4. Converter a entidade de volta para DTO (ChatResponseDTO)
5. Verificar que o DTO resultante contem os dados esperados

**Resultado Esperado:**
- A conversao DTO<->Entidade e realizada sem erros
- Os campos mapeados estao consistentes entre DTO e entidade
- Nenhuma informacao e perdida na conversao

**Referencia CDU:** UC-047-DTOs-e-Mappers-LLM
**Regra de negocio:** RN-MAPPER

### TC-CDU047-002: Fluxo de Excecao - DTO Invalido

**Cenario:** Verificar o tratamento de DTOs LLM com dados invalidos ou ausentes.

**Pre-condicoes:**
- Modulo ia-core-llm-service-model em execucao

**Passos:**
1. Enviar um ChatRequestDTO com campos obrigatorios ausentes (ex.: mensagem vazia)
2. Chamar o mapper para converter DTO em entidade
3. Verificar que o sistema trata a invalidez adequadamente

**Resultado Esperado:**
- Erro de validacao e lancado com mensagem clara
- Nenhuma entidade invalida e persistida
- Sistema permanece em estado consistente

**Referencia CDU:** UC-047-DTOs-e-Mappers-LLM
**Regra de negocio:** RN-MAPPER
