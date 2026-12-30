# RN-SIG-004

## Visão Geral
Os registros `LogOperation` MUST formar uma cadeia de hashes (`previousHash`) verificável do início ao fim, detectando alteração, remoção, reordenação ou substituição de qualquer registro ou certificado.

## Referência
- **CDU**: UC-115 (Emissão de Certificado Digital e Assinatura de LogOperation)
- **Módulo**: ia-core-security-service
- **Regra**: SIG-004

## Regra

### SIG-004 - Encadeamento e verificação de integridade
- **Nome**: Cadeia de hashes e verificação de integridade da trilha
- **Descrição**: `previousHash` do registro N é igual a `signatureHash = SHA-256(JWS envelope)` do registro N-1 na ordenação por TSID/`dateTimeOperation`; o primeiro registro usa o âncora institucional configurada (`genesisHash`). `LogOperationVerificationService` percorre a cadeia e valida: (1) `previousHash` do sucessor; (2) assinatura ES256 contra a chave pública do `x5c`; (3) `certificateHash` do `x5c` contra o `certificateHash` registrado para `keyId` no momento da assinatura (impede substituição do certificado autoassinado); (4) `payloadHash` contra o SHA-256 do JSON canônico reconstruído do registro.
- **Severidade**: ALTA
- **Referência CDU**: UC-115-Certificado-Digital-E-Assinatura-De-LogOperation

## Critérios
- Ordenação determinística por `id` (TSID, ADR-015) e `dateTimeOperation`
- Qualquer modificação em `oldValue`, `newValue`, `operation`, `userCode`, `sourceIp`, `keyId` ou `signature_jws` invalida `payloadHash`, a assinatura ou o `previousHash` do próximo registro
- Remoção de registro intermediário quebra a cadeia no primeiro sucessor; remoção do último registro é detectável por âncora/contagem persistida separadamente
- Rotação de chave não invalida registros anteriores: cada `LogOperation` carrega o `kid`/`x5c` vigente no momento da assinatura
- Resultado da verificação reporta `logOperationId`, posição na cadeia e motivo da falha, sem expor segredos

## Padrão de implementação
Serviço de verificação somente leitura (`LogOperationVerificationService`) com relatório por intervalo/lote e escrita de `LogOperationVerificationResult`; a verificação não altera a trilha nem gera novos `LogOperation`.

## Referências
- ADR-015 (TSID)
- `ia-core-security-model/src/main/java/com/ia/core/security/model/log/operation/LogOperation.java` L58-82
- Nível de confiança: 🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
