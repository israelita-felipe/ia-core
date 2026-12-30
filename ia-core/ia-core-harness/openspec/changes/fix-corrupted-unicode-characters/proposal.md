# Proposal: Correção de caracteres Unicode inválidos em fontes Java

## Why

A exploração do repositório `ia-core` encontrou **11 arquivos-fonte Java** em 5 módulos com caracteres inválidos para leitura e manutenção:

- **487 ocorrências de escapes Unicode literais** `\uXXXX` (ex.: `\u00e7\u00e3` em vez de `çã`), incluindo acentos do português e 12 ocorrências de `\u2011` (hífen não separável) em `OwlTool.java`.
- **40 ocorrências do caractere de substituição `U+FFFD` (`�`)** em `OwlTool.java` (38) e `OwlToolType.java` (2), corrompendo palavras como `execu��o` e `opera��es`.
- **1 acento incorreto** em `JwtUtil.java` (`Constr\u00f2i` → `Constrói`).

O código Java compila porque o compilador processa `\uXXXX` na tradução lexical, mas o texto-fonte fica ilegível, quebra busca/diff/revisão, contraria o padrão UTF-8 real exigido pelos ADRs 010 e 050 e o `.editorconfig` (`charset = utf-8`). Os `U+FFFD` são perda real de informação nos comentários/Javadoc.

A varredura geral não encontrou arquivos com UTF-8 inválido, BOM inesperado em Java nem mojibake do tipo `Ã§`/`Ã£`. Também foram identificados e **excluídos do escopo** escapes intencionais:

- `.agents/skills/**/scripts/*.py` do harness (`\ufeff` para BOM e `\u00fc` em nome de fixture de teste);
- recursos gerados em `ia-core-view/src/main/frontend/generated/**` (JavaScript minificado/vendor com escapes intencionais);
- diretórios de build `target/`, `target.old/` e `node_modules/`.

## What Changes

- Normalizar os 11 arquivos Java afetados para UTF-8 com caracteres acentuados reais em comentários, Javadoc e literais de string, sem alterar comportamento, assinaturas, contratos REST ou entidades.
- Restaurar as palavras corrompidas por `U+FFFD` em `OwlTool.java` e `OwlToolType.java` a partir do contexto (`execução`, `operação`, `operações`, `genérica`).
- Substituir as 12 ocorrências de `\u2011` (hífen não separável) em `OwlTool.java` por hífen ASCII `-` em prosa Javadoc.
- Corrigir `Constr\u00f2i` para `Constrói` em `JwtUtil.java`.
- Adicionar validação preventiva no harness (`scripts/validate_source_encoding.py` + teste) que falha ao encontrar escape `\uXXXX` literal ou `U+FFFD` em fontes Java mantidas, ignorando diretórios gerados/build e escapes intencionais do próprio harness.
- Coordenar a correção dos arquivos JWT com a change ativa `refactor-token-management-controller`, que já modificou/criou 6 dos 11 arquivos, sem editar os artefatos dessa change.

## Capabilities

### New Capabilities
- (none)

### Modified Capabilities
- (none — correção interna de encoding/legibilidade, sem alteração de comportamento ou requisito funcional; `skip_specs: true`)

Rastreabilidade canônica: `docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md`, `docs/business-rules/RN-ENCODING-001.md`, `docs/test_cases/TC-ENCODING-001.md` e ADRs `ADR-010` (nomenclatura/UTF-8) e `ADR-050` (diretrizes gerais, UTF-8).

## Inventário

| Módulo | Arquivo | Escapes `\uXXXX` | `U+FFFD` | Observação |
|--------|---------|-----------------:|---------:|------------|
| `ia-core-llm-model` | `OwlToolType.java` | 48 | 2 | `opera��es` |
| `ia-core-llm-service` | `OwlTool.java` | 139 (12 × `\u2011`) | 38 | 17 linhas afetadas |
| `ia-core-security-service-model` | `JwtManager.java` | 13 | 0 | Javadoc |
| `ia-core-security-service-model` | `JwtUtil.java` | 89 | 0 | inclui `Constr\u00f2i` |
| `ia-core-security-service` | `JwtTokenManagementService.java` | 50 | 0 | novo, change ativa |
| `ia-core-security-service` | `JwtTokenManagementUseCase.java` | 15 | 0 | novo, change ativa |
| `ia-core-security-service` | `JwtTokenRecordRepositoryAdapter.java` | 8 | 0 | novo, change ativa |
| `ia-core-security-service` | `JwtTokenServiceConfig.java` | 51 | 0 | novo, change ativa |
| `ia-core-security-service` | `JwtTokenRecordRepositoryPort.java` | 7 | 0 | novo, change ativa |
| `ia-core-security-service` (teste) | `SecuredBaseServiceReadAuditTest.java` | 37 | 0 | comentários e `@DisplayName` |
| `ia-core-rest` | `TokenManagementController.java` | 30 | 0 | modificado, change ativa |

**Total:** 11 arquivos, 487 escapes literais, 40 `U+FFFD`.

## Impact

- Código afetado: os 11 arquivos acima (somente comentários/Javadoc/literais; nenhum identificador ou assinatura).
- APIs REST, DTOs, entidades e schema: sem alteração.
- Dependências e build: sem novas dependências; compilação/testes dos 5 módulos afetados devem permanecer verdes.
- Harness: novo script de validação preventiva e respectivo teste.
- Riscos: sobreposição com a change ativa `refactor-token-management-controller` nos arquivos JWT; a implementação deve ser coordenada para evitar conflito ou sobrescrita de trabalho em andamento.
- Blast radius esperado: `HARD` (referências a JWT/segurança e a artefatos de governança); exige aprovação humana explícita antes da implementação.
