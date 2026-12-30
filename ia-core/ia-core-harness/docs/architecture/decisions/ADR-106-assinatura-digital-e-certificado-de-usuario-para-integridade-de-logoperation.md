---
adr: ADR-106
title: "ADR-106: Certificado Digital Autoassinado EC P-256 e Assinatura JWS Encadeada de LogOperation"
status: Proposed
deciders: Israel Felipe de Lima Araújo Silva
data: 2026-12-28
tags:
  - adr
  - decisao-arquitetural
  - security
  - cryptography
  - lgpd
  - audit
---

# ADR-106: Certificado Digital Autoassinado EC P-256 e Assinatura JWS Encadeada de LogOperation

## Status
Proposed — decisão proposta na change `ia-core-logoperation-digital-signature` (UC-115 / RN-SIG-001..005).

## Contexto e Problema
`SECURITY.SEC_LOG_OPERATION` armazena `old_value`/`new_value` em CLOB sem integridade criptográfica: qualquer atualização direta no banco altera a trilha de auditoria sem detecção. Além disso, `LogOperationDTO.sourceIp` não existe na entidade nem no DDL, e `User`/`UserDTO` não possuem credencial assinável; `UserDTO` declara `@LgpdPersonalData` com `mask = NONE`, o que gravaria segredos em claro caso um certificado ou chave privada fossem adicionados sem controle.

A aplicação já possui `AesGcmEncryptionService` (AES-256-GCM com `USER_ENCRYPTION_KEY`, fallback legado AES-CBC/IV fixo, sem bean Spring) e JJWT 0.13.0 com HS256 simétrico (ADR-043), mas nenhuma infraestrutura de X.509, assinatura assimétrica ou cifragem de credenciais em repouso para usuários.

## Drivers de Decisão
- Detectar alteração, remoção, reordenação ou substituição de qualquer registro `LogOperation` (tamper-evidence).
- Vincular cada assinatura ao usuário executor, com fallback para operações sem usuário autenticado.
- Proteger certificado e chave privada em repouso com criptografia forte e fail-closed.
- Observar integralmente a LGPD: base legal, minimização, mascaramento/exclusão de segredos, eliminação do titular e correlação Art. 37 (`logOperationId`).
- Preservar a separação entre `LogOperationService` (persistência de DTO) e handlers (construção a partir de `AuditContext`), conforme RN-LOGOP-REFACTOR-001.
- Evitar dependências desnecessárias e segredos com defaults de desenvolvimento.

## Opções Consideradas
| Opção | Prós | Contras |
|---|---|---|
| HMAC-SHA256 com segredo único da aplicação | Simples, sem PKI | Não vincula assinatura ao usuário; não permite rotação por usuário nem revogação individual; comprometimento do segredo permite forjar toda a trilha |
| RSA-2048 autoassinado + envelope JSON próprio | Amplo suporte | Chaves e assinaturas maiores; formato proprietário sem interoperabilidade |
| **EC P-256 autoassinado + JWS (RFC 7515) + cadeia `previousHash`** (escolhida) | Chaves/assinaturas compactas, `ES256` padrão, interoperável, rotação/revogação por `keyId`, cadeia detecta remoção/reordenação | Requer geração X.509 via BouncyCastle (`bcpkix-jdk18on`); autoassinado não dá não-repudiação nem protege contra comprometimento de banco + chave mestra |
| PKI externa / HSM / KMS com CA raiz | Não-repudiação e âncora de confiança externa | Custo e infraestrutura adicionais; incompatível com geração autoassinada pelo sistema neste estágio |

## Decisão
1. **Emissão**: no cadastro de usuário (incluindo `createFirstUser`), gerar par EC P-256 (`secp256r1`) e certificado X.509 autoassinado (`CN=<userCode>`, serial TSID, validade configurável), com `keyId` e `certificateHash` (SHA-256 do DER) persistidos em `SEC_USER`. Certificado institucional (`kid = institution`) para operações sem usuário.
2. **Armazenamento**: cifrar certificado + chave privada PKCS#8 em AES-256-GCM (IV 12B aleatório, tag 128 bits, AAD `userId|keyId`, prefixo `enc:v1:`) usando chave mestra externa distinta de `JWT_SECRET`, em modo **fail-closed**; expor `AesGcmEncryptionService` como bean e remover o fallback AES-CBC/IV fixo para credenciais.
3. **Assinatura**: cada `LogOperation` registra envelope JWS JSON Serialization (`ES256`) com hash SHA-256 do JSON canônico da entidade (já mascarado e sem segredos), `previousHash`, `x5c`, `kid`, `certificateHash`, `payloadHash`, `signatureHash` e `sourceIp`.
4. **Cadeia e verificação**: `previousHash(N) = signatureHash(N-1)` ordenado por TSID, com âncora `genesisHash`; verificação valida cadeia, assinatura ES256, `certificateHash` registrado para `kid` e `payloadHash` canônico, sem gerar novos `LogOperation`.
5. **LGPD**: `@LgpdLegalBasis` e `@LgpdPersonalData(storage = ENCRYPTED, mask = FULL)` para credenciais, exclusão do JSON auditado, limpeza em `UserDTO.copyObject()`, revogação/remoção da chave privada na eliminação do titular preservando a chave pública e a cadeia histórica, e guarda anti-recursão.

## Consequências
- **Positivas**: tamper-evidence por usuário e por cadeia; superfície de confiança reduzida a um segredo externo gerenciável; rotação/revogação individual; fechamento do drift de `sourceIp`; conformidade LGPD reforçada.
- **Negativas / Riscos**: adiciona `bcpkix-jdk18on` ao módulo `ia-core-security-service` (requer aprovação); aumenta o tamanho de `SEC_LOG_OPERATION`; exige provisionamento de chave mestra e âncora `genesisHash` no deploy; assinatura falha impede gravação de `LogOperation` (fail-closed).
- **Limite de confiança (ameaça)**: certificados autoassinados com chave privada cifrada no mesmo banco detectam adulteração da trilha, mas **não oferecem não-repudiação nem resistem a comprometimento conjunto de banco + chave mestra**. Mitigação: manter chave mestra em segredo externo/KMS, âncora `genesisHash` e exportação append-only fora do banco; evolução futura pode adotar CA interna ou HSM, registrada em novo ADR que supere este.

## Referências
- Change: `ia-core-logoperation-digital-signature`
- `docs/use_cases/UC-115-Certificado-Digital-E-Assinatura-De-LogOperation.md`
- `docs/business-rules/RN-SIG-001.md` .. `RN-SIG-005.md`
- ADR-015 (TSID), ADR-040 (`CAMPOS`), ADR-043 (JWT / ES256), RN-LOGOP-REFACTOR-001
- RFC 7515 (JWS), RFC 5280 (X.509), LGPD Art. 7º, 10º, 11º, 18º, 37º

Linked OpenSpec change: ia-core-logoperation-digital-signature
