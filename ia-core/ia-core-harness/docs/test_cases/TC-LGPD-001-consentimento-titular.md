# TC-LGPD-001 - Registro e Revogação de Consentimento do Titular

## Identificador
TC-LGPD-001

## Título
Registro e Revogação de Consentimento do Titular

## CDU Relacionado
UC-076 - Gerenciar Consentimento do Titular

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

### Cenário de Sucesso - Consentimento conforme ISO/IEC TS 27560:2023
1. Enviar POST para `/lgpd/consentimentos` com todos os campos do padrão ISO/IEC TS 27560:2023 (dataSubject, dataController, applicableLaw, legalBasis, process, purpose, personalData, consentStatus, indicationMethod, indicationAtTime)
2. Sistema deve retornar status 201 Created
3. Resposta deve conter todos os campos obrigatórios do padrão
4. Campo `consentStatus` deve ser "CONSENTIDO"
5. Campo `indicationMethod` deve estar preenchido
6. Campo `indicationAtTime` deve conter timestamp da manifestação

### Cenário de Sucesso - Revogação com Propagação a Terceiros
1. Enviar POST para `/lgpd/consentimentos/{id}/revogar`
2. Sistema deve retornar status 200 OK
3. Sistema deve disparar RevocationPropagationService para notificar terceiros
4. Cada terceiro notificado deve ter registro em RevocationPropagationService com status
5. Consultar GET `/lgpd/consentimentos/{id}` deve mostrar status "REVogado"
6. Log de auditoria deve conter registro da revogação com timestamp e indicação de terceiros notificados

### Cenário de Sucesso - Falha na Propagação não Impede Revogação
1. Enviar POST para `/lgpd/consentimentos/{id}/revogar` com terceiro inacessível
2. Sistema deve retornar status 200 OK (revogação local efetivada)
3. Falha na propagação deve ser registrada para retry posterior
4. DPO deve ser alertado sobre falha de propagação
5. Consentimento deve estar como REVOGADO mesmo com falha na propagação

### Cenário de Erro - Consentimento sem Campos ISO 27560
1. Enviar POST sem campo `legalBasis`
2. Sistema deve retornar status 400 Bad Request
3. Mensagem de erro deve indicar que a base legal é obrigatória conforme ISO/IEC TS 27560:2023

### Cenário de Erro - Consentimento sem Indicação de Manifestação
1. Enviar POST sem campo `indicationMethod`
2. Sistema deve retornar status 400 Bad Request
3. Mensagem de erro deve indicar que o método de indicação é obrigatório



## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-076** e valida a regra de negócio **RN-LGPD-001**.

## Resultado Esperado
Todos os cenários de teste passam com status esperado, mensagens de erro adequadas e conformidade com ISO/IEC TS 27560:2023, incluindo:
- Consentimento registrado com campos ISO/IEC TS 27560:2023
- Revogação propagada a terceiros/processadores
- Falha na propagação não impede revogação local
- Log de auditoria captura todas as operações

---
*Este documento segue o padrao AI Unified Process (AIUP).*


## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

## Cenário de Teste

**Passos:**
1. Executar a operação descrita.
2. Verificar o resultado.

**Resultado Esperado:**
A operação é executada com sucesso.
