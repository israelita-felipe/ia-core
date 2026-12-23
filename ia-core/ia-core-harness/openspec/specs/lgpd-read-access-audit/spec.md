# lgpd-read-access-audit Specification

## Purpose

Registrar acesso de leitura de dados pessoais em `LgpdAuditAccess` (operação `READ`) para DTOs auditáveis por LGPD, cobrindo listagem de página e visualização de item, sem alterar o resultado da leitura, em transação própria e com guardas contra recursão e autoauditoria.

## Requirements

### Requirement: A listagem de DTO auditável gera registro de acesso
Quando `ListSecuredBaseService.findAll` retorna uma página de um DTO anotado com `@LgpdPersonalData` ou `@LgpdLegalBasis`, o sistema MUST gravar um `LgpdAuditAccess` com `operacao=READ`, `dataAffected` contendo os ids retornados (limitados) e o total da página.

#### Scenario: Listagem de usuário
- **WHEN** um usuário autenticado lista a página de `UserDTO` (anotado)
- **THEN** um registro READ é gravado com `userId` do usuário, `dataAffected="ids=[...] total=N"` e `executionContext` da listagem

#### Scenario: Listagem vazia
- **WHEN** a listagem retorna página vazia de um DTO anotado
- **THEN** o registro READ é gravado com `total=0` e lista de ids vazia

#### Scenario: DTO não anotado
- **WHEN** a listagem retorna um DTO sem anotações LGPD
- **THEN** nenhum registro LGPD é gravado

### Requirement: A visualização de item gera registro de acesso
Quando `FindSecuredBaseService.find(id)` retorna um DTO anotado, o sistema MUST gravar um `LgpdAuditAccess` com `operacao=READ` e `dataAffected="id=<id>"`.

#### Scenario: Item visualizado
- **WHEN** um usuário visualiza o item 99 de um DTO anotado
- **THEN** um registro READ é gravado com `id=99`

#### Scenario: Item inexistente
- **WHEN** `find` não encontra o item
- **THEN** nenhum registro de acesso ao item é gravado

### Requirement: A auditoria não altera o resultado da leitura
O valor retornado por `find`/`findAll` MUST ser idêntico ao retornado sem auditoria, independentemente do sucesso ou falha da gravação.

#### Scenario: Falha em modo LOG
- **WHEN** a gravação da auditoria falha com `failure-mode=LOG`
- **THEN** a leitura retorna normalmente e o erro é registrado em log/métrica

#### Scenario: Falha em modo FAIL
- **WHEN** a gravação falha com `failure-mode=FAIL`
- **THEN** a leitura falha com exceção e nenhum resultado parcial é retornado

### Requirement: A escrita de auditoria ocorre em transação própria
A gravação do registro de leitura MUST ocorrer em transação `REQUIRES_NEW`, fora da transação read-only da consulta.

#### Scenario: Consulta read-only
- **WHEN** `findAll` executa dentro de `@TransactionalReadOnly`
- **THEN** o registro READ é persistido e commitado mesmo que a transação de leitura seja somente leitura

### Requirement: As guardas evitam recursão e autoauditoria
O sistema MUST auditar apenas a chamada de leitura mais externa, MUST deduplicar a mesma leitura na mesma requisição e MUST excluir por padrão os tipos da infraestrutura de auditoria.

#### Scenario: Serviço aninhado
- **WHEN** um serviço seguro chama outro serviço seguro durante a mesma leitura
- **THEN** apenas a leitura externa gera registro

#### Scenario: Listagem da auditoria
- **WHEN** a tela de auditoria lista `LgpdAuditAccessDTO`
- **THEN** nenhum novo registro READ é gerado (exclusão padrão), evitando loop

### Requirement: A auditoria de leitura é configurável
O sistema MUST expor `ia-core.lgpd.audit.read.enabled` (default `true`), `failure-mode` (`LOG` default), `max-ids` (default `50`) e `excluded-types`, e desligá-la MUST restaurar o comportamento anterior.

#### Scenario: Desligada
- **WHEN** `ia-core.lgpd.audit.read.enabled=false`
- **THEN** nenhuma leitura gera registro LGPD READ

#### Scenario: Limite de ids
- **WHEN** a página tem mais itens que `max-ids`
- **THEN** `dataAffected` contém no máximo `max-ids` ids, o total real e respeita o tamanho máximo do campo

### Requirement: O registro não contém valores pessoais
`dataAffected` MUST conter apenas ids e contagem; nenhum valor de campo do DTO pode ser gravado.

#### Scenario: DTO com e-mail e senha
- **WHEN** a listagem retorna DTOs com e-mail e senha
- **THEN** o registro READ contém apenas ids/total, nunca e-mail ou senha
