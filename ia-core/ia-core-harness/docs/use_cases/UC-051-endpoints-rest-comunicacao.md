# UC-051 - Endpoints REST de Comunicacao

## Identificador
UC-051

## Titulo
Endpoints REST de Comunicacao

## Descricao
Caso de uso para exposicao de endpoints REST do modulo ia-core-communication-rest, incluindo endpoints de envio de email, SMS e consulta de historico de notificacoes. Baseado no panorama de codigo extraído (state.json).

## Rastreabilidade
- Fonte: panorama_codigo do state.json - modulo ia-core-communication-rest (camada rest, 4 classes Java)
- Regra de negocio: RN-JWT (Autenticacao stateless JWT), RN-FILTER (Filtragem dinamica via Specification)
- ADR vinculado: ADR-028 (JWT para autenticacao), ADR-208 (Padrao Filtros Dinamicos)
- Documento AUP: este arquivo

## Atores
- Usuario Final (via EmailHistory, TemplateEditor)
- Cliente REST externo

## Pre-condicoes
- Modulo ia-core-communication-service em execucao
- Usuario autenticado via JWT (quando aplicavel)

## Pos-condicoes
- Endpoints REST de comunicacao expostos e funcionais
- Envio de email/SMS disponível via API
- Historico de notificacoes consultavel

---
*Este documento segue o padrao AI Unified Process (AIUP).*
