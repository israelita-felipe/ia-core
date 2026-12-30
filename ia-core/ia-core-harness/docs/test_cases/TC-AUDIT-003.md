# TC-AUDIT-003

## Identificador
TC-AUDIT-003

## Título
Tradução de campos na view de detalhes do log

## CDU Relacionado
UC-113 - Tradução de Campos na View de Detalhes do Log de Operação

## RN Relacionada
RN-AUDIT-003 - Exibição de campos traduzidos na auditoria

## Descrição
Verificar que a coluna "property" exibe o label traduzido para DTOs registrados e mantém fallback para o nome bruto quando não há tradução, preservando 3 colunas e o cabeçalho traduzido. A resolução usa `FieldTranslatorResolver.resolve(entityType, property, translator)` com a função de tradução da view (`this::$`) e bundles reais (`pt_BR`/`en`).

## Pré-condições
- Módulos `ia-core-security-service-model` e `ia-core-security-view` compilados
- Bundles de tradução `translations_security_service_model_pt_BR.properties` e `_en.properties` carregados via `CoreViewTranslator`

## Dados de Teste
- `entityType = "com.ia.core.security.service.model.user.UserDTO"`, `property = "userName"` → `Nome do usuário` (pt_BR) / `User name` (en)
- `entityType = "com.ia.core.security.service.model.user.UserDTO"`, `property = "password"` → `Senha` (pt_BR) / `Password` (en)
- `entityType = "com.ia.core.security.service.model.user.UserDTO"`, `property = "userCode"` → `Código do usuário` (pt_BR) / `User code` (en)
- `entityType = "com.ia.core.security.service.model.role.RoleDTO"`, `property = "name"` → `Nome` (pt_BR) / `Name` (en)
- `entityType = "com.ia.core.security.service.model.privilege.PrivilegeDTO"`, `property = "name"` → `Nome` (pt_BR) / `Name` (en)
- `entityType = "User"` (legado), `"Usuario"`, `"Tipo"` ou `null`, `property = "qualquerCoisa"` → `qualquerCoisa`
- `property = "unknownField"` em `UserDTO` → `unknownField`
- `property = "[0]"` (leitura de lista) → `"[0]"`

## Cenários de Teste

### Cenário de Sucesso - Campo de UserDTO traduzido
**Dado** um `OperationItemDetailsDTO` com `entityType` de `UserDTO` e `property = "userName"`
**Quando** `FieldTranslatorResolver.resolve(entityType, property, translator)` é invocado com `CoreViewTranslator` real em pt_BR
**Então** o label traduzido `Nome do usuário` é retornado

### Cenário de Sucesso - Tradução em inglês
**Dado** um `OperationItemDetailsDTO` com `entityType` de `UserDTO` e `property = "password"`
**Quando** `FieldTranslatorResolver.resolve(entityType, property, translator)` é invocado com `CoreViewTranslator` real em en
**Então** o label traduzido `Password` é retornado

### Cenário de Sucesso - Propagação do entityType
**Dado** um `LogOperationDTO` com `type = "com.ia.core.security.service.model.user.UserDTO"` e `oldValue`/`newValue` preenchidos
**Quando** `LogOperationDetailsDTO.calculateDiff()` é executado
**Então** cada `OperationItemDetailsDTO` gerado contém o `entityType` propagado para CREATE/UPDATE/DELETE/READ
**E** o construtor de 3 argumentos preserva `entityType = null`

### Cenário de Sucesso - Fallback sem tradução
**Dado** um `entityType` desconhecido/legado, `property` sem mapeamento, `translator` nulo ou que devolve a própria chave
**Quando** `FieldTranslatorResolver.resolve(entityType, property, translator)` é invocado
**Então** o próprio nome bruto da propriedade é retornado

### Cenário de Sucesso - View de detalhes
**Dado** a `OperationItemDetailsListView` com itens de domínios registrados e não registrados
**Quando** a view é renderizada com `I18NProvider` apoiado em `CoreViewTranslator` e a coluna "property" resolve os valores
**Então** a coluna "property" exibe labels traduzidos quando disponíveis e nomes brutos em fallback
**E** a view mantém exatamente 3 colunas com cabeçalho `$(LogOperationTranslator.PROPERTY)` e chave `"property"`

## Validações Esperadas
- [ ] `OperationItemDetailsDTO` expõe `entityType` preservando o construtor de 3 argumentos e `CAMPOS.ENTITY_TYPE` (RN-AUDIT-003)
- [ ] `LogOperationDetailsDTO.calculateDiff()` propaga `entityType` em CREATE/UPDATE/DELETE/READ (RN-AUDIT-003)
- [ ] `UserDTO`, `RoleDTO` e `PrivilegeDTO` são resolvidos com seus Translators em `pt_BR` e `en` (RN-AUDIT-003)
- [ ] Fallback retorna `property` bruto para DTO desconhecido/legado, campo sem mapeamento, `translator` nulo/chave e índice de lista (RN-AUDIT-003)
- [ ] `OperationItemDetailsListView` usa `this::$`, mantém 3 colunas e chave `"property"` (RN-AUDIT-003)
- [ ] Testes unitários e de view passando com cobertura mínima de 85% (RN-AUDIT-003)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-113** e valida a regra de negócio **RN-AUDIT-003**.

## Nível de confiança
🟢 CONFIRMED (implementação e testes validados)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.1 |
| Módulo | ia-core-security-service-model, ia-core-security-view |
| Linked OpenSpec change | ia-core-log-view-field-translation |
