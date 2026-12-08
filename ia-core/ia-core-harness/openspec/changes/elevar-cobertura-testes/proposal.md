# Proposal: Elevar Cobertura de Testes (Esforço Dedicado por Módulo)

## Why

O gate JaCoCo do ADR-012 exige 85% de cobertura de LINHAS e BRANCHES (BUNDLE) e está vermelho.
Medição atual (2026-10-06, `./mvnw -o verify`):

| Módulo | LINE | BRANCH | Gate |
|--------|------|--------|------|
| biblia-model | 13 classes analisadas | — | ✅ PASS (escopo `*/converter/**`) |
| biblia-grammar | 0 classes (ANTLR excluído) | — | ✅ PASS |
| biblia-service-model | 2 classes analisadas | — | ✅ PASS (escopo `util/**` + `EventoOcorrencia`) |
| **biblia-service** | **44,4% (4068/9163)** | **36,2% (904/2500)** | ❌ FAIL |
| biblia-rest / biblia-view / biblia-nlp | não atingido no reator (falha anterior) | | ⏳ pendente |

Alternativa escolhida (**c**): esforço dedicado de escrita de testes, como mudança grande e separada
por módulo — em vez de excluir mais classes ou reduzir o threshold.

Distribuição das 5095 linhas não cobertas em `biblia-service`:

| Categoria | Classes | Linhas |
|-----------|---------|--------|
| MapperImpl (MapStruct gerado) | 54 | 1981 |
| Rules (regras de negócio) | 60 | 888 |
| ContextProvider | 25 | 572 |
| Specification | 3 | 152 |
| Validator | 22 | 55 |
| Outros (services, configs, jobs) | 137 | 1447 |

## What Changes

- Cria esforço dedicado e separado por módulo para elevar cobertura de testes unitários.
- Prioriza classes puras e determinísticas primeiro: ContextProvider, Rules, Specification, MapperImpl.
- Mantém o gate em 85% (LINE e BRANCH) — nenhum threshold é reduzido.
- Não altera código de produção; só adiciona testes em `src/test/java`.

## Capabilities

### New Capabilities

- `test-coverage/biblia-service`: testes unitários para ContextProviders, Rules, Specifications, Mappers e serviços de baixa cobertura.
- `test-coverage/biblia-rest`: testes para controllers e exception handlers (fase 2).
- `test-coverage/biblia-view`: testes para ViewModels/managers (fase 3).

## Impact

- Apenas `src/test/java` dos módulos; nenhum arquivo de produção é modificado.
- Tempo de execução do surefire cresce proporcionalmente aos testes adicionados.

## Scope Guards

- Não reduz thresholds do JaCoCo.
- Não exclui classes do gate (exceto o já configurado: ANTLR em biblia-grammar, escopos em biblia-model/service-model).
- Não altera ADRs, nem código de produção.

## Acceptance Criteria

- `./mvnw -o verify` verde em todo o reator.
- Cobertura LINE e BRANCH ≥ 85% em biblia-service.
- Testes novos seguem ADR-012 (JUnit 5 + Mockito + AssertJ, nomes em pt-br, `@Nested`/`@DisplayName`).
