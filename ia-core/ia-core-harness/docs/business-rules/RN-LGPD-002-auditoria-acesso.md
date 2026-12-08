# RN-LGPD-002 - Registro de Operações de Tratamento deve ser mantido

## Visão Geral
Regra de negócio que define a obrigatoriedade de registro de todas as operações de tratamento de dados pessoais, conforme Artigo 37 da LGPD (Lei 13.709/2018).

## Referência
- CDU: UC-077 (Gerenciar Auditoria de Acesso a Dados Pessoais)
- Módulo: ia-core-lgpd-service
- Change: lgpd-spec

## Regras de Negócio

### RN-LGPD-002.1 - Registro Obrigatório de Operações
Toda operação de tratamento de dados pessoais deve ser registrada, incluindo: tipo de dado, finalidade, base legal, usuário responsável, timestamp e dados afetados.

**Critério:** Toda operação de CREATE, READ, UPDATE, DELETE sobre dados pessoais deve gerar um registro em LgpdAuditAccess.

### RN-LGPD-002.2 - Imutabilidade dos Registros de Auditoria
Registros de auditoria não podem ser alterados ou excluídos após sua criação. Eles devem ser mantidos pelo período exigido pela legislação aplicável.

**Critério:** A entidade LgpdAuditAccess não deve permitir operações de UPDATE ou DELETE via serviço. Soft-delete não é permitido para registros de auditoria.

### RN-LGPD-002.3 - Rastreabilidade Completa
Cada registro de auditoria deve conter informações suficientes para identificar quem fez o quê, com quais dados, quando e por qual base legal.

**Critério:** Os campos obrigatórios do registro de auditoria são: usuario_id, operacao, dados_afetados, timestamp, base_legal, contexto_execucao.

### RN-LGPD-002.4 - Acesso aos Registros
Apenas o Encarregado de Proteção de Dados (DPO) e auditores autorizados podem consultar os registros de auditoria.

**Critério:** O acesso aos registros de auditoria deve ser restrito por role de segurança (DPO, AUDITOR).

## Regra

Esta regra define os requisitos de negócio aplicáveis.

## Padrão de Implementação
Implementar via Domain Events (ADR-005) para captura automática de operações de tratamento. Usar Business Rule Chain (ADR-018) para validação de permissões de acesso. Registros de auditoria são imutáveis por design.

## Critérios

| Critério | Valor |
|----------|-------|
| Conformidade | 100% |
| Aplicabilidade | Todas as instâncias |

## Referências
- Lei 13.709/2018 (LGPD), Art. 37
- Change OpenSpec: lgpd-spec
- CDU vinculado: UC-077



## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

