# Spec Delta

## Purpose

Garante que cada registro da trilha de auditoria seja assinado digitalmente com um certificado vinculado ao executor e encadeado por hashes, permitindo detectar qualquer alteração posterior sem expor credenciais ou violar a LGPD.

## ADDED Requirements

### Requirement: Emissão automática de certificado autoassinado no cadastro
O sistema SHALL emitir um certificado X.509 autoassinado EC P-256 (`secp256r1`) para cada usuário no cadastro, incluindo o bootstrap do primeiro usuário, e SHALL manter um certificado institucional para operações sem usuário autenticado.

#### Scenario: Cadastro de usuário
- **WHEN** um usuário é cadastrado via serviço de usuário ou bootstrap
- **THEN** `keyId`, `certificateHash` e `certificateExpiresAt` são persistidos na entidade
- **AND** um par de chaves EC P-256 e certificado autoassinado são gerados sem intervenção manual

#### Scenario: Falha na emissão
- **WHEN** a geração do certificado falha
- **THEN** o cadastro é bloqueado e nenhum usuário é persistido

### Requirement: Armazenamento criptografado de credencial
O sistema SHALL armazenar certificado e chave privada cifrados em AES-256-GCM com IV aleatório, tag de 128 bits e AAD vinculado a `userId`/`keyId`, usando chave mestra de segredo externo em modo fail-closed, e SHALL NÃO expor a credencial em DTO, REST, view ou JSON de auditoria.

#### Scenario: Persistência e leitura protegidas
- **WHEN** a credencial de um usuário é persistida e posteriormente lida para assinatura
- **THEN** o ciphertext é versionado, usa IV novo e falha se transferido para outro `userId`
- **AND** nenhuma chave privada aparece em `UserDTO`, resposta REST ou `oldValue`/`newValue`

#### Scenario: Chave mestra ausente
- **WHEN** a chave mestra de credenciais não está configurada em produção
- **THEN** a operação falha explicitamente sem persistir a credencial em claro

### Requirement: Assinatura JWS de cada LogOperation
O sistema SHALL registrar em cada `LogOperation` (CREATE/UPDATE/DELETE/READ) um envelope JWS JSON Serialization (`ES256`) contendo o hash SHA-256 do JSON canônico da entidade auditada, `previousHash`, `x5c`/chave pública e `kid`, preservando o mascaramento LGPD dos valores.

#### Scenario: Operação de usuário autenticado
- **WHEN** uma operação de escrita ou leitura gera um `LogOperation`
- **THEN** o registro contém `payloadHash`, `signature_jws`, `keyId` e `sourceIp`
- **AND** a assinatura valida com a chave pública do `x5c` e corresponde ao `certificateHash` do usuário

#### Scenario: Operação sem usuário
- **WHEN** uma operação de sistema sem usuário autenticado gera um `LogOperation`
- **THEN** o envelope JWS usa o certificado institucional com `kid = institution`

#### Scenario: Determinismo do hash canônico
- **WHEN** o mesmo estado lógico de entidade é serializado com ordenação distinta de campos
- **THEN** o `payloadHash` calculado é idêntico

### Requirement: Cadeia de hashes e verificação de integridade
O sistema SHALL encadear `previousHash` ao `signatureHash` do `LogOperation` anterior por ordem de TSID, usando âncora `genesisHash` na origem, e SHALL fornecer verificação que detecta alteração, remoção, reordenação ou substituição de certificado.

#### Scenario: Cadeia íntegra
- **WHEN** a verificação percorre uma sequência de registros assinados
- **THEN** cada `previousHash` corresponde ao `signatureHash` do predecessor e o relatório declara a cadeia válida

#### Scenario: Adulteração de registro ou certificado
- **WHEN** `oldValue`/`newValue`, metadados, assinatura ou `x5c` de um registro é alterado, ou um registro é removido
- **THEN** a verificação falha apontando o `logOperationId` e a posição na cadeia

### Requirement: Conformidade LGPD e anti-recursão
O sistema SHALL declarar base legal e mascaramento `FULL` para credenciais, excluí-las do JSON auditado, revogar a chave privada na eliminação do titular preservando a verificabilidade histórica, e SHALL NÃO gerar `LogOperation` para a própria auditoria ou verificação.

#### Scenario: Eliminação do titular
- **WHEN** a eliminação LGPD de um usuário é executada
- **THEN** a chave privada cifrada é removida e o certificado é marcado como revogado
- **AND** os `LogOperation` históricos permanecem verificáveis pela chave pública e pela cadeia

#### Scenario: Credencial fora do JSON de auditoria
- **WHEN** um usuário com certificado é criado ou atualizado
- **THEN** `encryptedCredential` e a chave privada não constam de `oldValue`/`newValue` nem do `payloadHash`
