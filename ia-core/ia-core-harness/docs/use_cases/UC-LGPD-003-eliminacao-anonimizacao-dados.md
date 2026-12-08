# UC-LGPD-003 - Gerenciar Eliminação e Anonimização de Dados

## Identificador
UC-LGPD-003

## Titulo
Gerenciar Eliminação e Anonimização de Dados

## Descricao
Caso de uso para eliminação, anonimização ou bloqueio de dados pessoais do titular, conforme Lei Geral de Proteção de Dados (LGPD - Lei 13.709/2018), Artigos 15, 16 e 18.

## Rastreabilidade
- Fonte: change lgpd-spec (openspec/changes/lgpd-spec/)
- Regra de negocio: RN-LGPD-003 (Eliminação de dados deve ser realizada após término do tratamento)
- ADR vinculado: ADR-018 (Business Rule Chain Pattern), ADR-019 (Service Validator Pattern)
- Change OpenSpec: lgpd-spec
- Documento AUP: este arquivo

## Atores
- Titular de Dados Pessoais
- Encarregado de Proteção de Dados (DPO)
- Controlador de Dados

## Pré-condições
- Módulo ia-core-lgpd-model compilado e disponível
- Entidade LgpdForgettablePayload e LgpdSubjectKey definidas
- Estratégia de eliminação configurada (DELETE, ANONYMIZE, BLOCK, CRYPTO_SHRED)
- Técnicas formais de anonimização definidas (k-anonimato, generalização, perturbação) conforme arXiv:2507.18360

## Pós-condições
- Dados pessoais são eliminados, anonimizados ou bloqueados conforme estratégia definida
- Anonimização segue técnicas formais (k-anonimato, generalização, perturbação) conforme arXiv:2507.18360
- Chaves de cripto-shredding são geradas e armazenadas de forma segura
- Operação de eliminação é registrada no log de auditoria
- Titular recebe confirmação da operação

## Objetivo
Garantir o direito do titular à eliminação, anonimização ou bloqueio de dados desnecessários, excessivos ou tratados em desconformidade com a LGPD, conforme Artigos 15, 16 e 18, com técnicas formais de anonimização que evitem reidentificação.

## Fluxo principal
1. Titular solicita eliminação, anonimização ou bloqueio de seus dados
2. Sistema valida a identidade do titular e a base legal da solicitação
3. Sistema identifica todos os dados pessoais do titular em tratamento
4. Sistema aplica a estratégia de eliminação configurada:
   - DELETE: exclusão física com verificação de obrigações legais de retenção
   - ANONYMIZE: anonimização com k-anonimato, generalização ou perturbação (evita reidentificação)
   - BLOCK: bloqueio reversível com metadata de retenção legal
   - CRYPTO_SHRED: cripto-shredding com destruição irreversível de chave
5. Sistema grava a operação no log de auditoria com técnica utilizada
6. Sistema confirma a execução ao titular

## Fluxos alternativos
- A1: Dados não podem ser eliminados por obrigação legal
  1. Sistema identifica que os dados são obrigatórios por lei
  2. Sistema bloqueia os dados em vez de eliminá-los (strategy BLOCK)
  3. Sistema informa o titular sobre a impossibilidade de eliminação total
  4. Sistema registra o motivo legal do bloqueio no log de auditoria

- A2: Reidentificação possível após anonimização simples
  1. Sistema detecta que remoção simplista de campos não impede reidentificação
  2. Sistema aplica técnica formal de anonimização (k-anonimato, generalização, perturbação)
  3. Sistema avalia trade-off privacidade vs utilidade dos dados
  4. Sistema registra decisão de anonimização em Privacy Decision Record


## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Regra de negocio | RN-LGPD-003 |
| Caso de teste vinculado | TC-LGPD-003 |
| Change OpenSpec | lgpd-spec |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
