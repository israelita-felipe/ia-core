# TC-LGPD-001 - Registro e Revogação de Consentimento do Titular

## Identificador
TC-LGPD-001

## Título
Registro e Revogação de Consentimento do Titular

## CDU Relacionado
UC-LGPD-001 - Gerenciar Consentimento do Titular

## RN Relacionada
RN-LGPD-001 - Consentimento deve ser livre, informado e inequívoco

## Descrição
Verificar se o sistema permite registrar consentimento do titular com todos os campos obrigatórios e revogá-lo posteriormente.

## Pré-condições
- Módulo ia-core-lgpd-service em execução
- Endpoint de consentimento disponível
- Titular de dados identificado no sistema

## Dados de Teste
- Titular: "João Silva", CPF: "123.456.789-00"
- Propósito: "Marketing e comunicações"
- Categoria de dados: "Dados de identificação"
- Base legal: "Consentimento (Art. 7º, I)"
- Versão dos termos: "v1.0"
- Endereço IP: "192.168.1.100"

## Flogo de Teste

### Cenário de Sucesso - Registro de Consentimento
1. Enviar POST para `/lgpd/consentimentos` com dados do titular e propósito
2. Sistema deve retornar status 201 Created
3. Resposta deve conter ID do consentimento, timestamp e versão
4. Consultar GET `/lgpd/consentimentos/{id}` deve retornar os dados registrados
5. Campo `manifestacao_positiva` deve ser verdadeiro
6. Campo `condicionado` deve ser falso

### Cenário de Sucesso - Revogação de Consentimento
1. Enviar POST para `/lgpd/consentimentos/{id}/revogar`
2. Sistema deve retornar status 200 OK
3. Consultar GET `/lgpd/consentimentos/{id}` deve mostrar status "REVogado"
4. Log de auditoria deve conter registro da revogação com timestamp

### Cenário de Erro - Consentimento Condicionado
1. Enviar POST com campo `condicionado` igual a true
2. Sistema deve retornar status 400 Bad Request
3. Mensagem de erro deve indicar que consentimento condicionado não é válido

### Cenário de Erro - Consentimento sem Informações
1. Enviar POST sem campo `versao_termos`
2. Sistema deve retornar status 400 Bad Request
3. Mensagem de erro deve indicar que a versão dos termos é obrigatória

## Validações Esperadas
- [ ] Consentimento é registrado com todos os campos obrigatórios
- [ ] Consentimento condicionado é rejeitado (RN-LGPD-001.1)
- [ ] Consentimento sem versão de termos é rejeitado (RN-LGPD-001.2)
- [ ] Consentimento sem manifestação positiva é rejeitado (RN-LGPD-001.3)
- [ ] Revogação de consentimento é registrada com timestamp (RN-LGPD-001.4)
- [ ] Log de auditoria captura todas as operações

## Resultado Esperado
Todos os cenários de teste passam com status esperado e mensagens de erro adequadas.

---
*Este documento segue o padrao AI Unified Process (AIUP).*
