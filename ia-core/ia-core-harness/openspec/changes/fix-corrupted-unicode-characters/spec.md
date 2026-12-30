# Spec: Correção de caracteres Unicode inválidos em fontes Java

## Contexto

Change de correção interna (`skip_specs: true`). A rastreabilidade AIUP usa `UC-117`, `RN-ENCODING-001` e `TC-ENCODING-001`; o padrão de codificação vem de `ADR-010` e `ADR-050` (UTF-8 / RFC 3629) e do `.editorconfig` do repositório.

## Requisitos de Construção

### R-UNICODE-01 — Sem escapes Unicode literais em Java mantido

Os arquivos Java no escopo MUST conter caracteres UTF-8 reais em comentários, Javadoc e literais de string, sem sequências literais `\uXXXX` para acentos; `\u2011` MUST ser normalizado para hífen ASCII `-`.

#### Scenario: Varredura dos arquivos corrigidos
- **GIVEN** os 11 arquivos Java do inventário
- **WHEN** eles são varridos por `\\u[0-9a-fA-F]{4}`
- **THEN** nenhuma ocorrência permanece

### R-UNICODE-02 — Sem caracteres de substituição

Nenhum arquivo-fonte Java mantido MUST conter `U+FFFD` (`�`); as palavras corrompidas em `OwlTool.java` e `OwlToolType.java` MUST ser restauradas conforme o contexto (`execução`, `operação`, `operações`, `genérica`).

#### Scenario: Restauração de texto corrompido
- **GIVEN** os arquivos `OwlTool.java` e `OwlToolType.java` normalizados
- **WHEN** o conteúdo é inspecionado
- **THEN** não há `U+FFFD` e o Javadoc está legível em português

### R-UNICODE-03 — Comportamento preservado

A correção MUST limitar-se a comentários, Javadoc e literais de string, sem alterar assinaturas, nomes de identificadores, contratos REST, DTOs, entidades ou comportamento em runtime.

#### Scenario: Build e testes sem regressão
- **GIVEN** os módulos `ia-core-llm-model`, `ia-core-llm-service`, `ia-core-security-service-model`, `ia-core-security-service` e `ia-core-rest`
- **WHEN** a compilação e as suítes de teste afetadas são executadas
- **THEN** não há erro de compilação nem regressão de testes

### R-UNICODE-04 — Prevenção de reincidência

O harness MUST oferecer um validador que detecte `\uXXXX` literal e `U+FFFD` em fontes Java mantidas e retorne código diferente de zero, excluindo `target/`, `target.old/`, `node_modules/`, `generated/` e os escapes intencionais do harness.

#### Scenario: Regressão detectada
- **GIVEN** um arquivo Java de fixture com `\u00e7` ou `U+FFFD`
- **WHEN** o validador é executado
- **THEN** ele reporta o arquivo/linha e falha
