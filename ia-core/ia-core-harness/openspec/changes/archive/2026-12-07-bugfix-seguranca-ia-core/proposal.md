# Change: Bugfix Segurança ia-core

## Summary
Correção de bugs identificados no módulo ia-core-security: desincronização view-service (endpoint /refresh ausente), NPEs em ContextRegistry, AuthenticationDetails, RoleService e UserService.

## Motivation
A análise sistemática do fluxo de segurança revelou bugs de má implementação e sincronização entre camadas que causavam falhas em runtime (token refresh, contextos de autorização, alteração/reset de senha).

## Scope
- ia-core-rest: adicionar endpoint /refresh em AuthenticationBaseController.
- ia-core-security-service: null-safety em ContextRegistry, RoleService, UserService.
- ia-core-security-view: null-safety em AuthenticationDetails.
