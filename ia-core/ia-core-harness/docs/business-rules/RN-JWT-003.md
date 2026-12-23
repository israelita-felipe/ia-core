# RN-JWT-003 - Revogação em Cascata

## Visão Geral
A revogação de um token deve se propagar aos componentes interessados via evento de domínio, garantindo que o token deixe de ser aceito.

## Referência
- **CDU**: UC-103 - Revogar Token (fluxo de revogação em cascata)
- **Casos de teste**: TC-CDU104
- **Módulo**: ia-core-security-service

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| ID | RN-JWT-003 |
| Módulo | ia-core-security-service |
| CDU vinculado | UC-103 |
| Change | token-storage-management |

## Regra
### RN-JWT-003 - Revogação em Cascata
- **Nome**: Revogação em cascata
- **Descrição**: `TokenRevokedEvent` deve invalidar o cache local e acionar os listeners habilitados (sessão e auditoria LGPD, condicionados a OQ-JWT-006).

## Critérios
- O listener de cache é obrigatório.
- O processamento deve ser idempotente para eventos duplicados.
- Falha em listener não pode desfazer a revogação persistida.
- Em multi-nó, a garantia de propagação inferior a 1 segundo exige Redis (OQ-JWT-010); sem ele, a janela é o TTL do cache.
- Spring Session e `LgpdAuditAccess` só podem ser integrados se aprovados em OQ-JWT-006.

**Severidade**: ERRO
**Referência CDU**: UC-103-revogar-token

## Padrão de Implementação
Listeners registrados em `CoreSecurityServiceConfiguration`, consumindo eventos de domínio do `ApplicationEventPublisher`.

## Referências
- ADR-005: Domain Events
- Classe: `com.ia.core.security.model.lgpd.LgpdAuditAccess`
- Nível de confiança: 🟡 INFERRED (derivado do design; implementação pendente)
