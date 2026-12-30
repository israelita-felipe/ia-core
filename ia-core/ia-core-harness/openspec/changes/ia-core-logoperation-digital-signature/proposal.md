# Proposal: Certificado digital autoassinado e assinatura de LogOperation

## Why

A trilha técnica de auditoria (`LogOperation`) registra `oldValue`/`newValue` sem integridade criptográfica, de modo que uma alteração direta no banco passa despercebida. Ao mesmo tempo, o cadastro de usuário não emite credencial assinável e os campos pessoais do `UserDTO` usam mascaramento `NONE`, o que impediria armazenar e auditar um certificado sem expor segredos.

## What Changes

- **BREAKING**: adicionar colunas de credencial a `SEC_USER` e de assinatura a `SEC_LOG_OPERATION` (incluindo `source_ip`), com migrations, atualização de entidades, DTOs, `CAMPOS` e mappers.
- Emitir automaticamente um certificado digital X.509 autoassinado no cadastro de usuário, com certificado institucional para operações sem usuário autenticado.
- Armazenar certificado e chave privada criptografados na entidade do usuário, em modo fail-closed e sem exposição em DTO, REST, view ou JSON de auditoria.
- Registrar em cada operação da aplicação hospedeira um envelope JSON de assinatura digital contendo o hash do JSON canônico da entidade, a assinatura e a chave pública/certificado, encadeado ao registro anterior para detectar adulteração da trilha.
- Observar a LGPD: base legal explícita, mascaramento/exclusão de credenciais do JSON auditado, eliminação/rotação do certificado preservando a verificabilidade histórica e proteção contra recursão de auditoria.

## Capabilities

### New Capabilities
- `logoperation-digital-signature`: emissão e proteção de certificado digital de usuário, assinatura digital encadeada de `LogOperation` e verificação de integridade da trilha de auditoria em conformidade com a LGPD.

### Modified Capabilities
Nenhuma. As capacidades existentes de integração LGPD×LogOperation e mascaramento de campos sensíveis permanecem inalteradas; a assinatura criptográfica da trilha é um comportamento novo.

## Impact

| Módulo / Área | Impacto |
|---------------|---------|
| `ia-core-security-model`, `ia-core-security-service-model` | `User`, `LogOperation`, `UserDTO`, `LogOperationDTO`, `CAMPOS`, anotações LGPD e migrations Flyway |
| `ia-core-security-service` | Emissão de certificado, cifragem de credencial, assinatura e verificação da trilha, cadeia de handlers de auditoria e eliminação LGPD |
| `ia-core-security-view` | Exibição de status/validade do certificado no formulário de usuário, sem exposição de chave privada |
| Dependências e operação | Nova dependência de geração X.509 a aprovar antes da implementação; chave mestra externa e âncora de cadeia provisionadas no deploy |
