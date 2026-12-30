# TC-SIG-003

## Identificador
TC-SIG-003

## Título
Assinatura JWS e hash canônico no LogOperation

## CDU Relacionado
UC-115 - Emissão de Certificado Digital e Assinatura de LogOperation

## RN Relacionada
RN-SIG-003 - Assinatura JWS do hash canônico; RN-SIG-001; RN-SIG-002; RN-SIG-004; RN-SIG-005

## Descrição
Verificar que cada `LogOperation` de CREATE/UPDATE/DELETE/READ registra envelope JWS com `alg=ES256`, `kid`, `x5c`, `payloadHash` determinístico, `previousHash` e `sourceIp`, assinado com a chave do usuário executor ou do certificado institucional.

## Pré-condições
- Usuário com certificado emitido e `AuditHandlerChain` registrada
- Colunas de assinatura presentes em `SECURITY.SEC_LOG_OPERATION`

## Dados de Teste
- `LogOperationDTO` de CREATE/UPDATE/DELETE/READ com `oldValue`/`newValue` e `sourceIp = "192.0.2.10"`
- Mesmo DTO com ordem de campos distinta (para determinismo do hash)
- Operação de sistema sem usuário (`userCode = null`)

## Cenários de Teste

### Cenário de Sucesso - Assinatura ES256 do hash canônico
**Dado** um `AuditContext` de UPDATE com usuário autenticado
**Quando** `AbstractLogOperationHandler` persiste o `LogOperation`
**Então** o registro contém `payloadHash`, `signature_jws` (JWS JSON Serialization), `keyId`, `certificateHash` e `sourceIp`
**E** `alg=ES256` e `x5c` correspondem ao certificado do usuário

### Cenário de Sucesso - Determinismo do JSON canônico
**Dado** dois objetos com os mesmos valores em ordens de campos diferentes
**Quando** o canonicalizador e o cálculo de `payloadHash` são executados
**Então** ambos produzem exatamente o mesmo `payloadHash`

### Cenário de Sucesso - Fallback institucional
**Dado** uma operação sem usuário autenticado
**Quando** o `LogOperation` é gravado
**Então** o JWS usa `kid = institution` e o certificado institucional, sem vincular-se a pessoa natural

## Validações Esperadas
- [ ] Envelope JWS (RFC 7515) com `ES256`, `x5c`, `kid`, `payloadHash` e `previousHash` (RN-SIG-003)
- [ ] `sourceIp` persistido na entidade e no DTO, fechando o drift atual (RN-SIG-003)
- [ ] `CAMPOS` e `LogOperationMapper` atualizados (RN-SIG-003)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-115** e valida **RN-SIG-003**, **RN-SIG-001**, **RN-SIG-002**, **RN-SIG-004** e **RN-SIG-005**.

## Nível de confiança
🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service, ia-core-security-service-model |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
