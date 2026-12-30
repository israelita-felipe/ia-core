# audit-view-field-translation Specification

## Purpose

Permite que a view de detalhes da auditoria apresente nomes de campos compreensíveis e localizados, resolvidos a partir do DTO de origem da operação registrada, sem alterar o armazenamento nem a serialização dos valores auditados.

## Requirements

### Requirement: Propagação do tipo do DTO para itens de diff
O sistema SHALL propagar `LogOperationDTO.type` como `entityType` para cada `OperationItemDetailsDTO` produzido por `LogOperationDetailsDTO.calculateDiff()`, preservando o construtor existente de 3 argumentos do DTO de detalhe.

#### Scenario: Diff de operação com tipo canônico
- **WHEN** `LogOperationDetailsDTO` calcula o diff de um `LogOperationDTO` com `type = "com.ia.core.security.service.model.user.UserDTO"`
- **THEN** cada `OperationItemDetailsDTO` gerado expõe esse `entityType`

#### Scenario: Compatibilidade de construtor
- **WHEN** código existente instancia `OperationItemDetailsDTO` com `property`, `oldValue` e `newValue`
- **THEN** a instância continua válida com `entityType` nulo

### Requirement: Resolução de label traduzido de propriedade
O sistema SHALL resolver o rótulo traduzido de `property` a partir de um mapa explícito entre `entityType`, constantes `CAMPOS` do DTO e chaves do Translator do domínio, suportando ao menos `UserDTO`, `RoleDTO` e `PrivilegeDTO`.

#### Scenario: Campo de UserDTO registrado
- **WHEN** `entityType` é `com.ia.core.security.service.model.user.UserDTO` e `property` é `userName`
- **THEN** a view exibe o label traduzido correspondente a `UserTranslator.NOME` (ex.: "Nome do Usuario")

#### Scenario: Campo de RoleDTO ou PrivilegeDTO registrado
- **WHEN** `entityType` é `RoleDTO` ou `PrivilegeDTO` e `property` é `name`
- **THEN** a view exibe o label traduzido correspondente a `RoleTranslator.NOME` ou `PrivilegeTranslator.NOME` (ex.: "Nome")

### Requirement: Fallback determinístico sem tradução
O sistema SHALL retornar o próprio nome bruto de `property` quando `entityType` for nulo ou desconhecido, quando não houver mapeamento de tradução para a propriedade ou quando `property` representar um índice de leitura de lista.

#### Scenario: Tipo legado ou desconhecido
- **WHEN** `entityType` é `"User"`, `"Usuario"` ou nulo e `property` é `"qualquerCoisa"`
- **THEN** a view exibe `"qualquerCoisa"`

#### Scenario: Índice de leitura de lista
- **WHEN** `property` é `"[0]"` ou `"[1]"`
- **THEN** a view exibe o índice bruto sem tentar tradução

### Requirement: Contrato visual da coluna de propriedade
A view de detalhes SHALL manter exatamente 3 colunas (`property`, `oldValue`, `newValue`) e o cabeçalho traduzido via `LogOperationTranslator.PROPERTY` ao resolver labels.

#### Scenario: Renderização da lista de itens de diff
- **WHEN** a `OperationItemDetailsListView` renderiza itens registrados e não registrados
- **THEN** labels traduzidos e nomes brutos coexistem nas 3 colunas existentes
