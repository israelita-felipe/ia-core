# RN-SIG-001

## Visão Geral
No cadastro de usuário, o sistema MUST emitir automaticamente um certificado digital X.509 autoassinado com par de chaves EC P-256 (curva `secp256r1`), vinculado ao `userCode`, além de um certificado institucional para operações sem usuário autenticado.

## Referência
- **CDU**: UC-115 (Emissão de Certificado Digital e Assinatura de LogOperation)
- **Módulo**: ia-core-security-service, ia-core-security-model
- **Regra**: SIG-001

## Regra

### SIG-001 - Emissão de certificado autoassinado no cadastro
- **Nome**: Emissão de certificado digital autoassinado no cadastro de usuário
- **Descrição**: A emissão ocorre no fluxo de criação de `User` (`UserService.save` via `SaveSecuredBaseService` e `CoreJwtAuthenticationService.createFirstUser`), gerando `KeyPair` EC P-256 via `KeyPairGenerator.getInstance("EC")`, certificado X.509 autoassinado com `CN=<userCode>`, `serial` único (TSID), `notBefore`/`notAfter` configurgáveis e `keyId` estável. O certificado é emitido antes da persistência do usuário, de modo que a primeira operação auditada já possua identidade assinável.
- **Severidade**: ALTA
- **Referência CDU**: UC-115-Certificado-Digital-E-Assinatura-De-LogOperation

## Critérios
- `User` possui `keyId`, `certificateHash` (SHA-256 do DER), `certificateExpiresAt` e `encryptedCredential` (certificado + chave privada cifrados)
- `certificateHash` é alterado apenas em rotação explícita; `keyId` é imutável por certificado
- `CoreJwtAuthenticationService.createFirstUser()` usa o mesmo serviço de emissão (sem bypass de credencial)
- Certificado institucional de fallback é provisionado uma única vez com `kid = institution`, sem vincular-se a pessoa natural
- Falha na emissão bloqueia o cadastro (fail-closed)

## Padrão de implementação
Serviço `UserCertificateService` (ou `DigitalCertificateService`) no módulo `ia-core-security-service`, com geração X.509 via `bcpkix-jdk18on` (dependência a aprovar antes da implementação) e assinatura `SHA256withECDSA` do JCA; nenhuma chave privada gerada fora do processo ou enviada ao cliente.

## Referências
- `ia-core-security-service/src/main/java/com/ia/core/security/service/user/UserService.java` L30-32
- `ia-core-security-service/src/main/java/com/ia/core/security/service/authentication/CoreJwtAuthenticationService.java` L141-186
- `ia-core-security-service/src/main/java/com/ia/core/security/service/SaveSecuredBaseService.java` L139-191
- ADR-015 (TSID), ADR-043 (considerar ES256)
- Nível de confiança: 🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service, ia-core-security-model |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
