# TC-SIG-004

## Identificador
TC-SIG-004

## Título
Cadeia de hashes e detecção de adulteração do LogOperation

## CDU Relacionado
UC-115 - Emissão de Certificado Digital e Assinatura de LogOperation

## RN Relacionada
RN-SIG-004 - Encadeamento e verificação; RN-SIG-001; RN-SIG-002; RN-SIG-003; RN-SIG-005

## Descrição
Verificar que a cadeia `previousHash` é contínua e que qualquer alteração em conteúdo, assinatura, certificado ou ordem dos registros é detectada pelo serviço de verificação.

## Pré-condições
- Sequência de ao menos 3 `LogOperation` assinados por usuários diferentes
- Âncora `genesisHash` institucional configurada

## Dados de Teste
- Registros R1 → R2 → R3 ordenados por TSID
- Cópia adulterada de `newValue` de R2
- Cópia com `x5c` substituído por outro certificado autoassinado
- Cópia com R2 removida

## Cenários de Teste

### Cenário de Sucesso - Cadeia íntegra
**Dado** R1, R2 e R3 gravados na ordem TSID
**Quando** `LogOperationVerificationService.verify()` é executado
**Então** `previousHash` de R1 é `genesisHash`, de R2 é `signatureHash(R1)` e de R3 é `signatureHash(R2)`
**E** o relatório indica cadeia válida

### Cenário de Exceção - Adulteração de conteúdo
**Dado** `newValue` de R2 modificado após a gravação
**Quando** a verificação é executada
**Então** falha em R2 por divergência de `payloadHash`/assinatura e identifica o `logOperationId`

### Cenário de Exceção - Substituição de certificado ou remoção
**Dado** `x5c` de R2 substituído ou R2 removido
**Quando** a verificação é executada
**Então** falha por divergência de `certificateHash` registrado ou por quebra de `previousHash` em R3

## Validações Esperadas
- [ ] `previousHash` encadeia `signatureHash` do predecessor e usa `genesisHash` na origem (RN-SIG-004)
- [ ] Alteração de `oldValue`/`newValue`/metadados/assinatura é detectada (RN-SIG-004)
- [ ] Substituição de `x5c` é detectada via `certificateHash` registrado para `keyId` (RN-SIG-004)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-115** e valida **RN-SIG-004**, **RN-SIG-001**, **RN-SIG-002**, **RN-SIG-003** e **RN-SIG-005**.

## Nível de confiança
🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
