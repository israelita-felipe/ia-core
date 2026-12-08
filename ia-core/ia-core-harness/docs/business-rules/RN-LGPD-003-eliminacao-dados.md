# RN-LGPD-003 - Eliminação de dados deve ser realizada após término do tratamento

## Visão Geral
Regra de negócio que define os requisitos para eliminação, anonimização ou bloqueio de dados pessoais após o término do período de tratamento, conforme Artigos 15, 16 e 18 da LGPD.

## Referência
- CDU: UC-078 (Gerenciar Eliminação e Anonimização de Dados)
- Módulo: ia-core-lgpd-service
- Change: lgpd-spec
- Artigo: arXiv:2507.18360 (técnicas de anonimização para LGPD/GDPR)

## Regras de Negócio

### RN-LGPD-003.1 - Eliminação após Término do Tratamento
Dados pessoais devem ser eliminados após o término do período de tratamento, exceto nos casos de obrigação legal, pesquisa, transferência para terceiro com requisitos legais ou uso exclusivo do controlador com dados anonimizados.

**Critério:** Antes da eliminação, verificar se há obrigação legal de retenção. Se não houver, proceder com a eliminação.

### RN-LGPD-003.2 - Estratégias de Eliminação com Técnicas Formais
A eliminação pode ser realizada por: exclusão física (DELETE), anonimização (ANONYMIZE), bloqueio (BLOCK) ou cripto-shredding (CRYPTO_SHRED). A estratégia é definida por tipo de dado e base legal. A anonimização deve usar técnicas formais (k-anonimato, generalização, perturbação) conforme arXiv:2507.18360, não apenas remoção simplista de campos.

**Critério:** O campo `estrategia_eliminacao` deve ter um dos valores válidos: DELETE, ANONYMIZE, BLOCK, CRYPTO_SHRED. Quando ANONYMIZE, a técnica formal utilizada deve ser registrada (k_anonimato, generalizacao, perturbacao).

### RN-LGPD-003.3 - Anonimização Evita Reidentificação
A mera remoção de dados pessoais não garante anonimização conforme LGPD. Técnicas formais são essenciais para evitar reidentificação, especialmente quando dados são compartilhados com terceiros.

**Critério:** Quando a estratégia for ANONYMIZE, o sistema deve avaliar o trade-off privacidade vs utilidade e registrar a decisão em Privacy Decision Record.

### RN-LGPD-003.4 - Cripto-shredding Irreversível
Quando a estratégia for cripto-shredding, a chave de criptografia deve ser destruída, tornando os dados irrecuperáveis de forma permanente.

**Critério:** Após a execução do cripto-shredding, a chave em LgpdSubjectKey deve ser invalidada e os dados devem tornar-se inacessíveis.

### RN-LGPD-003.5 - Registro da Eliminação
Toda operação de eliminação, anonimização ou bloqueio deve ser registrada no log de auditoria com a estratégia utilizada, a técnica formal aplicada (quando ANONYMIZE) e o motivo legal.

**Critério:** A operação deve gerar registro em LgpdAuditAccess com o tipo de operação, a estratégia aplicada e a técnica de anonimização (quando aplicável).

## Regra

Esta regra define os requisitos de negócio aplicáveis.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras: verificar obrigação legal → selecionar estratégia → selecionar técnica formal de anonimização → executar eliminação → registrar auditoria → gravar Privacy Decision Record. Usar Service Validator (ADR-019) para validação dos parâmetros de eliminação.

## Critérios

| Critério | Valor |
|----------|-------|
| Conformidade | 100% |
| Aplicabilidade | Todas as instâncias |

## Referências
- Lei 13.709/2018 (LGPD), Art. 15, 16 e 18
- arXiv:2507.18360 (técnicas de anonimização para LGPD/GDPR)
- Change OpenSpec: lgpd-spec
- CDU vinculado: UC-078



## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

