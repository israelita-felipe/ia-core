# RN-SIG-005

## Visão Geral
A emissão, o armazenamento e a assinatura de `LogOperation` MUST observar a LGPD: base legal explícita, mascaramento/exclusão de segredos do JSON de auditoria, minimização, eliminação/rotação e proteção contra recursão de auditoria.

## Referência
- **CDU**: UC-115 (Emissão de Certificado Digital e Assinatura de LogOperation)
- **Módulo**: ia-core-security-model, ia-core-security-service-model, ia-core-security-service
- **Regra**: SIG-005

## Regra

### SIG-005 - Conformidade LGPD e anti-recursão
- **Nome**: Conformidade LGPD, segredos fora da trilha e anti-audit-of-audit
- **Descrição**: Os campos de credencial em `User`/`UserDTO` são anotados com `@LgpdPersonalData(storage = ENCRYPTED, mask = MaskType.FULL)` e `@LgpdLegalBasis` (base legal `CONTRACT`/`LEGAL_OBLIGATION`), e são **excluídos** do JSON auditado (não apenas mascarados) antes do cálculo de `payloadHash`, pois `UserDTO` hoje usa `mask = NONE` e gravaria segredos em claro em `SEC_LOG_OPERATION.old_value/new_value`. Na eliminação do titular (RN-LGPD-001), a chave privada cifrada é removida e o certificado é revogado, preservando a chave pública/cadeia necessária à integridade histórica (Art. 37/ROPA) sem dado pessoal em claro. Tipos de infraestrutura de auditoria e verificação são excluídos da cadeia de handlers para impedir recursão e vazamento de assinaturas.
- **Severidade**: ALTA
- **Referência CDU**: UC-115-Certificado-Digital-E-Assinatura-De-LogOperation

## Critérios
- `LgpdMaskingTypeAdapterFactory` / `LgpdMaskingIntrospector` efetivam `storage = ENCRYPTED` e `mask = FULL`; testes provam ausência de `encryptedCredential` e chave privada em `oldValue`/`newValue`
- `LgpdAnnotationScanner.findLegalBasis(UserDTO.class)` retorna base legal explícita (não default)
- `UserDTO.copyObject()` nunca copia credencial ou `keyId` para novo usuário
- `LgpdErasureService` / cripto-shredding remove a chave privada do usuário e registra revogação (`certificateHash`, `revokedAt`), mantendo correlação `logOperationId` e cadeia verificável
- Guarda anti-recursão impede que persistência de `LogOperation`/verificação gere novo `LogOperation` assinado
- Chave mestra de criptografia e `JWT_SECRET` são segredos distintos; nenhum default de desenvolvimento é usado em produção (`application-security-service.yml`)

## Padrão de implementação
Exclusão explícita no serializador canônico + `mask = FULL` + `@LgpdLegalBasis` + integração com `LgpdErasureService` e `LgpdReadAuditProperties.excluded-types`.

## Referências
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/user/UserDTO.java` L52-77
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/masking/LgpdMaskingTypeAdapterFactory.java` L55-85
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/lgpd/masking/LgpdMaskingIntrospector.java` L60-95
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LgpdAnnotationScanner.java` L26-133
- `docs/business-rules/RN-LGPD-001-erasure.md`, `RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md`
- Nível de confiança: 🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-model, ia-core-security-service-model, ia-core-security-service |
| Linked OpenSpec change | ia-core-logoperation-digital-signature |
