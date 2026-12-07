# UC-049 - DTOs de Agendamento Quartz

## Identificador
UC-049

## Titulo
DTOs de Agendamento Quartz

## Descricao
Caso de uso para gerenciamento de DTOs e mappers do modulo ia-core-quartz-service-model, incluindo CreateJobRequest, JobDetailDTO e conversores para agendamento de jobs via Spring Quartz. Baseado no panorama de codigo extraído (state.json).

## Rastreabilidade
- Fonte: panorama_codigo do state.json - modulo ia-core-quartz-service-model (camada service-model, 29 classes Java)
- Regra de negocio: RN-MAPPER (Mapeamento DTO<->Entidade via MapStruct)
- ADR vinculado: ADR-210 (Padrao DTO Mapper), ADR-017 (Flyway para migracoes)
- Documento AUP: este arquivo

## Atores
- Administrador de sistema
- Servico de agendamento (ia-core-quartz-service)

## Pre-condicoes
- Modulo ia-core-quartz-model com entidades JobDetail e JobExecution definidas
- Spring Quartz configurado na aplicacao

## Pos-condicoes
- DTOs de agendamento disponiveis para uso pelo servico
- Mappers configurados para conversao DTO<->Entidade de job
- Requests de criacao de job validados

---
*Este documento segue o padrao AI Unified Process (AIUP).*
