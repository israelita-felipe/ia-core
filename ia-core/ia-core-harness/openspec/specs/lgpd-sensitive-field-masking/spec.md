# lgpd-sensitive-field-masking Specification

## Purpose

Mascaramento opt-in, por campo, de dados pessoais anotados com `@LgpdPersonalData`, aplicado nas bordas de saída (listagem Vaadin, resposta REST de listagem e JSON da trilha de auditoria) sem alterar o dado persistido, o formulário de edição ou o comportamento de DTOs não anotados.

## Requirements

### Requirement: A anotação LGPD declara a política de mascaramento
`@LgpdPersonalData` MUST expor `mask()` do tipo `MaskType` (`NONE`, `FULL`, `PARTIAL`, `EMAIL`, `DOCUMENT`, `LAST4`) com default `NONE`, preservando o comportamento de todos os usos existentes.

#### Scenario: Anotação sem mask
- **WHEN** um DTO anotado com `@LgpdPersonalData` sem `mask` é exibido em uma listagem
- **THEN** o valor é exibido integralmente, como antes da change

#### Scenario: Anotação com mask
- **WHEN** um campo anotado com `mask = EMAIL` é exibido
- **THEN** `joao@exemplo.com` é exibido como `j***@exemplo.com`

### Requirement: Os algoritmos de mascaramento são determinísticos e seguros
O sistema MUST implementar um algoritmo por `MaskType`, MUST retornar `null` para entrada `null`, MUST cair para `FULL` quando o valor for curto demais para preservar pontas e MUST NOT lançar exceção para entradas de usuário.

#### Scenario: Valor nulo
- **WHEN** o valor do campo é `null`
- **THEN** o resultado é `null`

#### Scenario: Valor curto
- **WHEN** um valor com 2 caracteres usa `PARTIAL`
- **THEN** o resultado é `FULL` (nenhum caractere original exposto)

#### Scenario: Documento
- **WHEN** o valor `12345678901` usa `DOCUMENT`
- **THEN** o resultado preserva apenas os dois últimos dígitos

### Requirement: Listagens Vaadin exibem valores mascarados
Colunas de propriedade do `Grid` cujo campo correspondente no bean está anotado com `mask != NONE` MUST usar um renderer que exibe o valor mascarado; as demais colunas MUST permanecer inalteradas e o valor completo MUST NOT ser enviado ao DOM.

#### Scenario: Coluna anotada
- **WHEN** um `ListView` de um DTO com `email` anotado (`mask = EMAIL`) é renderizado
- **THEN** a coluna `email` exibe o valor mascarado

#### Scenario: Coluna não anotada
- **WHEN** o DTO tem a coluna `id` sem anotação
- **THEN** o `id` é exibido integralmente

### Requirement: Respostas REST de listagem mascaram; detalhe e escrita não
A serialização de respostas de listagem MUST mascarar campos anotados, enquanto respostas de detalhe/edição MUST permanecer completas e requisições de escrita MUST NOT ser mascaradas ou alteradas.

#### Scenario: Listagem REST
- **WHEN** um endpoint de busca retorna uma página de DTOs anotados
- **THEN** os campos com `mask != NONE` aparecem mascarados no JSON

#### Scenario: Detalhe REST
- **WHEN** um endpoint de detalhe retorna um único DTO anotado
- **THEN** os campos aparecem completos para preencher o formulário de edição

#### Scenario: Escrita REST
- **WHEN** um cliente envia um DTO para criação/atualização
- **THEN** os valores enviados são usados como recebidos, sem mascaramento

### Requirement: A trilha de auditoria não guarda valor cru de campo mascarado
A serialização de `oldValue`/`newValue` do `LogOperation` MUST mascarar campos anotados e MUST preservar os demais campos do JSON.

#### Scenario: Log de atualização
- **WHEN** um DTO com `email` (`mask = EMAIL`) e `userCode` (sem mask) é serializado no log
- **THEN** `email` aparece mascarado e `userCode` aparece integral

### Requirement: A resolução de metadados cobre herança e aninhamento
O resolvedor MUST encontrar campos anotados declarados na classe e em superclasses e MUST resolver caminhos aninhados de bean (ex.: `contato.email`), com cache por classe.

#### Scenario: Campo herdado
- **WHEN** o campo anotado é declarado em uma superclasse do DTO
- **THEN** o mascaramento é aplicado no DTO concreto

#### Scenario: Campo aninhado
- **WHEN** a coluna usa o caminho `contato.email` e `ContatoDTO.email` está anotado
- **THEN** o valor exibido é mascarado

### Requirement: O valor mascarado nunca sobrescreve o valor real
O fluxo de escrita MUST NOT persistir um valor mascarado recebido de um cliente no lugar do valor real.

#### Scenario: Reenvio de valor mascarado
- **WHEN** um cliente envia `j***@exemplo.com` em um campo anotado
- **THEN** a validação rejeita ou o valor real existente é preservado; o mascarado nunca é persistido como se fosse o dado
