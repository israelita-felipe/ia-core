# TC-LGPD-002 - Auditoria de Acesso a Dados Pessoais

## Identificador
TC-LGPD-002

## Título
Auditoria de Acesso a Dados Pessoais

## CDU Relacionado
UC-077 - Gerenciar Auditoria de Acesso a Dados Pessoais

## RN Relacionada
RN-LGPD-002 - Registro de Operações de Tratamento deve ser mantido

## Descrição
Verificar se o sistema registra automaticamente todas as operações de tratamento de dados pessoais e se os registros são imutáveis.

## Pré-condições
- Módulo ia-core-lgpd-service em execução
- Entidade LgpdAuditAccess configurada no banco de dados
- Usuário com papel DPO ou AUDITOR autenticado

## Dados de Teste
- Operação: READ (consulta de dados pessoais)
- Usuário: "admin.dpo@empresa.com"
- Dados afetados: "CPF, nome, email do titular X"
- Base legal: "Obrigação legal (Art. 7º, II)"
- Timestamp: "2026-12-08T10:00:00Z"

## Flogo de Teste

### Cenário de Sucesso - Registro Automático de Auditoria
1. Executar operação de consulta de dados pessoais via REST API
2. Sistema deve interceptar a operação e criar registro em LgpdAuditAccess
3. Consultar GET `/lgpd/auditoria` deve retornar o registro criado
4. Registro deve conter: usuario_id, operacao, dados_afetados, timestamp, base_legal

### Cenário de Sucesso - Imutabilidade de Registros
1. Tentar executar PUT `/lgpd/auditoria/{id}` para alterar um registro existente
2. Sistema deve retornar status 405 Method Not Allowed ou 403 Forbidden
3. Registro original deve permanecer inalterado no banco de dados

### Cenário de Sucesso - Consulta por DPO
1. Autenticar como usuário com papel DPO
2. Enviar GET `/lgpd/auditoria?periodo=2026-12-01..2026-12-08`
3. Sistema deve retornar lista de registros do período
4. Registros devem incluir todos os campos obrigatórios

### Cenário de Erro - Acesso Não Autorizado
1. Autenticar como usuário sem papel DPO ou AUDITOR
2. Enviar GET `/lgpd/auditoria`
3. Sistema deve retornar status 403 Forbidden

## Cenário de Teste

**Passos:**
1. Executar a operação descrita.
2. Verificar o resultado.

**Resultado Esperado:**
A operação é executada com sucesso.

## Validações Esperadas
- [ ] Todas as operações de tratamento geram registro de auditoria (RN-LGPD-002.1)
- [ ] Registros de auditoria são imutáveis (RN-LGPD-002.2)
- [ ] Registros contêm todos os campos obrigatórios (RN-LGPD-002.3)
- [ ] Acesso restrito a DPO e AUDITOR (RN-LGPD-002.4)



## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-077** e valida a regra de negócio **RN-LGPD-002**.

## Resultado Esperado
Todos os cenários de teste passam com status esperado e registros de auditoria corretos.

---
*Este documento segue o padrao AI Unified Process (AIUP).*


## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

