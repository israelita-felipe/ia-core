# TC-SIG-005

## Identificador
TC-SIG-005

## Título
Conformidade LGPD, segredos fora da trilha e anti-recursão

## CDU Relacionado
UC-115 - Emissão de Certificado Digital e Assinatura de LogOperation

## RN Relacionada
RN-SIG-005 - Conformidade LGPD e anti-recursão; RN-SIG-001; RN-SIG-002; RN-SIG-003; RN-SIG-004

## Descrição
Verificar que credenciais nunca entram no JSON auditado, que `UserDTO` possui base legal e mascaramento FULL, que a eliminação LGPD revoga a chave privada preservando a cadeia, e que a gravação/verificação de `LogOperation` não gera recursão.

## Pré-condições
- `UserDTO` e `User` anotados conforme RN-SIG-005
- `LgpdErasureService`, `LgpdAnnotationScanner` e `LgpdReadAuditProperties` ativos

## Dados de Teste
- Usuário com `encryptedCredential`, `userName` e `password` (hash BCrypt)
- Solicitação de eliminação do titular
- Operação de verificação da trilha

## Cenários de Teste

### Cenário de Sucesso - Segredos ausentes do JSON de auditoria
**Dado** cadastro/atualização de usuário com certificado e senha
**Quando** `AbstractLogOperationHandler` serializa `oldValue`/`newValue`
**Então** `encryptedCredential` e chave privada não aparecem no JSON nem no `payloadHash`
**E** `UserDTO` declara `@LgpdLegalBasis` e `mask = FULL` no campo de credencial

### Cenário de Sucesso - Eliminação com preservação da cadeia
**Dado** usuário com registros `LogOperation` assinados
**Quando** a eliminação LGPD do titular é executada
**Então** a chave privada cifrada é removida e o certificado é marcado como revogado
**E** os registros históricos permanecem verificáveis pela chave pública/`x5c` e `previousHash`

### Cenário de Sucesso - Anti-recursão
**Dado** persistência ou verificação de `LogOperation`
**Quando** a cadeia de handlers é executada
**Então** nenhum novo `LogOperation` é gerado para a própria auditoria ou verificação

## Validações Esperadas
- [ ] Nenhuma credencial/chave privada em `oldValue`/`newValue`, DTO ou REST (RN-SIG-005)
- [ ] Base legal explícita em `UserDTO` e `storage = ENCRYPTED`/`mask = FULL` efetivados (RN-SIG-005)
- [ ] Eliminação revoga chave privada sem quebrar a verificação histórica (RN-SIG-005)
- [ ] Guarda anti-recursão ativa para tipos de infraestrutura de auditoria (RN-SIG-005)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-115** e valida **RN-SIG-005**, **RN-SIG-001**, **RN-SIG-002**, **RN-SIG-003** e **RN-SIG-004**.

## Nível de confiança
🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service-model, ia-core-security-service |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
