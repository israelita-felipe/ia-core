# RN-SIG-002

## Visão Geral
O certificado digital e a chave privada do usuário MUST ser armazenados criptografados na entidade `User`, com chave mestra externa, fail-closed e sem exposição em DTO/REST/view/auditoria.

## Referência
- **CDU**: UC-115 (Emissão de Certificado Digital e Assinatura de LogOperation)
- **Módulo**: ia-core-security-model, ia-core-security-service
- **Regra**: SIG-002

## Regra

### SIG-002 - Armazenamento criptografado do certificado
- **Nome**: Armazenamento criptografado do certificado e chave privada
- **Descrição**: O par (certificado X.509 + chave privada PKCS#8) é serializado e cifrado com AES-256-GCM, IV aleatório de 12 bytes por operação, tag de 128 bits e AAD vinculado a `userId` e `keyId` (impede troca de ciphertext entre usuários). O ciphertext é versionado (`enc:v1:<base64>`) para rotação; a chave mestra de 256 bits é lida de segredo externo (`IA_SECURITY_CREDENTIAL_ENCRYPTION_KEY` ou `USER_ENCRYPTION_KEY` gerenciado), nunca de default de desenvolvimento nem do `JWT_SECRET`.
- **Severidade**: ALTA
- **Referência CDU**: UC-115-Certificado-Digital-E-Assinatura-De-LogOperation

## Critérios
- Nenhuma chave privada, PEM ou ciphertext é exposta em `UserDTO`, `UserClient`, `UserFormView`, resposta REST ou `oldValue`/`newValue` de `LogOperation`
- Ausência da chave mestra em produção causa falha explícita (fail-closed); **proibido** o padrão fail-open de `ApiKeyEncryptionConverter`
- Reutilizar `AesGcmEncryptionService` como bean Spring (fail-closed) e **remover** o fallback legado `AES/CBC/PKCS5Padding` com IV fixo para credenciais
- `UserDTO.copyObject()` limpa `keyId`, `certificateHash`, `certificateExpiresAt` e `encryptedCredential` ao clonar para novo registro
- Rotação de chave mestra suporta re-cifragem de credenciais existentes sem perda do material de assinatura

## Padrão de implementação
`@Convert` / serviço de criptografia de credenciais em `ia-core-security-service` sobre `AesGcmEncryptionService` (exposto como bean), com AAD e prefixo de versão; mapeador `UserMapper` ignora campos criptografados no DTO.

## Referências
- `ia-core-security-service/src/main/java/com/ia/core/security/service/crypto/AesGcmEncryptionService.java` L31-207
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/utils/CryptUtils.java` L274-365
- `ia-core-llm-model/src/main/java/com/ia/core/llm/model/agente/ApiKeyEncryptionConverter.java` L31-100 (padrão fail-open **a não replicar**)
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/user/UserDTO.java` L105-127
- Nível de confiança: 🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-model, ia-core-security-service-model, ia-core-security-service |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
