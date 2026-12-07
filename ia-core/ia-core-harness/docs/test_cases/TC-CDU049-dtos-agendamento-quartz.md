# TC-CDU049 - DTOs de Agendamento Quartz

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-049-DTOs-de-Agendamento-Quartz

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-049-DTOs-de-Agendamento-Quartz |
| Modulo | ia-core-quartz-service-model |
| Versao | 1.0 |
| Status | Proposed |

## Cenarios de Teste

### TC-CDU049-001: Fluxo Principal - Criacao de Job via DTO

**Cenario:** Verificar a criacao de um job Quartz a partir de um CreateJobRequest DTO.

**Pre-condicoes:**
- Modulo ia-core-quartz-service-model compilado
- Entidades JobDetail e JobExecution definidas em ia-core-quartz-model
- Spring Quartz configurado

**Passos:**
1. Instanciar um CreateJobRequest DTO com dados validos (nome, cron, classe do job)
2. Chamar o mapper para converter DTO em entidade JobDetail
3. Verificar que os campos foram mapeados corretamente
4. Converter a entidade de volta para JobDetailDTO
5. Verificar que o DTO resultante contem os dados esperados

**Resultado Esperado:**
- A conversao DTO<->Entidade e realizada sem erros
- Os campos de agendamento (cron, nome, classe) estao consistentes
- JobDetailDTO disponível para uso pelo servico de agendamento

**Referencia CDU:** UC-049-DTOs-de-Agendamento-Quartz
**Regra de negocio:** RN-MAPPER

### TC-CDU049-002: Fluxo de Excecao - DTO de Job Invalido

**Cenario:** Verificar o tratamento de DTOs de agendamento com dados invalidos.

**Pre-condicoes:**
- Modulo ia-core-quartz-service-model em execucao

**Passos:**
1. Enviar um CreateJobRequest com cron invalido ou nome ausente
2. Tentar converter DTO em entidade JobDetail
3. Verificar que o sistema trata a invalidez adequadamente

**Resultado Esperado:**
- Erro de validacao lancado com mensagem clara
- Nenhum job invalido e agendado
- Sistema permanece em estado consistente

**Referencia CDU:** UC-049-DTOs-de-Agendamento-Quartz
**Regra de negocio:** RN-MAPPER
