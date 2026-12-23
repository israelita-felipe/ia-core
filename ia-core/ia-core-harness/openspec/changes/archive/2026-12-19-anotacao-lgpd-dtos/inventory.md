# Inventário de anotações LGPD por DTO

Classificação dos campos de DTOs em `ia-core-*-service-model` que carregam dados pessoais.
Legenda: **A** = anotado nesta change; **F** = fallback em entidade JPA; **-** = não é dado pessoal / payload opaco.

## ia-core-security-service-model

| DTO | Campo | Anotação | Decisão |
|-----|-------|----------|---------|
| `UserDTO` | `userName`, `userCode` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `UserDTO` | `email` | `@LgpdPersonalData(CONTACT)` | A |
| `UserDTO` | `password` | `@LgpdPersonalData(ONLINE)` | A |
| `UserPasswordChangeDTO` | `userCode` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `UserPasswordChangeDTO` | `oldPassword`, `newPassword` | `@LgpdPersonalData(ONLINE)` | A |
| `UserPasswordResetDTO` | `userCode`, `userCodeRequester` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `AccessRequestDTO` | `dataSubjectId` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `ConsentRequestDTO` | `dataSubjectId` + tipo | `@LgpdPersonalData(IDENTIFICATION)`, `@LgpdLegalBasis(CONSENT)` | A |
| `ConsentResponseDTO` | `dataSubjectId` + tipo | `@LgpdPersonalData(IDENTIFICATION)`, `@LgpdLegalBasis(CONSENT)` | A |
| `ErasureRequestDTO` | `dataSubjectId` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `TransferRequestDTO` | `dataSubjectId` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `LgpdAuditAccessDTO` | `userId` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `LgpdAuditAccessDTO` | `sourceIp` | `@LgpdPersonalData(ONLINE)` | A |
| `LogOperationDTO` | `userName`, `userCode` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `JwtAuthenticationResponseDTO` | `token`, `refreshToken` | `@LgpdPersonalData(ONLINE)` | A |
| `LogOperationDetailsDTO`, `OperationItemDetailsDTO` | `oldValue`, `newValue`, mapas de diff | - | Snapshot JSON opaco; o dado pessoal vem do DTO de origem |
| `PrivilegeDTO`, `RoleDTO`, `UserRoleDTO`, `UserPrivilegeDTO`, `RolePrivilegeDTO` | nomes/coleções | - | Metadados de autorização, não atributos pessoais |
| `*SearchRequestDTO` | `filterMap` | - | Filtros dinâmicos (`SearchRequestDTO`), sem campo pessoal declarado |

## ia-core-communication-service-model

| DTO | Campo | Anotação | Decisão |
|-----|-------|----------|---------|
| `ContatoMensagemDTO` | `nome` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `ContatoMensagemDTO` | `telefone` | `@LgpdPersonalData(CONTACT)` | A |
| `MensagemDTO` | `telefoneDestinatario` | `@LgpdPersonalData(CONTACT)` | A |
| `MensagemDTO` | `nomeDestinatario` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `MensagemDTO` | `credenciais` | `@LgpdPersonalData(ONLINE)` | A |
| `EnvioMensagemRequestDTO` | `telefones` | `@LgpdPersonalData(CONTACT)` | A |
| `EnvioMensagemRequestDTO` | `corpoMensagem`, `parametrosTemplate` | - | Conteúdo opaco; pode conter dado pessoal por uso, sem campo tipado |
| `GrupoContatoDTO`, `ModeloMensagemDTO` | `nome`, `descricao`, `corpoModelo` | - | Metadados/template, não atributo pessoal |

## ia-core-llm-service-model

| DTO | Campo | Anotação | Decisão |
|-----|-------|----------|---------|
| `LlmSessionDTO` | `usuarioId` | `@LgpdPersonalData(IDENTIFICATION)` | A |
| `ChatRequestDTO`, `LlmChatRequestDTO`, `AgentConfirmationDTO`, `AgentSessionRequestDTO` | `request`, `text`, `texto`, `userMessage` | - | Conteúdo livre opaco (prompt/resposta); não há atributo pessoal tipado |
| `AgenteDTO`, `FerramentaDTO`, `SkillDTO`, `TemplateDTO` | identificadores de configuração | - | Metadados de configuração, não pessoas |
| `LlmSessionDTO` | `historico`, `contexto*` | - | Payload opaco da sessão |

## ia-core-quartz-service-model

Nenhum campo pessoal tipado: dados de agendamento (`jobName`, `triggerName`, `fireTime`, `jobData` opaco, `parameters`). Nada anotado.

## ia-core-flyway-service-model

Nenhum campo pessoal tipado: metadados de migração (`migrationVersion`, `script`, `checksum`, `installedBy` técnico). Nada anotado.

## ia-core-service-model

`AttachmentDTO` (`filename`, `description`, `content`) e `ConfiguracaoSistemaDTO` (`chave`, `valor`) são payloads/configuração opacos; nada anotado.

## Fallback em entidades JPA (F)

| Entidade | Campo | Anotação | Motivo |
|----------|-------|----------|--------|
| `LgpdConsent` | `personalData` | `@LgpdConsentAnnotation`, `@LgpdLegalBasis(CONSENT)` (existente) | Dado não exposto por DTO dedicado |
| `LgpdForgettablePayload` | `personalDataJson` | `@LgpdPersonalData` (existente) | Payload eliminável sem DTO |
| `LgpdSubjectKey` | `dataSubjectId` | `@LgpdPersonalData` (existente) | Chave de criptografia do titular |

Nenhuma entidade foi anotada em duplicidade com um DTO anotado nesta change.
