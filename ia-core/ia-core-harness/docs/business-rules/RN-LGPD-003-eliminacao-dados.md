# RN-LGPD-003 - Eliminação de dados deve ser realizada após término do tratamento

## Visão Geral
Regra de negócio que define os requisitos para eliminação, anonimização ou bloqueio de dados pessoais após o término do período de tratamento, conforme Artigos 15, 16 e 18 da LGPD.

## Referência
- CDU: UC-LGPD-003 (Gerenciar Eliminação e Anonimização de Dados)
- Módulo: ia-core-lgpd-service
- Change: lgpd-spec

## Regras de Negócio

### RN-LGPD-003.1 - Eliminação após Término do Tratamento
Dados pessoais devem ser eliminados após o término do período de tratamento, exceto nos casos de obrigação legal, pesquisa, transferência para terceiro com requisitos legais ou uso exclusivo do controlador com dados anonimizados.

**Critério:** Antes da eliminação, verificar se há obrigação legal de retenção. Se não houver, proceder com a eliminação.

### RN-LGPD-003.2 - Estratégias de Eliminação
A eliminação pode ser realizada por: exclusão física (DELETE), anonimização (ANONYMIZE), bloqueio (BLOCK) ou cripto-shredding (CRYPTO_SHRED). A estratégia é definida por tipo de dado e base legal.

**Critério:** O campo `estrategia_eliminacao` deve ter um dos valores válidos: DELETE, ANONYMIZE, BLOCK, CRYPTO_SHRED.

### RN-LGPD-003.3 - Cripto-shdering Irreversível
Quando a estratégia for cripto-shredding, a chave de criptografia deve ser destruída, tornando os dados irrecuperáveis de forma permanente.

**Critério:** Após a execução do cripto-shredding, a chave em LgpdSubjectKey deve ser invalidada e os dados devem tornar-se inacessíveis.

### RN-LGPD-003.4 - Registro da Eliminação
Toda operação de eliminação, anonimização ou bloqueio deve ser registrada no log de auditoria com a estratégia utilizada e o motivo legal.

**Critério:** A operação deve gerar registro em LgpdAuditAccess com o tipo de operação e a estratégia aplicada.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras: verificar obrigação legal → selecionar estratégia → executar eliminação → registrar auditoria. Usar Service Validator (ADR-019) para validação dos parâmetros de eliminação.

## Referências
- Lei 13.709/2018 (LGPD), Art. 15, 16 e 18
- Change OpenSpec: lgpd-spec
- CDU vinculado: UC-LGPD-003
