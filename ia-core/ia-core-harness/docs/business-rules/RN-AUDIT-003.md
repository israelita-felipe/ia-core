# RN-AUDIT-003

## Visão Geral
A coluna "property" da view de detalhes do log de operação MUST exibir o label traduzido do campo quando o DTO de origem e o Translator do domínio forem conhecidos, com fallback determinístico para o nome bruto.

## Referência
- **CDU**: UC-113 (Tradução de Campos na View de Detalhes do Log de Operação)
- **Módulo**: ia-core-security-service-model, ia-core-security-view
- **Regra**: AUDIT-003

## Regra

### AUDIT-003 - Exibição de campos traduzidos na auditoria
- **Nome**: Exibição de campos traduzidos na view de detalhes do log
- **Descrição**: `LogOperationDetailsDTO` deve propagar `LogOperationDTO.type` como `entityType` para cada `OperationItemDetailsDTO`, e `OperationItemDetailsListView` deve resolver o label do campo via `FieldTranslatorResolver.resolve(entityType, property, translator)` com mapa explícito entre `entityType` canônico, campos do DTO (`CAMPOS`) e chaves do Translator do domínio (`UserTranslator`, `RoleTranslator`, `PrivilegeTranslator`). A view injeta a função de tradução (`this::$`), preservando o `I18NProvider`/`Translator` ativo. Quando não houver mapeamento ou tradução válida, o nome bruto da propriedade é retornado.
- **Severidade**: MEDIA
- **Referência CDU**: UC-113-Traducao-De-Campos-Na-View-De-Log

## Critérios
- `OperationItemDetailsDTO` expõe `entityType` (campo opcional) sem quebrar o construtor existente de 3 argumentos; `CAMPOS` inclui `ENTITY_TYPE = "entityType"`
- `LogOperationDetailsDTO.calculateDiff()` propaga `type` para todos os `OperationItemDetailsDTO` criados em CREATE/UPDATE/DELETE/READ
- `FieldTranslatorResolver.resolve(String entityType, String property, Function<String, String> translator)` registra `UserDTO`, `RoleDTO` e `PrivilegeDTO` (`com.ia.core.security.service.model.*`) com seus respectivos Translators de constantes
- Mapeamento explícito validado contra os bundles `translations_security_service_model_pt_BR.properties` e `_en.properties`:
  - `UserDTO`: `userName` → `user.userName` (`Nome do usuário` / `User name`), `userCode` → `user.userCode` (`Código do usuário` / `User code`), `password` → `user.password` (`Senha` / `Password`), `enabled` → `user.enabled` (`Habilitado` / `Enabled`), `accountNotExpired` → `user.accountNotExpired` (`Conta não expirada` / `Account not expired`), `accountNotLocked` → `user.accountNotLocked` (`Conta não bloqueada` / `Account not locked`), `credentialsNotExpired` → `user.credentialsNotExpired` (`Senha não expirada` / `Credentials not expired`)
  - `RoleDTO`: `name` → `role.name` (`Nome` / `Name`), `users` → `role.users` (`Usuários` / `Users`), `privileges` → `role.privileges` (`Privilégios` / `Privileges`)
  - `PrivilegeDTO`: `name` → `privilege.name` (`Nome` / `Name`), `type` → `privilege.type` (`Tipo` / `Type`), `values` → `privilege.values` (`Valores` / `Values`)
- Fallback: `entityType` nulo/desconhecido, `type` legado (`"User"`, `"Usuario"`, `"Tipo"`), propriedade não mapeada, `translator` nulo ou que devolve a própria chave, e índice de lista (`"[0]"`, `"[1]"`) retornam `property` bruto
- `OperationItemDetailsListView` integra `FieldTranslatorResolver.resolve(item.getEntityType(), item.getProperty(), this::$)`, mantém exatamente 3 colunas, chave `"property"` na coluna de propriedade e o cabeçalho via `LogOperationTranslator.PROPERTY`

## Padrão de implementação
Mapa estático e imutável `entityType canônico → (campos do DTO → chave do Translator)` em `FieldTranslatorResolver`, sem reflection e sem dependência de tipos de provedor; resolução em tempo de renderização da coluna "property" da view via função de tradução `Function<String, String>` recebida por parâmetro (a view passa `this::$`).

## Referências
- `ia-core-security-view/src/main/java/com/ia/core/security/view/log/operation/list/OperationItemDetailsListView.java` L30
- `ia-core-security-view/src/main/java/com/ia/core/security/view/utils/FieldTranslatorResolver.java`
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/log/operation/LogOperationDetailsDTO.java` L83-137
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/log/operation/OperationItemDetailsDTO.java` L28-69
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/user/UserTranslator.java` L112-114
- `ia-core-security-service-model/src/main/resources/i18n/translations_security_service_model_pt_BR.properties`
- `ia-core-security-service-model/src/main/resources/i18n/translations_security_service_model_en.properties`
- `docs/architecture/decisions/ADR-003-adr-003-usar-translator-pattern-para-internacionalizao-i18n.md`
- `docs/architecture/decisions/ADR-040-adr-040-usar-classe-campos-aninhada-para-constantes-de-campos-em-dtos.md`
- Nível de confiança: 🟢 CONFIRMED (implementação e testes validados)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.1 |
| Módulo | ia-core-security-service-model, ia-core-security-view |
| Linked OpenSpec change | ia-core-log-view-field-translation |
