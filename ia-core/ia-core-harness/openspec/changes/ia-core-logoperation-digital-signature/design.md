# Design: Certificado digital autoassinado e assinatura de LogOperation

## Visão Geral

A trilha técnica (`LogOperation`) passa a ser **tamper-evident**: cada registro é assinado com a chave privada do certificado autoassinado do usuário executor (ou do certificado institucional quando não há usuário) e encadeado ao registro anterior por `previousHash`. O certificado e a chave privada ficam cifrados na entidade `User`, nunca em DTO/REST/JSON de auditoria.

## Baseline observado (Gate 1 — Reversa)

| Área | Evidência |
|------|-----------|
| `User` / `SEC_USER` | `ia-core-security-model/.../user/User.java` L37-89; migration `ia-core-security-service/src/main/resources/db/migrations/hsqldb/VSEC20250112040000__create_user_table.sql` L6-25 — sem campos de credencial/certificado |
| `UserDTO` | `ia-core-security-service-model/.../user/UserDTO.java` L52-77 (`@LgpdPersonalData` com `mask = NONE`, sem `@LgpdLegalBasis`), `CAMPOS` L165-177, `copyObject()` L105-127 usa `toBuilder()` |
| Criação de usuário | `UserService.java` L30-32 (sem override de `save`), `SaveSecuredBaseService.performSave()` L139-191 (auditoria na mesma transação), `CoreJwtAuthenticationService.createFirstUser()` L141-186 (grava senha sem encode — ponto de fuga a corrigir) |
| `LogOperation` | `ia-core-security-model/.../log/operation/LogOperation.java` L58-82; DTO `LogOperationDTO.java` L66-177; migration `VSEC20250112120000__create_log_operation_table.sql` L6-22 — **sem `source_ip`** (drift DTO ↔ entidade ↔ DDL) |
| Assinatura/serialização | `AbstractLogOperationHandler.java` L44-195 (`MASKING_GSON`, `toJson` L154-159, `persist`/`persistRead` L126-142), `LgpdMaskingTypeAdapterFactory.java` L55-85 (só mascara `mask != NONE`), `JsonUtil.java` L41, L324-349 |
| Criptografia existente | `AesGcmEncryptionService.java` L31-207 (AES-256-GCM, IV 12B, `USER_ENCRYPTION_KEY`, fallback AES-CBC IV fixo L190-200; **não é bean Spring**); `CryptUtils.java` L274-365; `ApiKeyEncryptionConverter.java` L31-100 (fail-open — **padrão proibido aqui**); JJWT 0.13.0, sem BouncyCastle |
| Contratos/tests | `SecurityBeanContractTest`, `SecurityDtoContractTest`, `SecurityTestSupport` (listas de campos com `containsAll`) |

## Modelo de Dados e Migrations

**`SECURITY.SEC_USER`** (migration `db/migrations/hsqldb/VSEC...__add_user_certificate.sql`, e equivalente em `db/migration/` para PostgreSQL, respeitando as duas raízes Flyway):

| Coluna | Tipo | Regra |
|--------|------|-------|
| `key_id` | VARCHAR(64) NULL/UNIQUE | Identificador do certificado ativo (TSID/ADR-015) |
| `certificate_hash` | CHAR(64) | SHA-256 do DER do certificado X.509 |
| `certificate_expires_at` | TIMESTAMP | Validade do certificado |
| `encrypted_credential` | CLOB/VARCHAR | `enc:v1:<base64(IV ‖ ciphertext ‖ tag)>` (certificado + PKCS#8) |
| `certificate_revoked_at` | TIMESTAMP NULL | Revogação LGPD/rotação |

**`SECURITY.SEC_LOG_OPERATION`** (migration `VSEC...__add_log_operation_signature.sql`):

| Coluna | Tipo | Regra |
|--------|------|-------|
| `source_ip` | VARCHAR(45) | Fecha o drift com `LogOperationDTO.sourceIp` L114 |
| `payload_hash` | CHAR(64) | SHA-256 do JSON canônico de `oldValue`/`newValue` + operação |
| `previous_hash` | CHAR(64) | `signatureHash` do registro anterior ou `genesisHash` |
| `signature_jws` | CLOB | Envelope JWS JSON Serialization (RFC 7515 §7.2.2) |
| `signature_hash` | CHAR(64) | SHA-256 do `signature_jws` (encadeamento) |
| `key_id` | VARCHAR(64) | `kid` do signatário (usuário ou `institution`) |
| `certificate_hash` | CHAR(64) | SHA-256 do `x5c` usado no momento da assinatura |

Atualizar `User`, `LogOperation`, `UserDTO`, `LogOperationDTO`, `CAMPOS` (ADR-040), `UserMapper`, `LogOperationMapper`, `LogOperationDetailsDTO`, `LogOperationSearchRequestDTO` e testes de contrato.

## Criptografia e Assinatura

- **Geração**: `KeyPairGenerator.getInstance("EC")` com `ECGenParameterSpec("secp256r1")`; certificado X.509 autoassinado com `CN=<userCode>`, `serial` derivado de TSID, validade configurável. Geração X.509 requer `org.bouncycastle:bcpkix-jdk18on` (dependência a aprovar antes da implementação; evita `--add-exports` de `sun.security.x509`).
- **Cifragem em repouso**: `AesGcmEncryptionService` exposto como bean Spring, **sem fallback AES-CBC/IV fixo** para credenciais; AES-256-GCM com IV aleatório de 12 bytes, tag 128 bits, AAD = `UTF8(userId + "|" + keyId)`, prefixo `enc:v1:`. Chave mestra de 256 bits em `IA_SECURITY_CREDENTIAL_ENCRYPTION_KEY` (ou `USER_ENCRYPTION_KEY` gerenciado), **distinta de `JWT_SECRET`**, fail-closed se ausente. Rotação de chave mestra re-cifra `enc:vN:` sem perder o material.
- **Assinatura**: `SHA256withECDSA` (JWS `alg = ES256`). Envelope JSON Serialization:
  - `protected`: `{"alg":"ES256","kid":"<keyId>","x5c":["<base64 DER>"],"certificateHash":"<sha256>","typ":"logoperation+jws"}`
  - `payload`: JSON com `payloadHash`, `previousHash`, `operation`, `entityType`, `dateTimeOperation`, `sourceIp`, `userCode`/`keyId`
  - `signature`: Base64URL da assinatura sobre `BASE64URL(protected) + "." + BASE64URL(payload)`
- **Canonicalização**: `CanonicalJsonWriter` sobre o JSON já mascarado (`MASKING_GSON`), com chaves ordenadas recursivamente, separadores sem espaços, normalização de timestamps ISO-8601 e **exclusão explícita** de `encryptedCredential`, chave privada, `password`, campos de infraestrutura/versão e assinaturas anteriores. Garante determinismo e minimização LGPD (não apenas `mask = FULL`).
- **Fallback institucional**: certificado EC P-256 provisionado uma vez como segredo de infraestrutura (`kid = institution`), sem vincular-se a pessoa natural, usado quando `AuditContext` não possui `userCode`/`keyId`.

## Cadeia, Verificação e Modelo de Ameaça

`previousHash(N) = signatureHash(N-1)` na ordenação por `id` (TSID), com `genesisHash` configurado para o primeiro registro. `LogOperationVerificationService` (somente leitura, não gera `LogOperation`) valida: continuidade da cadeia, assinatura ES256 contra `x5c`, `certificateHash` do `x5c` contra o `certificateHash` registrado para `keyId` no momento da assinatura (impede substituição do certificado autoassinado) e `payloadHash` contra o JSON canônico reconstruído.

**Limite de segurança (registrar no ADR-106):** certificados autoassinados com chave privada cifrada no mesmo banco garantem detecção de adulteração da trilha (inclusive por acesso direto ao banco sem a chave mestra), mas **não fornecem não-repudiação nem proteção contra comprometimento simultâneo de banco + chave mestra**. Mitigações: segredo externo/KMS, `genesisHash` e âncora/exportação append-only fora do banco, rotação e revogação de certificados.

## LGPD e Anti-Recursão

- `UserDTO`: `@LgpdLegalBasis` explícito e `@LgpdPersonalData(storage = ENCRYPTED, mask = MaskType.FULL)` no campo de credencial; efetivar `storage = ENCRYPTED` no pipeline de máscara e remover credenciais do JSON auditado.
- `UserDTO.copyObject()` limpa `keyId`, `certificateHash`, `certificateExpiresAt` e `encryptedCredential`.
- Eliminação (`LgpdErasureService`): remove a chave privada cifrada e marca `certificate_revoked_at`, preservando `x5c`/chave pública nos `LogOperation` para verificação histórica e mantendo correlação `logOperationId` (Art. 37 / RN-AUDIT-001).
- Excluir tipos de infraestrutura de auditoria/verificação da cadeia de handlers (padrão de `LgpdReadAuditProperties.excluded-types` e `ReadAuditScope`) para impedir recursão e vazamento de assinaturas.
- Corrigir `CoreJwtAuthenticationService.createFirstUser()` para usar `UserPasswordEncoder.encode()` e o mesmo serviço de emissão de certificado.

## Referências e Impacto

- ADR-015 (TSID), ADR-040 (`CAMPOS`), ADR-043 (ES256), ADR-014 (Javadoc), ADR-018/019 (Business Rule Chain / Service Validator), ADR-106 (esta decisão)
- RFC 7515 (JWS), RFC 5280 (X.509), LGPD Art. 7º, 10º, 11º, 18º e 37º
- **Blast radius**: HARD — altera entidades JPA e DTOs públicos, adiciona colunas e exige dependência nova; registrar `blast_radius_gates` e aprovação humana em `state.json.change_tracking.ia-core-logoperation-digital-signature` antes da implementação.
