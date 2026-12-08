# UC-050 - DTOs de Comunicacao

## Identificador
UC-050

## Titulo
DTOs de Comunicacao

## Descricao
Caso de uso para gerenciamento de DTOs e mappers do modulo ia-core-communication-service-model, incluindo SendEmailRequest, SendResultDTO e conversores para email, SMS e notificacoes. Baseado no panorama de codigo extraído (state.json).

## Rastreabilidade
- Fonte: panorama_codigo do state.json - modulo ia-core-communication-service-model (camada service-model, 23 classes Java)
- Regra de negocio: RN-MAPPER (Mapeamento DTO<->Entidade via MapStruct)
- ADR vinculado: ADR-210 (Padrao DTO Mapper), ADR-001 (MapStruct para DTOs)
- Documento AUP: este arquivo

## Atores
- Servico de comunicacao (ia-core-communication-service)
- Usuario Final (via EmailHistory, TemplateEditor)

## Pre-condicoes
- Modulo ia-core-communication-model com entidades Email, Notification, Channel definidas
- Configuracao de email/SMS disponível

## Pos-condicoes
- DTOs de comunicacao disponiveis para uso pelo servico
- Mappers configurados para conversao DTO<->Entidade de comunicacao
- Resultados de envio (SendResultDTO) estruturados

---
*Este documento segue o padrao AI Unified Process (AIUP).*
