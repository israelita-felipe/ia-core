# TC-SIG-002

## Identificador
TC-SIG-002

## Título
Armazenamento criptografado do certificado e fail-closed

## CDU Relacionado
UC-115 - Emissão de Certificado Digital e Assinatura de LogOperation

## RN Relacionada
RN-SIG-002 - Armazenamento criptografado; RN-SIG-001; RN-SIG-003; RN-SIG-004; RN-SIG-005

## Descrição
Verificar que certificado e chave privada são persistidos cifrados em AES-256-GCM com IV aleatório e AAD, que a ausência de chave mestra falha (fail-closed) e que nenhum segredo vaza em DTO/REST/auditoria.

## Pré-condições
- `AesGcmEncryptionService` exposto como bean Spring sem fallback AES-CBC de IV fixo
- Chave mestra externa configurada para os cenários válidos

## Dados de Teste
- `userId` A e `userId` B com ciphertexts gerados sob a mesma chave mestra
- `IA_SECURITY_CREDENTIAL_ENCRYPTION_KEY` ausente para cenário fail-closed

## Cenários de Teste

### Cenário de Sucesso - Cifragem com AAD por usuário
**Dado** certificado + chave privada de dois usuários distintos
**Quando** ambos são persistidos e depois lidos
**Então** o ciphertext usa prefixo versionado `enc:v1:` e IV aleatório por gravação
**E** a troca do ciphertext de um usuário para outro falha na decifragem por AAD

### Cenário de Sucesso - Nenhum vazamento em DTO/JSON
**Dado** um usuário cadastrado com credencial cifrada
**Quando** `UserDTO`, resposta REST e JSON de auditoria são inspecionados
**Então** nenhuma chave privada, PEM ou `encryptedCredential` aparece em qualquer saída

### Cenário de Exceção - Chave mestra ausente
**Dado** ausência da chave mestra de credenciais em produção
**Quando** o serviço tenta cifrar ou decifrar
**Então** exceção fail-closed é lançada e nada é gravado em claro

## Validações Esperadas
- [ ] AES-256-GCM com IV aleatório, tag 128 bits e AAD `userId`/`keyId` (RN-SIG-002)
- [ ] Fail-closed sem default de desenvolvimento nem reuso de `JWT_SECRET` (RN-SIG-002)
- [ ] `UserDTO.copyObject()` limpa campos de credencial (RN-SIG-002)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-115** e valida **RN-SIG-002**, **RN-SIG-001**, **RN-SIG-003**, **RN-SIG-004** e **RN-SIG-005**.

## Nível de confiança
🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service, ia-core-security-service-model |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
