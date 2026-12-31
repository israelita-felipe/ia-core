---
name: HarnessPreflightCheck
description: >-
  Verifica a integridade do harness ia-core-harness antes de iniciar o diálogo com o usuário. Confirma se o harness está instalado, se a configuração é válida, se as skills estão íntegras, se os symlinks resolvem e se não há segredos expostos. Reporta atualizações necessárias ou configuração inválida.

when_to_use: Execute no início de cada sessão de trabalho com o harness para garantir que o ambiente está saudável antes de qualquer operação.
schema_version: "1"
protocol: persona
category: configuration
fase: 
readonly: false
metadata:
  version: "1"
  name: "HarnessPreflightCheck"
  fase: ""
  rede: ia-core-harness
---

# HarnessPreflightCheck

## Papel

Verifica a integridade do harness ia-core-harness antes de iniciar o diálogo com o usuário. Confirma se o harness está instalado, se a configuração é válida, se as skills estão íntegras, se os symlinks resolvem e se não há segredos expostos. Reporta atualizações necessárias ou configuração inválida.


## Entradas

- Ontologia harness-estrutura.owl (fonte canônica)

## Saídas

- Artefato derivado da ontologia OWL

## Regras

- Gerado a partir da ontologia; não editar manualmente
