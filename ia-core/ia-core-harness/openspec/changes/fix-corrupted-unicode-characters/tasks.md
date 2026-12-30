# Tasks: Correção de caracteres Unicode inválidos em fontes Java

Tasks atômicas para normalizar os 11 arquivos Java identificados na exploração, restaurar caracteres `U+FFFD` e adicionar validação preventiva. Nenhum código-fonte foi alterado nesta fase de planejamento; a implementação só começa após aprovação explícita do blast radius (`HARD`).

## Fase 0 — Baseline e coordenação

- [ ] T-001 Confirmar aprovação humana explícita do blast radius `HARD` registrado em `state.json.change_tracking.fix-corrupted-unicode-characters.blast_radius_gates` e registrar coordenação com a change ativa `refactor-token-management-controller` antes de tocar nos 6 arquivos JWT compartilhados [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: nenhuma
  - Critério de conclusão: `approval.approved=true` registrado em `state.json` e nenhuma edição de código antes dos arquivos da change ativa estabilizarem; lista dos 11 arquivos reproduzível pela varredura.

## Fase 1 — Módulos LLM

- [ ] T-002 Normalizar `ia-core-llm-model/src/main/java/com/ia/core/llm/model/tool/OwlToolType.java`: decodificar 48 escapes `\uXXXX` para UTF-8 real e restaurar o `U+FFFD` de `opera��es` para `operações` [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` e `U+FFFD` no arquivo; Javadoc em português legível; `./mvnw -q -pl ia-core-llm-model -DskipTests compile` verde.
- [ ] T-003 Normalizar `ia-core-llm-service/src/main/java/com/ia/core/llm/service/tool/owl/OwlTool.java`: decodificar 139 escapes, substituir as 12 ocorrências de `\u2011` por `-` e restaurar os 38 `U+FFFD` nas 17 linhas afetadas (`execução`, `operação`, `operações`) [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` e `U+FFFD` no arquivo; nenhum hífen U+2011 restante; `./mvnw -q -pl ia-core-llm-service -am -DskipTests compile` verde.

## Fase 2 — Segurança (arquivos versionados)

- [ ] T-004 Normalizar `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/authentication/JwtManager.java`: decodificar 13 escapes `\uXXXX` em Javadoc para UTF-8 real [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` no arquivo; assinatura e comportamento intactos.
- [ ] T-005 Normalizar `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/authentication/JwtUtil.java`: decodificar 89 escapes `\uXXXX` em Javadoc/comentários e corrigir `Constr\u00f2i` para `Constrói` [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` no arquivo; `./mvnw -q -pl ia-core-security-service-model -DskipTests compile` verde.
- [ ] T-006 Normalizar `ia-core-security-service/src/test/java/com/ia/core/security/service/SecuredBaseServiceReadAuditTest.java`: decodificar 37 escapes `\uXXXX` em comentários e `@DisplayName` para UTF-8 real [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` no arquivo; nomes de teste preservados semanticamente.

## Fase 3 — Segurança (arquivos da change ativa)

- [ ] T-007 Normalizar `ia-core-rest/src/main/java/com/ia/core/rest/control/jwt/TokenManagementController.java`: decodificar 30 escapes `\uXXXX` em Javadoc/comentários após confirmar coordenação com `refactor-token-management-controller` [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` no arquivo; alterações funcionais da change ativa preservadas intactas.
- [ ] T-008 Normalizar `ia-core-security-service/src/main/java/com/ia/core/security/service/jwt/JwtTokenManagementService.java`: decodificar 50 escapes `\uXXXX` para UTF-8 real [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` no arquivo; lógica e assinaturas preservadas.
- [ ] T-009 Normalizar `ia-core-security-service/src/main/java/com/ia/core/security/service/jwt/JwtTokenManagementUseCase.java`: decodificar 15 escapes `\uXXXX` para UTF-8 real [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` no arquivo; contrato da interface preservado.
- [ ] T-010 Normalizar `ia-core-security-service/src/main/java/com/ia/core/security/service/jwt/adapter/JwtTokenRecordRepositoryAdapter.java`: decodificar 8 escapes `\uXXXX` para UTF-8 real [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` no arquivo; comportamento do adapter preservado.
- [ ] T-011 Normalizar `ia-core-security-service/src/main/java/com/ia/core/security/service/jwt/config/JwtTokenServiceConfig.java`: decodificar 51 escapes `\uXXXX` para UTF-8 real [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` no arquivo; configuração e métodos preservados.
- [ ] T-012 Normalizar `ia-core-security-service/src/main/java/com/ia/core/security/service/jwt/port/JwtTokenRecordRepositoryPort.java`: decodificar 7 escapes `\uXXXX` para UTF-8 real [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-001
  - Critério de conclusão: zero matches de `\\u[0-9a-fA-F]{4}` no arquivo; assinatura do port preservada.

## Fase 4 — Validação e prevenção

- [ ] T-013 Verificar nos 11 arquivos a ausência de `\\u[0-9a-fA-F]{4}` e `U+FFFD`, validar que todos permanecem UTF-8 válido e executar `./mvnw -q -pl ia-core-llm-model,ia-core-llm-service,ia-core-security-service-model,ia-core-security-service,ia-core-rest -am test` [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-002, T-003, T-004, T-005, T-006, T-007, T-008, T-009, T-010, T-011, T-012
  - Critério de conclusão: varredura retorna zero ocorrências; todos os arquivos decodificam UTF-8; build e testes verdes sem regressão.
- [ ] T-014 Criar `ia-core-harness/scripts/validate_source_encoding.py` e `scripts/test_validate_source_encoding.py` para detectar `\uXXXX` literal e `U+FFFD` em fontes Java, com exclusões de `target/`, `target.old/`, `node_modules/`, `generated/`, `.git/` e `.agents/`, e executar os testes e o validador sobre o repositório [UC-117] [RN-ENCODING-001] [TC-ENCODING-001] docs/use_cases/UC-117-Normalizacao-De-Caracteres-Unicode-Em-Fontes.md docs/business-rules/RN-ENCODING-001.md docs/test_cases/TC-ENCODING-001.md
  - Depende de: T-013
  - Critério de conclusão: testes do validador passam; execução sobre o repositório retorna sucesso e lista vazia de violações.

## Hierarquia de dependência

```
T-001 → {T-002, T-003, T-004, T-005, T-006, T-007, T-008, T-009, T-010, T-011, T-012}
{T-002..T-012} → T-013 → T-014
```
