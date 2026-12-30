# Spec: Traducao de campo (field) na view de log de operacao

## Objetivo

Permitir que a coluna "property" da `OperationItemDetailsListView` exiba o label traduzido do campo, resolvido a partir do DTO correspondente (usando `CAMPOS` e o Translator do dominio), em vez do nome bruto da propriedade.

## Estado Atual

`OperationItemDetailsDTO.property` armazena o nome bruto do campo (ex: `password`, `userName`, `userCode`). A `OperationItemDetailsListView` exibe esse valor diretamente na coluna "property":

```java
addColumn("property").setHeader($(LogOperationTranslator.PROPERTY));
```

Nao ha resolucao de traducao: o usuario ve nomes tecnicos de campos.

## Comportamento Desejado

A coluna "property" deve exibir o label traduzido do campo, resolvido a partir do DTO de origem da operacao de log. Exemplos com os bundles reais (`translations_security_service_model_pt_BR.properties` / `_en.properties`):

| DTO (`entityType` canonico) | Nome bruto (property) | Chave do Translator | Label pt_BR | Label en |
|-----------------------------|-----------------------|---------------------|-------------|----------|
| `UserDTO` | `userName` | `user.userName` | `Nome do usuário` | `User name` |
| `UserDTO` | `userCode` | `user.userCode` | `Código do usuário` | `User code` |
| `UserDTO` | `password` | `user.password` | `Senha` | `Password` |
| `UserDTO` | `enabled` | `user.enabled` | `Habilitado` | `Enabled` |
| `UserDTO` | `accountNotExpired` | `user.accountNotExpired` | `Conta não expirada` | `Account not expired` |
| `UserDTO` | `accountNotLocked` | `user.accountNotLocked` | `Conta não bloqueada` | `Account not locked` |
| `UserDTO` | `credentialsNotExpired` | `user.credentialsNotExpired` | `Senha não expirada` | `Credentials not expired` |
| `RoleDTO` | `name` | `role.name` | `Nome` | `Name` |
| `RoleDTO` | `users` | `role.users` | `Usuários` | `Users` |
| `RoleDTO` | `privileges` | `role.privileges` | `Privilégios` | `Privileges` |
| `PrivilegeDTO` | `name` | `privilege.name` | `Nome` | `Name` |
| `PrivilegeDTO` | `type` | `privilege.type` | `Tipo` | `Type` |
| `PrivilegeDTO` | `values` | `privilege.values` | `Valores` | `Values` |

## Mecanismo de Resolucao

### 1. Identificacao do DTO de origem

O `LogOperationDTO.type` (ou `entityType`) contem o nome canonico da classe do DTO auditada. Esse valor e propagado por `LogOperationDetailsDTO.calculateDiff()` para cada `OperationItemDetailsDTO` gerado.

### 2. Resolucao da traducao

Cada dominio tem seu Translator de constantes (`UserTranslator`, `RoleTranslator`, `PrivilegeTranslator`), com as chaves de i18n de cada campo. O resolvedor recebe a funcao de traducao (`Function<String, String>`) que encapsula o `HasTranslator.$()` da view (`this::$`), mantendo o provedor `I18NProvider`/`Translator` ativo e permitindo testes com `CoreViewTranslator` real.

### 3. Mapeamento explicito de propriedade para chave de traducao

Os nomes das constantes `CAMPOS` (ADR-040) nao coincidem com as chaves dos Translators; o mapa e explicito e estatico por `entityType` canonico, sem reflexao e sem inferencia por convencao textual.

### 4. Componente de resolucao

`FieldTranslatorResolver` recebe:

1. `entityType`: nome canonico da classe do DTO (ex.: `com.ia.core.security.service.model.user.UserDTO`).
2. `property`: nome bruto da propriedade (ex.: `userName`).
3. `translator`: funcao que recebe a chave de i18n e devolve o label localizado (`Function<String, String>`), tipicamente `this::$`.

Retorna o label traduzido ou, quando nao houver mapeamento/traducao valida, o proprio nome bruto.

## Interface Proposta

### FieldTranslatorResolver (nova classe)

```java
package com.ia.core.security.view.utils;

public final class FieldTranslatorResolver {
    /**
     * Resolve o label traduzido para uma propriedade de um DTO.
     *
     * @param entityType nome canonico da classe do DTO (ex: "com.ia.core.security.service.model.user.UserDTO")
     * @param property nome bruto da propriedade (ex: "userName")
     * @param translator funcao de traducao de chave i18n para label
     * @return label traduzido ou o proprio nome bruto se nao houver traducao
     */
    public static String resolve(String entityType,
                                 String property,
                                 Function<String, String> translator) { ... }
}
```

### Integracao em `OperationItemDetailsListView`

```java
addColumn(item -> FieldTranslatorResolver.resolve(item.getEntityType(), item.getProperty(), this::$))
    .setKey("property")
    .setHeader($(LogOperationTranslator.PROPERTY));
```

Requer que `OperationItemDetailsDTO` exponha o `entityType`.

## Rastreabilidade AIUP

- UC: UC-113 (Tradução de Campos na View de Detalhes do Log de Operação)
- RN: RN-AUDIT-003 (exibição de campos traduzidos na auditoria)
- TC: TC-AUDIT-003 (verificação de labels traduzidos na view de detalhes)

## Referencias

- `OperationItemDetailsListView.java` linha 30
- `OperationItemDetailsDTO.java` campo `property`
- `LogOperationDTO.type`
- `UserTranslator`, `RoleTranslator`, `PrivilegeTranslator`
- `translations_security_service_model_pt_BR.properties`, `translations_security_service_model_en.properties`
- ADR-003: Translator para i18n
- ADR-040: DTO campos constants
