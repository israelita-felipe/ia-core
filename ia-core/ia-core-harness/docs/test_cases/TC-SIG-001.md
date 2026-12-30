# TC-SIG-001

## Identificador
TC-SIG-001

## Título
Emissão de certificado digital no cadastro de usuário

## CDU Relacionado
UC-115 - Emissão de Certificado Digital e Assinatura de LogOperation

## RN Relacionada
RN-SIG-001 - Emissão de certificado autoassinado EC P-256; RN-SIG-002; RN-SIG-003; RN-SIG-004; RN-SIG-005

## Descrição
Verificar que o cadastro de usuário (incluindo `createFirstUser`) emite certificado X.509 autoassinado EC P-256 com `keyId`, `certificateHash` e validade, e que falha de emissão bloqueia o cadastro.

## Pré-condições
- Chave mestra de criptografia configurada em segredo externo
- `UserCertificateService` e `CoreSecurityServiceConfiguration` inicializados

## Dados de Teste
- `UserDTO` com `userCode = "admin"`, `userName = "Administrador"`
- Par EC P-256 `secp256r1`, `CN=admin`, validade configurável
- Certificado institucional `kid = institution`

## Cenários de Teste

### Cenário de Sucesso - Cadastro emite certificado
**Dado** um `UserDTO` válido para cadastro
**Quando** `UserService.save(dto)` é executado
**Então** a entidade `User` persistida contém `keyId`, `certificateHash`, `certificateExpiresAt` e `encryptedCredential`
**E** o certificado é X.509 autoassinado EC P-256 com `CN=admin`
**E** a chave privada é decifrável apenas com a chave mestra externa

### Cenário de Sucesso - Bootstrap do primeiro usuário
**Dado** `CoreJwtAuthenticationService.createFirstUser(request)`
**Quando** o primeiro usuário é criado
**Então** o mesmo fluxo de emissão de certificado é executado (sem bypass)

### Cenário de Exceção - Falha de emissão
**Dado** geração de chave/certificado indisponível
**Quando** o cadastro é executado
**Então** a operação falha (fail-closed) e nenhum usuário é persistido

## Validações Esperadas
- [ ] Certificado X.509 autoassinado EC P-256 emitido no cadastro (RN-SIG-001)
- [ ] `keyId`, `certificateHash` e validade persistidos em `SEC_USER` (RN-SIG-001)
- [ ] `createFirstUser` não contorna a emissão (RN-SIG-001)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-115** e valida **RN-SIG-001**, **RN-SIG-002**, **RN-SIG-003**, **RN-SIG-004** e **RN-SIG-005**.

## Nível de confiança
🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
