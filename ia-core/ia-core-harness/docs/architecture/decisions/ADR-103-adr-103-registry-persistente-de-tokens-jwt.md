---
adr: ADR-103
title: "ADR-103: Registry Persistente de Tokens JWT para Revogação, Rotação e Validação Offline"
status: Accepted
deciders: Israel Felipe de Lima Araújo Silva
data: 2026-12-21
tags:
  - adr
  - decisao-arquitetural
  - security
  - jwt
---

# ADR-103: Registry Persistente de Tokens JWT para Revogação, Rotação e Validação Offline

## Status
Accepted - registra a decisão tomada na change `token-storage-management` (OQ-JWT respondidas em 2026-12-21).

## Deciders
- Israel Felipe de Lima Araújo Silva

## Data
**Date:** 2026-12-21

## Tags
[architecture, security, jwt, token-revocation, cache, lgpd]

## Contexto e Problema
A autenticação do projeto é baseada em JWT (ADR-028 e ADR-043): o token carrega as claims e é validado sem estado no servidor. Isso não permite revogar um token antes do `exp`, renovar com prazo controlado, nem validar tokens em arquitetura distribuída sem consultar o serviço de autenticação a cada requisição.

Além disso, o código atual (`JwtCoreManager.generateToken`) não emite o claim `jti`, não há tabela para os metadados dos tokens, e tokens já emitidos não possuem registro. A entidade `JwtTokenRecord`, o enum `JwtTokenStatus` e o `JwtTokenRecordRepository` já existem como rascunho no código, sem migration.

## Drivers de Decisão
- Permitir revogação antecipada por `jti`, `sub`, `clientId` e `scope`.
- Permitir rotação de token com limite de extensão e auditoria.
- Validar tokens com baixa latência, sem ir ao banco a cada requisição.
- Preservar a auditoria exigida pela LGPD.
- Manter compatibilidade com o JWT stateless como mecanismo de autenticação.
- Evitar armazenar o token bruto no banco.

## Opções Consideradas
| Opção | Prós | Contras |
|---|---|---|
| Manter apenas JWT stateless com expiração curta | Sem estado, sem consulta adicional | Não revoga antes do `exp`; não controla renovação; não audita emissão |
| Registry persistente de metadados por `jti` com cache local | Revogação antecipada, rotação, auditoria e validação rápida | Introduz estado no servidor e dependência de banco/cache no caminho de autenticação |
| Sessão no servidor (opaque token) | Revogação trivial | Abandona JWT e ADR-028/ADR-043; maior acoplamento |

## Decisão
**Adotar a segunda opção**, refinando (sem substituir) ADR-028 e ADR-043:

1. O JWT continua sendo o mecanismo de autenticação; o registry armazena apenas metadados (`JwtTokenRecord`), nunca o token bruto.
2. Todo token emitido (access ou refresh) recebe um claim `jti` único e é registrado com `status=ACTIVE` na mesma transação da emissão.
3. A revogação é lógica (`status=REVOKED` + auditoria) e publica `TokenRevokedEvent`.
4. A validação consulta cache local (Caffeine) primeiro e o registry em caso de miss. Tokens sem registro são rejeitados (fail-closed) a partir da ativação.
5. O cache usa TTL por entrada `min(exp - now, 24h)` e é invalidado no evento de revogação. A garantia de propagação inferior a 1 segundo vale para single-node; Redis fica para fase 2.
6. A consulta de tokens e a revogação são restritas ao titular e a perfis administrativos.

Detalhes em `openspec/changes/token-storage-management/design.md`.

## Consequências
### Positivas
- Revogação antecipada e logout em todos os dispositivos.
- Rotação controlada e auditoria completa de emissão/revogação.
- Validação rápida com cache local.

### Negativas
- O caminho de autenticação passa a depender do registry (banco/cache).
- Tokens antigos serão rejeitados na ativação do fail-closed, exigindo reautenticação.
- O cache local em multi-nó aceita uma janela residual de revogação limitada pelo TTL enquanto não houver Redis.
- Crescimento da tabela exige job de expiração e política de retenção LGPD.

### Neutras
- ADR-028 e ADR-043 continuam válidas para o mecanismo de autenticação; esta ADR trata do ciclo de vida dos tokens.

## Referências
**Requirements:** NFR-JWT-001, NFR-JWT-002

- ADR-028: Usar JWT para Autenticação Stateless
- ADR-043: Use JWT Tokens for Authentication
- RFC 7519 (JWT), RFC 7009 (Token Revocation), RFC 6749 (OAuth 2.0)
- Use cases: UC-102, UC-103, UC-105, UC-106, UC-107
- Nota: não há NFR ou constraint no catálogo de requisitos cobrindo segurança de tokens; o vínculo será adicionado quando existir.
