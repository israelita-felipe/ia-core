# TC-HARNESS-OWL-010 - TDD Red→Green→Refactor com Ontologia

## Fonte
Este caso de teste está baseado no CDU UC-100 e na RN-HARNESS-OWL-010.

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-100 |
| RN vinculado | HARNESS-OWL-010 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-HARNESS-OWL-010-001: TC mapeia para teste executável

**Cenário:** Verificar que cada TC AIUP aplicável mapeia para pelo menos um teste executável.

**Pré-condições:**
- TC AIUP em docs/test_cases/
- Testes JUnit 5 em src/test/java/

**Passos:**
1. Verificar propriedade `validaTC` ligando teste ao TC
2. Verificar que não há TC sem teste vinculado

**Resultado Esperado:**
- Cada TC tem pelo menos um teste executável
- Nenhum TC órfão sem teste

**Referência RN:** HARNESS-OWL-010.1

### TC-HARNESS-OWL-010-002: Ciclo TDD evidenciado

**Cenário:** Verificar que TDD Red→Green→Refactor é seguido.

**Pré-condições:**
- Teste e código de produção
- Histórico de execução de testes

**Passos:**
1. Verificar que teste falhou antes do código (Red)
2. Verificar que teste passou após código (Green)
3. Verificar que código foi refatorado mantendo testes verdes (Refactor)

**Resultado Esperado:**
- Evidência de Red→Green→Refactor
- Nenhum teste pulado sem justificativa

**Referência RN:** HARNESS-OWL-010.2

### TC-HARNESS-OWL-010-003: Cobertura mínima 85%

**Cenário:** Verificar que cobertura de testes atinge mínimo 85%.

**Pré-condições:**
- Relatório JaCoCo gerado
- Módulo com testes executados

**Passos:**
1. Executar mvn verify jacoco:report
2. Verificar cobertura de linhas, branches e condições
3. Verificar que está >= 85%

**Resultado Esperado:**
- Cobertura >= 85%
- Critical paths 100%

**Referência RN:** HARNESS-OWL-010.4