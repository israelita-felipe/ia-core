# Design

## Context

A exploração completa do repositório `ia-core` (excluindo `target/`, `target.old/`, `node_modules/`, `.git/`, `build/`, `dist/`, `.idea/`, `.mvn/` e `generated/`) em 2026-12-30 encontrou 11 arquivos Java com escapes Unicode literais e/ou `U+FFFD`:

- 487 escapes `\uXXXX`: `\u00e1` (40), `\u00e2` (4), `\u00e3` (162), `\u00e7` (119), `\u00e9` (50), `\u00ea` (14), `\u00ed` (37), `\u00f2` (1), `\u00f3` (23), `\u00f5` (12), `\u00fa` (13), `\u2011` (12).
- 40 `U+FFFD`: 38 em `OwlTool.java` (17 linhas) e 2 em `OwlToolType.java` (1 linha).
- Todos os arquivos decodificam como UTF-8 válido; não há BOM em Java nem mojibake `Ã§`/`Ã£`.
- 5 arquivos são versionados e já estavam comprometidos; 6 pertencem à change ativa `refactor-token-management-controller` (1 modificado + 5 novos não rastreados).
- Ocorrências fora do escopo são intencionais: escapes em `.agents/skills/**/scripts/*.py` (`\ufeff`, `\u00fc`) e em `ia-core-view/src/main/frontend/generated/**` (JS minificado/vendor).

## Goals / Non-Goals

**Goals:**
- Normalizar os 11 arquivos Java para UTF-8 real, sem escapes literais de acentos e sem `U+FFFD`.
- Restaurar corretamente as palavras corrompidas e normalizar `\u2011` para `-`.
- Preservar 100% do comportamento e dos contratos existentes.
- Adicionar validador de regressão no harness com testes.

**Non-Goals:**
- Alterar APIs REST, DTOs, entidades, schema ou lógica de negócio.
- Tocar os escapes intencionais do harness ou de recursos gerados `generated/`.
- Reformatar arquivos, renomear classes ou mudar ADRs.
- Editar os artefatos da change ativa `refactor-token-management-controller`.

## Decisions

1. **Decodificação seletiva dos 11 arquivos Java.**
   - *Decisão:* aplicar transformação somente aos arquivos do inventário, decodificando `\uXXXX` para o caractere UTF-8 correspondente; `\u2011` vira `-` (hífen ASCII) em prosa Javadoc.
   - *Rationale:* evita tocar escapes intencionais em scripts Python do harness e em JS gerado; mantém o diff auditável e mínimo.

2. **Restauração contextual dos `U+FFFD`.**
   - *Decisão:* substituir os pares corrompidos manualmente conforme o contexto: `execu��o` → `execução`, `opera��o` → `operação`, `opera��es` → `operações`, `gen\u00e9rica` → `genérica`. Conferir também `opera��o` em todas as linhas afetadas de `OwlTool.java`.
   - *Rationale:* `U+FFFD` não contém informação suficiente para conversão automática; o contexto é inequívoco em português.

3. **Correção de acento evidente em `JwtUtil.java`.**
   - *Decisão:* `Constr\u00f2i` passa a ser `Constrói` (e não `Constròi`).
   - *Rationale:* é erro de acentuação no Javadoc; corrigir junto evita perpetuar texto incorreto.

4. **Coordenação com a change ativa.**
   - *Decisão:* executar a correção dos arquivos JWT somente após coordenação/estabilização de `refactor-token-management-controller`, sem alterar `proposal.md`/`design.md`/`tasks.md` daquela change.
   - *Rationale:* `TokenManagementController.java` está modificado e 5 arquivos JWT são novos/não rastreados; reescrever antes do término da change ativa pode conflitar com edições em andamento.

5. **Validador preventivo no harness.**
   - *Decisão:* criar `ia-core-harness/scripts/validate_source_encoding.py` que varre fontes Java dos módulos do reactor (e caminhos passados por argumento), ignorando `target/`, `target.old/`, `node_modules/`, `generated/`, `.git/`, `.agents/`, e falha se encontrar `\\u[0-9a-fA-F]{4}` literal ou `U+FFFD`, com `--json` opcional; adicionar `scripts/test_validate_source_encoding.py` com fixtures temporárias (detecção de escape, de `U+FFFD`, arquivo limpo e exclusões).
   - *Rationale:* impede reincidência sem alterar o build do reactor nem tocar escapes intencionais do próprio harness.

## Risks / Trade-offs

- [Conflito com change ativa `refactor-token-management-controller`] → coordenar antes de editar os 6 arquivos JWT; validar diff contra o trabalho em andamento.
- [Restauração incorreta de `U+FFFD`] → revisar o Javadoc resultante de `OwlTool.java`/`OwlToolType.java` e conferir ausência de `�`.
- [Escape em string literal mudar semântica] → em Java `\uXXXX` é traduzido antes do parser, então o valor da string é idêntico; ainda assim compilar e rodar testes de `ia-core-security-service` e `ia-core-rest`.
- [Validador dar falso positivo em builds/gerados] → exclusões explícitas de diretórios e teste cobrindo cada exclusão.

## Migration Plan

1. Registrar baseline/aprovação `HARD` do blast radius e coordenar com a change ativa.
2. Corrigir `OwlToolType.java` e `OwlTool.java` (incluindo `U+FFFD` e `\u2011`).
3. Corrigir `JwtManager.java`, `JwtUtil.java` e `SecuredBaseServiceReadAuditTest.java`.
4. Corrigir os arquivos JWT da change ativa (`TokenManagementController.java` e os 5 novos de `ia-core-security-service`).
5. Validar ausência de escapes/`U+FFFD`, UTF-8 válido, compilação e testes dos módulos afetados.
6. Implementar e testar `validate_source_encoding.py`; executá-lo sobre o repositório.

## Rastreabilidade AIUP

- UC: `docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md`
- RN: `docs/business-rules/RN-ENCODING-001.md`
- TC: `docs/test_cases/TC-ENCODING-001.md`
- ADRs: `ADR-010` (nomenclatura/UTF-8) e `ADR-050` (diretrizes gerais/UTF-8)

## Open Questions

- Nenhuma.
