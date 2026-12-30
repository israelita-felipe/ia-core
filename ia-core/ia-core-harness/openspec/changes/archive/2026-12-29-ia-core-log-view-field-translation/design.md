# Design: Tradução de campo (field) na view de log de operação

## Visão Geral

A solução adiciona `entityType` aos itens de diff e introduz `FieldTranslatorResolver`, que mapeia o nome canônico do DTO auditado para o par `(campos do DTO, chaves do Translator)` do domínio. A resolução ocorre em tempo de renderização na `OperationItemDetailsListView`, com fallback determinístico para o nome bruto. O resolvedor não depende de Spring nem do provedor Vaadin: recebe a função de tradução (`Function<String, String>`) e a view passa `this::$`, preservando o provedor `I18NProvider`/`Translator` ativo.

## Decisões e correções em relação ao rascunho inicial

- **Pacotes reais**: `com.ia.core.security.service.model.user.UserDTO`, `com.ia.core.security.service.model.role.RoleDTO`, `com.ia.core.security.service.model.privilege.PrivilegeDTO` (não `com.ia.core.service.model.*`).
- **Translators são classes de constantes** (`UserTranslator.NOME = "user.userName"`, `RoleTranslator.NOME = "role.name"`, `PrivilegeTranslator.NOME = "privilege.name"`), não instâncias de `Translator`. A tradução em runtime é feita por `HasTranslator.$()` → `I18NProvider`/`Translator` ativo (na view, `CoreViewTranslator`; no serviço, `CoreTranslator`), que retorna a própria chave quando ausente.
- **Nomes de constantes `CAMPOS` ≠ chaves de tradução**: ex. `UserDTO.CAMPOS.USER_NAME = "userName"` corresponde a `UserTranslator.NOME = "user.userName"`; por isso o mapa é explícito, sem inferência por reflexão ou convenção de nomes.
- **Resolver recebe a função de tradução**: `resolve(String entityType, String property, Function<String, String> translator)`; a view chama `FieldTranslatorResolver.resolve(item.getEntityType(), item.getProperty(), this::$)` e os testes usam `CoreViewTranslator` real (mesma implementação de `ResourceBundleMessageSource` do `CoreTranslator`, disponível no classpath de `ia-core-security-view`) com os bundles `translations_security_service_model_pt_BR.properties` e `_en.properties`.
- **Bundles reais (sem alteração)**: `user.userName=Nome do usuário`, `user.password=Senha`, `role.name=Nome`, `privilege.name=Nome`.

## Mapa explícito `CAMPOS` → chave do Translator → label

| DTO (`entityType` canônico) | Campo (`property`) | Constante `CAMPOS` | Chave do Translator | pt_BR | en |
|-----------------------------|--------------------|--------------------|---------------------|-------|----|
| `UserDTO` | `userName` | `USER_NAME` | `UserTranslator.NOME = "user.userName"` | `Nome do usuário` | `User name` |
| `UserDTO` | `userCode` | `USER_CODE` | `UserTranslator.CODIGO = "user.userCode"` | `Código do usuário` | `User code` |
| `UserDTO` | `password` | `PASSWORD` | `UserTranslator.SENHA = "user.password"` | `Senha` | `Password` |
| `UserDTO` | `enabled` | `ENABLED` | `UserTranslator.HABILITADO = "user.enabled"` | `Habilitado` | `Enabled` |
| `UserDTO` | `accountNotExpired` | `ACCOUNT_NOT_EXPIRED` | `UserTranslator.CONTA_NAO_EXPIRADA = "user.accountNotExpired"` | `Conta não expirada` | `Account not expired` |
| `UserDTO` | `accountNotLocked` | `ACCOUNT_NOT_LOCKED` | `UserTranslator.CONTA_NAO_BLOQUEADA = "user.accountNotLocked"` | `Conta não bloqueada` | `Account not locked` |
| `UserDTO` | `credentialsNotExpired` | `CREDENTIALS_NOT_EXPIRED` | `UserTranslator.CREDENCIAIS_NAO_EXPIRADAS = "user.credentialsNotExpired"` | `Senha não expirada` | `Credentials not expired` |
| `RoleDTO` | `name` | `NAME` | `RoleTranslator.NOME = "role.name"` | `Nome` | `Name` |
| `RoleDTO` | `users` | `USERS` | `RoleTranslator.USERS = "role.users"` | `Usuários` | `Users` |
| `RoleDTO` | `privileges` | `PRIVILEGES` | `RoleTranslator.PRIVILEGES = "role.privileges"` | `Privilégios` | `Privileges` |
| `PrivilegeDTO` | `name` | `NAME` | `PrivilegeTranslator.NOME = "privilege.name"` | `Nome` | `Name` |
| `PrivilegeDTO` | `type` | `TYPE` | `PrivilegeTranslator.TYPE = "privilege.type"` | `Tipo` | `Type` |
| `PrivilegeDTO` | `values` | `VALUES` | `PrivilegeTranslator.VALUES = "privilege.values"` | `Valores` | `Values` |

Campos sem chave no Translator (ex.: `roles`/`privileges` de `UserDTO`, `id`/`version` de base) permanecem sem mapeamento e caem no fallback para o nome bruto.

## Alterações por Arquivo

### `ia-core-security-service-model/.../OperationItemDetailsDTO.java`

- Adicionar campo opcional `private final String entityType;` preservando o construtor público de 3 argumentos (`property`, `oldValue`, `newValue`, delegando com `entityType = null`) e adicionando o construtor de 4 argumentos, mantendo `@SuperBuilder(toBuilder = true)`.
- Adicionar `ENTITY_TYPE = "entityType"` em `CAMPOS`; manter `compareTo` e `cloneObject` coerentes com o novo campo.

### `ia-core-security-service-model/.../LogOperationDetailsDTO.java`

- `calculateDiff()` (L83-137) é o único ponto que instancia `OperationItemDetailsDTO` (L130-135): propagar `logOperation.getType()` como `entityType` em cada item criado.
- Nenhuma alteração em `oldValue`/`newValue` nem no parseamento de `OperationEnum`.

### `ia-core-security-view/.../utils/FieldTranslatorResolver.java` (nova classe)

```java
package com.ia.core.security.view.utils;

public final class FieldTranslatorResolver {
    public static String resolve(String entityType,
                                 String property,
                                 Function<String, String> translator) { ... }
}
```

- Registro estático: `UserDTO.class.getCanonicalName()` → (`CAMPOS`, mapa explícito de campos para chaves de `UserTranslator`); `RoleDTO` → `RoleTranslator`; `PrivilegeDTO` → `PrivilegeTranslator`.
- Normalização: `trim` em `entityType`/`property`; retorna `property` bruto se nulo, vazio, não registrado, se `property` for índice de lista (`"[0]"`, `"[1]"`) ou se `translator` for nulo/retornar nulo, vazio ou a própria chave.
- Sem reflexão, sem dependência de Spring/Vaadin ou tipos de provedor, Javadoc completo (ADR-014).

### `ia-core-security-view/.../list/OperationItemDetailsListView.java`

- Substituir `addColumn("property").setHeader($(LogOperationTranslator.PROPERTY))` (L30) por `addColumn(item -> FieldTranslatorResolver.resolve(item.getEntityType(), item.getProperty(), this::$)).setKey("property").setHeader($(LogOperationTranslator.PROPERTY))`.
- A chave `"property"` preserva o comportamento do modo Card/ordenação do `ListView`; manter exatamente 3 colunas (contrato asserido em `LogOperationViewsTest.java` L165-174).

## Fallback e Casos Limite

| `entityType` | `property` | Resultado |
|--------------|------------|-----------|
| `...security.service.model.user.UserDTO` | `userName` | `Nome do usuário` (via `UserTranslator.NOME`) |
| `...UserDTO` | `password` | `Senha` (via `UserTranslator.SENHA`) |
| `...role.RoleDTO` | `name` | `Nome` |
| `...privilege.PrivilegeDTO` | `name` | `Nome` |
| `"User"` / `"Usuario"` / `"Tipo"` (legado) ou `null` | `qualquerCoisa` | `qualquerCoisa` |
| qualquer | `[0]` / `[1]` | `[0]` / `[1]` |
| qualquer | campo sem mapeamento | nome bruto do campo |
| qualquer | `translator` nulo ou retorna a chave | nome bruto do campo |

## Referências e Impacto

- `OperationItemDetailsListView.java` L30; `OperationItemDetailsDTO.java` L28-69; `LogOperationDetailsDTO.java` L83-137; `LogOperationDTO.java` L85, L157
- `UserTranslator.java` L112-114; `RoleTranslator.java` L80; `PrivilegeTranslator.java` L81; `LogOperationTranslator.java` L51
- `translations_security_service_model_pt_BR.properties` / `_en.properties` (labels reais; não alterados)
- ADR-003 (Translator), ADR-040 (`CAMPOS`), ADR-014 (Javadoc)
- **Blast radius**: avaliado por `scripts/blast_radius.py`; a adição de `entityType` a DTO público é contrato aditivo, porém o resolver e a view são novos componentes — registrar classificação determinística e aprovação em `state.json.change_tracking.ia-core-log-view-field-translation.blast_radius_gates`.
