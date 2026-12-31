# TC-HARNESS-OWL-003 - Rastreabilidade Causal Ontológica

## Fonte
Este caso de teste está baseado no CDU UC-100 e na RN-HARNESS-OWL-003.

## Metadados
| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-100 |
| RN vinculado | HARNESS-OWL-003 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |

## Cenários de Teste

### TC-HARNESS-OWL-003-001: Task OpenSpec referencia CDU/RN/TC

**Cenário:** Verificar que cada task OpenSpec tem referências a artefatos AIUP.

**Pré-condições:**
- Task OpenSpec existente em openspec/changes/<change>/tasks.md
- Artefatos AIUP em docs/use_cases/, docs/business-rules/, docs/test_cases/

**Passos:**
1. Verificar que a task tem referência a CDU (propriedade referenciaCDU)
2. Verificar que a task tem referência a RN (propriedade referenciaRN)
3. Verificar que a task tem referência a TC (propriedade referenciaTC)

**Resultado Esperado:**
- Cada task tem pelo menos uma referência CDU/RN/TC
- Rastreabilidade bidirecional estabelecida

**Referência RN:** HARNESS-OWL-003.1

### TC-HARNESS-OWL-003-002: Arquivo de código vinculado à task

**Cenário:** Verificar que cada arquivo alterado tem indivíduo OWL vinculado à task.

**Pré-condições:**
- Task OpenSpec em andamento
- Arquivos Java alterados na task

**Passos:**
1. Verificar que cada arquivo alterado tem indivíduo OWL
2. Verificar propriedade `alteraArquivo` ligando task ao arquivo
3. Verificar que arquivo+linha está registrado para CONFIRMED

**Resultado Esperado:**
- Indivíduo OWL para cada arquivo alterado
- Propriedade alteraArquivo presente
- Fonte (arquivo+linha) registrada para afirmações CONFIRMED

**Referência RN:** HARNESS-OWL-003.2

### TC-HARNESS-OWL-003-003: Teste mapeia para TC AIUP

**Cenário:** Verificar que cada teste executável mapeia para pelo menos um TC.

**Pré-condições:**
- Teste JUnit 5 existente
- TC AIUP em docs/test_cases/

**Passos:**
1. Verificar propriedade `validaTC` ligando teste ao TC
2. Verificar que não há teste sem TC vinculado

**Resultado Esperado:**
- Cada teste tem pelo menos um TC vinculado
- Nenhum teste órfão sem TC

**Referência RN:** HARNESS-OWL-003.3