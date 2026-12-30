# UC-115 - Emissão de Certificado Digital e Assinatura de LogOperation

## Identificador
UC-115

## Título
Emissão de Certificado Digital e Assinatura de LogOperation

## Objetivo

Emitir automaticamente um certificado digital X.509 autoassinado (EC P-256) para cada usuário no cadastro, armazenar o certificado com a chave privada criptografada na entidade do usuário em conformidade com a LGPD, e registrar em cada `LogOperation` uma assinatura digital JWS (RFC 7515) contendo o hash do JSON canônico da entidade, a chave pública/certificado e o hash do registro anterior, permitindo verificar que a trilha de auditoria não foi alterada.

## Rastreabilidade
- Artefato OpenSpec: change `ia-core-logoperation-digital-signature`
- RN vinculados: RN-SIG-001, RN-SIG-002, RN-SIG-003, RN-SIG-004, RN-SIG-005
- TC vinculados: TC-SIG-001, TC-SIG-002, TC-SIG-003, TC-SIG-004, TC-SIG-005
- Relacionado: UC-090, UC-111, RN-AUDIT-001, RN-LOGOP-READ-001, RN-LOGOP-REFACTOR-001, RN-LGPD-001-erasure, ADR-043, ADR-103, ADR-015, ADR-040

## Atores
- Administrador / usuário final (cadastra e opera entidades na aplicação hospedeira)
- Auditador / DPO (verifica integridade da trilha `LogOperation` e exerce direitos LGPD)
- Sistema (emite certificados, assina registros e aplica fallback institucional)

## Pré-condições
- Chave mestra de criptografia de credenciais configurada em segredo externo (fail-closed se ausente em produção)
- Certificado institucional de fallback provisionado para operações sem usuário autenticado
- Tabelas `SECURITY.SEC_USER` e `SECURITY.SEC_LOG_OPERATION` migradas com as colunas de credencial e assinatura
- Cadeia `AuditHandlerChain` ativa com os handlers de `LogOperation`

## Pós-condições
- Todo usuário cadastrado possui `keyId`, certificado X.509 autoassinado EC P-256 e chave privada cifrada em AES-256-GCM na entidade
- Todo `LogOperation` (CREATE/UPDATE/DELETE/READ) contém envelope JWS com hash canônico do JSON da entidade, `previousHash`, `signature` e `x5c`/chave pública
- A verificação criptográfica detecta alteração de `oldValue`, `newValue`, metadados ou ordem da cadeia
- Nenhuma chave privada ou certificado cifrado é exposto em `UserDTO`, REST, view, `oldValue`/`newValue` ou logs
- Operações sem usuário usam o certificado institucional com `kid` identificável

## Fluxo principal
1. O administrador cadastra um usuário via `UserService` (ou bootstrap `CoreJwtAuthenticationService.createFirstUser`)
2. O serviço de certificados gera par de chaves EC P-256 e certificado X.509 autoassinado com `CN=<userCode>` e validade configurável
3. A chave privada + certificado são cifrados com AES-256-GCM (IV aleatório, AAD ligado a `userId`/`keyId`) e persistidos em `SEC_USER`
4. Em cada operação auditada, `AbstractLogOperationHandler` serializa `oldValue`/`newValue` com máscara LGPD, canonicaliza o JSON e calcula SHA-256
5. O serviço de assinatura obtém o certificado do usuário executor (ou o institucional), decifra a chave privada em memória e assina o payload com `SHA256withECDSA` (ES256), gerando envelope JWS JSON com `previousHash` do último `LogOperation`
6. `LogOperationService` persiste o `LogOperation` com o envelope JWS, `payloadHash`, `previousHash`, `keyId` e `sourceIp`
7. O auditador solicita verificação: a cadeia é percorrida do início ao fim, validando assinatura, hash canônico, `previousHash` e correspondência do certificado registrado para `keyId`

## Fluxos alternativos
- AF-1: operação sem usuário autenticado (batch/sistema) — usa certificado institucional (`kid = institution`)
- AF-2: rotação de certificado (expiração ou comprometimento) — novo `keyId` e `certificateHash`, mantendo registros históricos verificáveis pelo `x5c` e `kid` do respectivo período
- AF-3: eliminação LGPD do titular — chave privada cifrada é removida/cripto-shreddada e o certificado é revogado; assinaturas históricas permanecem verificáveis pela chave pública e cadeia, sem expor dado pessoal
- AF-4: falha na emissão ou assinatura — operação de negócio é bloqueada (fail-closed) e o erro é registrado, sem gravar `LogOperation` não assinado

## Fluxos de exceção
- EX-1: chave mestra de criptografia ausente — startup/cadastro falha (fail-closed); nunca persiste certificado em claro
- EX-2: divergência de hash canônico ou assinatura inválida — verificação reporta registo adulterado com `logOperationId`, `previousHash` e posição na cadeia
- EX-3: `LogOperation` de infraestrutura de auditoria — excluído da assinatura/auditoria para evitar recursão (anti-audit-of-audit)

## Regras de negócio
- RN-SIG-001: Emissão de certificado digital autoassinado EC P-256 no cadastro de usuário
- RN-SIG-002: Armazenamento criptografado do certificado/chave privada na entidade do usuário
- RN-SIG-003: Assinatura JWS do hash do JSON canônico da entidade no LogOperation
- RN-SIG-004: Encadeamento de hashes e verificação de integridade da trilha
- RN-SIG-005: Conformidade LGPD, mascaramento de segredos e anti-recursão

## Casos de teste
- TC-SIG-001: Emissão de certificado no cadastro
- TC-SIG-002: Armazenamento criptografado e fail-closed
- TC-SIG-003: Assinatura JWS e hash canônico no LogOperation
- TC-SIG-004: Cadeia de hashes e detecção de adulteração
- TC-SIG-005: LGPD, fallback institucional e anti-recursão

## Nível de confiança
🟡 INFERRED (comportamento proposto; baseline confirmado em `User.java` L57-89, `LogOperation.java` L58-82, `AbstractLogOperationHandler.java` L44-195 e `AesGcmEncryptionService.java` L31-207)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-model, ia-core-security-service-model, ia-core-security-service, ia-core-security-view |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
