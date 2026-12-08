# TC-LGPD-003 - Eliminação e Anonimização de Dados

## Identificador
TC-LGPD-003

## Título
Eliminação e Anonimização de Dados

## CDU Relacionado
UC-LGPD-003 - Gerenciar Eliminação e Anonimização de Dados

## RN Relacionada
RN-LGPD-003 - Eliminação de dados deve ser realizada após término do tratamento

## Descrição
Verificar se o sistema permite eliminar, anonimizar ou bloquear dados pessoais do titular conforme estratégia configurada.

## Pré-condições
- Módulo ia-core-lgpd-service em execução
- Entidade LgpdForgettablePayload e LgpdSubjectKey configuradas
- Titular de dados com dados em tratamento no sistema

## Dados de Teste
- Titular: "Maria Santos", CPF: "987.654.321-00"
- Estratégia de eliminação: "ANONYMIZE"
- Dados a serem eliminados: "endereco, telefone, historico_compras"
- Motivo legal: "Término do tratamento (Art. 15)"

## Flogo de Teste

### Cenário de Sucesso - Anonimização de Dados
1. Enviar POST para `/lgpd/eliminacao` com dados do titular e estratégia ANONYMIZE
2. Sistema deve verificar obrigações legais de retenção
3. Sistema deve anonimizar os dados do titular (substituir por valores não identificáveis)
4. Sistema deve retornar status 200 OK com confirmação de anonimização
5. Consulta dos dados do titular deve retornar valores anonimizados

### Cenário de Sucesso - Cripto-shredding
1. Enviar POST para `/lgpd/eliminacao` com estratégia CRYPTO_SHRED
2. Sistema deve gerar chave de criptografia em LgpdSubjectKey
3. Sistema deve criptografar os dados e destruir a chave
4. Dados devem tornar-se irrecuperáveis
5. Sistema deve retornar status 200 OK

### Cenário de Erro - Obrigação Legal de Retenção
1. Tentar eliminar dados de titular com obrigação legal de retenção (ex: nota fiscal)
2. Sistema deve identificar a obrigação legal
3. Sistema deve bloquear os dados em vez de eliminá-los (strategy BLOCK)
4. Sistema deve retornar status 200 OK com aviso sobre bloqueio legal

### Cenário de Erro - Estratégia Inválida
1. Enviar POST com estratégia "EXCLUIR_TUDO" (não é um valor válido)
2. Sistema deve retornar status 400 Bad Request
3. Mensagem de erro deve indicar estratégia inválida

## Validações Esperadas
- [ ] Anonimização substitui dados por valores não identificáveis (RN-LGPD-003.2)
- [ ] Cripto-shredding torna dados irrecuperáveis (RN-LGPD-003.3)
- [ ] Obrigação legal de retenção impede eliminação (RN-LGPD-003.1)
- [ ] Operação de eliminação é registrada em auditoria (RN-LGPD-003.4)
- [ ] Estratégias inválidas são rejeitadas

## Resultado Esperado
Todos os cenários de teste passam com status esperado e dados tratados conforme estratégia.

---
*Este documento segue o padrao AI Unified Process (AIUP).*
