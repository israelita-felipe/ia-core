# TC-LGPD-003 - Eliminação e Anonimização de Dados

## Identificador
TC-LGPD-003

## Título
Eliminação e Anonimização de Dados

## CDU Relacionado
UC-078 - Gerenciar Eliminação e Anonimização de Dados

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

### Cenário de Sucesso - Anonimização com K-Anonimato
1. Enviar POST para `/lgpd/eliminacao` com estratégia ANONYMIZE e técnica k-anonimato
2. Sistema deve aplicar generalização e supressão para atingir k-anonimato (k >= 5)
3. Sistema deve verificar que não há reidentificação possível dos dados anonimizados
4. Sistema deve retornar status 200 OK com confirmação de anonimização e técnica utilizada
5. Privacy Decision Record deve ser gerado com trade-off privacidade vs utilidade

### Cenário de Sucesso - Anonimização com Perturbação
1. Enviar POST para `/lgpd/eliminacao` com estratégia ANONYMIZE e técnica de perturbação
2. Sistema deve aplicar ruído estatístico controlado aos dados numéricos
3. Sistema deve verificar que utilidade estatística é preservada dentro do limite aceitável
4. Sistema deve retornar status 200 OK com confirmação de anonimização

### Cenário de Erro - Estratégia Inválida
1. Enviar POST com estratégia "EXCLUIR_TUDO" (não é um valor válido)
2. Sistema deve retornar status 400 Bad Request
3. Mensagem de erro deve indicar estratégia inválida

### Cenário de Erro - Anonimização Simples Insuficiente
1. Enviar POST para `/lgpd/eliminacao` com estratégia ANONYMIZE sem técnica formal
2. Sistema deve rejeitar a anonimização simplista (apenas remoção de campos)
3. Sistema deve retornar status 400 Bad Request
4. Mensagem de erro deve indicar que técnica formal de anonimização é obrigatória

### Cenário de Sucesso - Privacy Decision Record
1. Executar anonimização com qualquer técnica formal
2. Sistema deve gerar Privacy Decision Record com: estratégia escolhida, tipo de dado, base legal, trade-off privacidade/utilidade
3. Privacy Decision Record deve ser imutável e disponível para auditoria perante ANPD

## Cenário de Teste

**Passos:**
1. Executar a operação descrita.
2. Verificar o resultado.

**Resultado Esperado:**
A operação é executada com sucesso.

## Validações Esperadas
- [ ] Anonimização substitui dados por valores não identificáveis (RN-LGPD-003.2)
- [ ] Anonimização usa técnicas formais (k-anonimato, generalização, perturbação) (RN-LGPD-003.2)
- [ ] Cripto-shredding torna dados irrecuperáveis (RN-LGPD-003.3)
- [ ] Obrigação legal de retenção impede eliminação (RN-LGPD-003.1)
- [ ] Anonimização simplista sem técnica formal é rejeitada (RN-LGPD-003.3)
- [ ] Operação de eliminação é registrada em auditoria com técnica utilizada (RN-LGPD-003.5)
- [ ] Privacy Decision Record é gerado para cada anonimização (RN-LGPD-003.3)
- [ ] Estratégias inválidas são rejeitadas



## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-078** e valida a regra de negócio **RN-LGPD-003**.

## Resultado Esperado
Todos os cenários de teste passam com status esperado e dados tratados conforme estratégia.

---
*Este documento segue o padrao AI Unified Process (AIUP).*


## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

