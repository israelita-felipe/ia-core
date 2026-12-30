# RN-SIG-003

## Visão Geral
Cada `LogOperation` MUST registrar um envelope JWS (RFC 7515, JSON Serialization) contendo o hash SHA-256 do JSON canônico da entidade auditada, a assinatura ECDSA (ES256) e a chave pública/certificado (`x5c`), junto com `keyId`, `payloadHash` e `sourceIp`.

## Referência
- **CDU**: UC-115 (Emissão de Certificado Digital e Assinatura de LogOperation)
- **Módulo**: ia-core-security-service-model, ia-core-security-service
- **Regra**: SIG-003

## Regra

### SIG-003 - Assinatura digital do JSON da entidade no LogOperation
- **Nome**: Assinatura JWS do hash do JSON canônico da entidade
- **Descrição**: `AbstractLogOperationHandler` serializa `oldValue`/`newValue` com `MASKING_GSON` (LGPD), aplica canonicalização determinística (chaves ordenadas, sem espaços, exclusão de campos voláteis de infraestrutura) e calcula `payloadHash = SHA-256(canonicalJson)`. O payload JWS contém `payloadHash`, `previousHash`, `logOperationId` (quando disponível), `operation`, `entityType`, `timestamp` e `sourceIp`; o cabeçalho protegido declara `alg=ES256`, `kid`, `x5c` (certificado DER em base64) e `certificateHash`. A assinatura é `SHA256withECDSA` sobre `BASE64URL(protected) + "." + BASE64URL(payload)`.
- **Severidade**: ALTA
- **Referência CDU**: UC-115-Certificado-Digital-E-Assinatura-De-LogOperation

## Critérios
- `LogOperation` e `LogOperationDTO` possuem `payload_hash`, `previous_hash`, `signature_jws` (CLOB), `key_id`, `certificate_hash`, `signature_hash` e `source_ip` (fechando o drift DTO ↔ entidade ↔ DDL)
- `CAMPOS` de `LogOperationDTO` inclui os novos campos (ADR-040); `LogOperationMapper`, `LogOperationDetailsDTO` e testes de contrato são atualizados
- A mesma entrada canônica produz sempre o mesmo `payloadHash`, independentemente da ordem de campos do objeto Java
- Assinatura gerada com a chave privada do usuário executor (`userCode`/`keyId`) ou com o certificado institucional em operações sem usuário
- Nenhuma chave privada é gravada em `LogOperation`; apenas `x5c`/chave pública e o hash do certificado

## Padrão de implementação
`LogOperationSignatureService` e `CanonicalJsonWriter` em `ia-core-security-service`, integrados a `AbstractLogOperationHandler.persist`/`persistRead` antes de `LogOperationService.log(dto)`/`logRead(dto)` (sem reintroduzir `AuditContext` no service, conforme RN-LOGOP-REFACTOR-001).

## Referências
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/AbstractLogOperationHandler.java` L79-195
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/log/operation/LogOperationDTO.java` L66-177
- `ia-core-security-model/src/main/java/com/ia/core/security/model/log/operation/LogOperation.java` L58-82
- `ia-core-service-model/src/main/java/com/ia/core/service/util/JsonUtil.java` L41, L324-349
- RFC 7515 (JWS JSON Serialization), ADR-040
- Nível de confiança: 🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service, ia-core-security-service-model, ia-core-security-model |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
