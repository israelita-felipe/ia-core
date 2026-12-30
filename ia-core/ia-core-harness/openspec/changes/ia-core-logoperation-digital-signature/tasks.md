# Tasks: Certificado digital autoassinado e assinatura de LogOperation

Tasks atômicas ordenadas por dependência. Cada task declara suas pré-condições em `Depende de:`; executar em ordem de fase, respeitando os gates. Somente planejamento: nenhuma task de código é executada nesta change.

## Fase 0 — Governança e decisões (bloqueante)

- [ ] T-001 Confirmar artefatos AIUP aprovados (UC-115 / RN-SIG-001..005 / TC-SIG-001..005) e registrar classificação HARD de blast radius com aprovação humana em `state.json.change_tracking.ia-core-logoperation-digital-signature.blast_radius_gates` [UC-115] [RN-SIG-001] [TC-SIG-001] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-001.md docs/test_cases/TC-SIG-001.md [P0]
  - Depende de: nenhuma
  - Critério: `python3 scripts/validate_change_readiness.py ia-core-logoperation-digital-signature` sem falhas
- [ ] T-002 Aprovar dependência `org.bouncycastle:bcpkix-jdk18on` no `pom.xml` de `ia-core-security-service` e provisionar segredo externo de chave mestra e certificado institucional (sem default de desenvolvimento, distinto de `JWT_SECRET`) [UC-115] [RN-SIG-002] [TC-SIG-002] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-002.md docs/test_cases/TC-SIG-002.md [P0]
  - Depende de: T-001
  - Critério: dependência aprovada; configuração fail-closed documentada em `application-security-service.yml`

## Fase 1 — Modelo de dados, DTOs e migrations

- [ ] T-010 Criar migrations Flyway HSQLDB adicionando colunas de credencial em `SECURITY.SEC_USER` (`key_id`, `certificate_hash`, `certificate_expires_at`, `encrypted_credential`, `certificate_revoked_at`) e de assinatura em `SECURITY.SEC_LOG_OPERATION` (`source_ip`, `payload_hash`, `previous_hash`, `signature_jws`, `signature_hash`, `key_id`, `certificate_hash`) [UC-115] [RN-SIG-003] [TC-SIG-003] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-003.md docs/test_cases/TC-SIG-003.md [P0]
  - Depende de: T-002
- [ ] T-011 Criar migrations equivalentes na raiz `db/migration/` (sintaxe PostgreSQL) mantendo paridade com a raiz `db/migrations/hsqldb/` [UC-115] [RN-SIG-003] [TC-SIG-003] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-003.md docs/test_cases/TC-SIG-003.md [P0]
  - Depende de: T-010
- [ ] T-012 Atualizar entidade `User`, `UserDTO` (`@LgpdLegalBasis`, `@LgpdPersonalData(storage = ENCRYPTED, mask = FULL)`, `CAMPOS`, `copyObject()` limpando credencial) e `UserMapper` [UC-115] [RN-SIG-005] [TC-SIG-005] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-005.md docs/test_cases/TC-SIG-005.md [P0]
  - Depende de: T-010
- [ ] T-013 Atualizar entidade `LogOperation`, `LogOperationDTO` (`CAMPOS` com campos de assinatura e `source_ip`), `LogOperationMapper`, `LogOperationDetailsDTO` e `LogOperationSearchRequestDTO` [UC-115] [RN-SIG-003] [TC-SIG-003] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-003.md docs/test_cases/TC-SIG-003.md [P0]
  - Depende de: T-010
- [ ] T-014 Atualizar `SecurityBeanContractTest`, `SecurityDtoContractTest` e fixtures para os novos campos de `User`/`UserDTO`/`LogOperation`/`LogOperationDTO` [UC-115] [RN-SIG-001] [TC-SIG-001] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-001.md docs/test_cases/TC-SIG-001.md [P0]
  - Depende de: T-012, T-013

**Gate 1:** `mvn test-compile` dos módulos de modelo/service-model; contratos de bean/DTO atualizados sem drift DTO ↔ entidade ↔ DDL.

## Fase 2 — Infraestrutura criptográfica

- [ ] T-020 Expor `AesGcmEncryptionService` como bean Spring, remover o fallback legado `AES/CBC/PKCS5Padding` com IV fixo para credenciais e garantir fail-closed sem chave mestra [UC-115] [RN-SIG-002] [TC-SIG-002] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-002.md docs/test_cases/TC-SIG-002.md [P1]
  - Depende de: T-002
- [ ] T-021 Criar `CredentialEncryptionService` (AES-256-GCM, IV aleatório 12B, AAD `userId|keyId`, prefixo `enc:v1:`, suporte a rotação de chave mestra) [UC-115] [RN-SIG-002] [TC-SIG-002] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-002.md docs/test_cases/TC-SIG-002.md [P1]
  - Depende de: T-020
- [ ] T-022 Criar `UserCertificateService` (EC P-256 `secp256r1`, X.509 autoassinado via BouncyCastle, `CN=userCode`, TSID/serial, validade, rotação/revogação e certificado institucional `kid=institution`) [UC-115] [RN-SIG-001] [TC-SIG-001] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-001.md docs/test_cases/TC-SIG-001.md [P1]
  - Depende de: T-002, T-021
- [ ] T-023 Testes unitários de `CredentialEncryptionService` e `UserCertificateService` (determinismo de decifragem, AAD por usuário, fail-closed, rotação, validade do certificado) [UC-115] [RN-SIG-002] [TC-SIG-002] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-002.md docs/test_cases/TC-SIG-002.md [P1]
  - Depende de: T-021, T-022

**Gate 2:** Nenhuma chave privada em claro; emissão e cifragem validadas por testes fail-closed.

## Fase 3 — Cadastro de usuário e LGPD

- [ ] T-030 Integrar emissão de certificado e cifragem no fluxo de criação de usuário (`UserService`/`SaveSecuredBaseService`), incluindo `CoreJwtAuthenticationService.createFirstUser()` com `UserPasswordEncoder.encode()` [UC-115] [RN-SIG-001] [TC-SIG-001] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-001.md docs/test_cases/TC-SIG-001.md [P2]
  - Depende de: T-014, T-023
- [ ] T-031 Ajustar `UserServiceConfig`, `UserFormViewModel`, `UserFormView` e `UserTranslator` para exibir apenas status/validade do certificado, sem expor chave privada [UC-115] [RN-SIG-002] [TC-SIG-002] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-002.md docs/test_cases/TC-SIG-002.md [P2]
  - Depende de: T-030
- [ ] T-032 Efetivar `storage = ENCRYPTED` e `mask = FULL` no pipeline de máscara LGPD, excluir credencial do JSON auditado e integrar revogação/eliminação de chave privada em `LgpdErasureService` preservando a cadeia histórica [UC-115] [RN-SIG-005] [TC-SIG-005] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-005.md docs/test_cases/TC-SIG-005.md [P2]
  - Depende de: T-012, T-022
- [ ] T-033 Testes de integração de cadastro, bootstrap do primeiro usuário, nenhum vazamento em DTO/REST/`oldValue`/`newValue` e eliminação LGPD com cadeia verificável [UC-115] [RN-SIG-005] [TC-SIG-005] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-005.md docs/test_cases/TC-SIG-005.md [P2]
  - Depende de: T-030, T-031, T-032

**Gate 3:** Cadastro emite certificado; segredos nunca entram no JSON auditado; eliminação LGPD preserva integridade histórica.

## Fase 4 — Assinatura JWS, cadeia e verificação

- [ ] T-040 Criar `CanonicalJsonWriter` determinístico (chaves ordenadas, timestamps normalizados, exclusão de segredos e campos de infraestrutura) [UC-115] [RN-SIG-003] [TC-SIG-003] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-003.md docs/test_cases/TC-SIG-003.md [P2]
  - Depende de: T-032
- [ ] T-041 Criar `LogOperationSignatureService` gerando envelope JWS JSON Serialization (`ES256`, `x5c`, `kid`, `certificateHash`, `payloadHash`, `previousHash`, `sourceIp`) e `signatureHash` com fallback institucional [UC-115] [RN-SIG-003] [TC-SIG-003] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-003.md docs/test_cases/TC-SIG-003.md [P2]
  - Depende de: T-022, T-040
- [ ] T-042 Integrar assinatura em `AbstractLogOperationHandler.persist`/`persistRead` antes de `LogOperationService.log(dto)`/`logRead(dto)`, sem reintroduzir `AuditContext` no service [UC-115] [RN-SIG-003] [TC-SIG-003] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-003.md docs/test_cases/TC-SIG-003.md [P2]
  - Depende de: T-013, T-041
- [ ] T-043 Configurar guarda anti-recursão para persistência/verificação de `LogOperation` e tipos de infraestrutura de auditoria na `AuditHandlerChain` [UC-115] [RN-SIG-005] [TC-SIG-005] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-005.md docs/test_cases/TC-SIG-005.md [P2]
  - Depende de: T-042
- [ ] T-044 Criar `LogOperationVerificationService` e `LogOperationVerificationResult`: validar continuidade de `previousHash` (âncora `genesisHash`), assinatura ES256, `certificateHash` registrado para `kid` e `payloadHash` canônico [UC-115] [RN-SIG-004] [TC-SIG-004] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-004.md docs/test_cases/TC-SIG-004.md [P2]
  - Depende de: T-041, T-043
- [ ] T-045 Testes unitários e de integração de determinismo, assinatura CREATE/UPDATE/DELETE/READ, fallback institucional, cadeia íntegra e detecção de adulteração/substituição/remoção [UC-115] [RN-SIG-004] [TC-SIG-004] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-004.md docs/test_cases/TC-SIG-004.md [P2]
  - Depende de: T-033, T-044

**Gate 4:** Todo `LogOperation` assinado e verificável; adulteração detectada com `logOperationId` e posição na cadeia.

## Fase 5 — Validação final e sincronização

- [ ] T-050 Executar `mvn test -pl ia-core-security-model,ia-core-security-service-model,ia-core-security-service,ia-core-security-view` e gates `validate_i18n_keys.py`, `validate_tokens.py`, `lint_logical_css.py` [UC-115] [RN-SIG-005] [TC-SIG-005] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-005.md docs/test_cases/TC-SIG-005.md [P2]
  - Depende de: T-045
- [ ] T-051 Revisar diff contra UC-115/RN-SIG-001..005/TC-SIG-001..005 e ADR-106, e sincronizar `state.json.change_tracking` com evidências [UC-115] [RN-SIG-001] [TC-SIG-001] docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md docs/business-rules/RN-SIG-001.md docs/test_cases/TC-SIG-001.md [P2]
  - Depende de: T-050

## Grafo de dependências

```mermaid
flowchart TD
  T001 --> T002
  T002 --> T010 & T020 & T022
  T010 --> T011
  T010 --> T012 & T013
  T012 & T013 --> T014
  T020 --> T021 --> T022 & T023
  T022 --> T023
  T014 & T023 --> T030 --> T031
  T012 & T022 --> T032
  T030 & T031 & T032 --> T033
  T032 --> T040 --> T041
  T022 & T040 --> T041
  T013 & T041 --> T042 --> T043
  T041 & T043 --> T044
  T033 & T044 --> T045 --> T050 --> T051
```

## Referências AIUP

- CDU: `docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md`
- RN: `docs/business-rules/RN-SIG-001.md`, `RN-SIG-002.md`, `RN-SIG-003.md`, `RN-SIG-004.md`, `RN-SIG-005.md`
- TC: `docs/test_cases/TC-SIG-001.md`, `TC-SIG-002.md`, `TC-SIG-003.md`, `TC-SIG-004.md`, `TC-SIG-005.md`
- ADR: `docs/architecture/decisions/ADR-106-...` (decisão de assinatura digital e armazenamento cifrado de certificados)

## Critérios de Aceite

- Cadastro de usuário emite certificado X.509 autoassinado EC P-256 e o armazena cifrado em AES-256-GCM fail-closed.
- Todo `LogOperation` contém JWS ES256 com hash do JSON canônico, `previousHash`, `x5c`/chave pública e `sourceIp`.
- Verificação detecta alteração, remoção, reordenação ou substituição de certificado.
- Nenhuma chave privada ou credencial aparece em DTO, REST, view ou `oldValue`/`newValue`; LGPD observada na eliminação e na base legal.


## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `DigitalSignature`: 0 arquivo(s) encontrado(s) (não encontrado)
- `LogOperation`: 562 arquivo(s) encontrado(s) — ex.: ia-core-security-service-model/target/classes/com/ia/core/security/service/model/lgpd/LgpdAuditAccessDTO.class
