# TC-CCJD-006-Revisao-dos-modulos-de-LLM

## Identificador
TC-CCJD-006

## Título
Revisao dos modulos de LLM

## CDU Relacionado
UC-097 - Revisao dos modulos de LLM

## RN Relacionada
RN-CCJD-006 - Revisao de modulo com relatorio e build verde

## Descrição
Validar a revisao dos modulos de LLM e a classificacao de classes geradas.

## Pré-condições
- Modulos ia-core-* compilando
- Build do reactor executavel
- Artefatos de revisao disponiveis

## Dados de Teste
- Modulo alvo do grupo 6
- Relatorio de analise do modulo

## Cenários de Teste

### Cenário - Classes geradas
**Dado** o modulo de LLM
**Quando** se listam as classes geradas
**Então** elas estao marcadas e fora da revisao manual

### Cenário - Javadoc
**Dado** as classes publicas de LLM
**Quando** se verifica o idioma
**Então** o javadoc esta em portugues

### Cenário - Build
**Dado** o reactor
**Quando** se executa o build
**Então** compila e passa nos testes

## Cenário de Teste

**Passos:**
1. Executar o script de analise no modulo.
2. Aplicar as correcoes e excecoes do checklist.
3. Executar o build do reactor.

**Resultado Esperado:**
Modulo revisado, relatorio atualizado e build verde.

## Validações Esperadas
- [ ] Relatorios LLM (RN-CCJD-006)
- [ ] Geradas marcadas (RN-CCJD-006)
- [ ] Build verde (RN-CCJD-006)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-097** e valida a regra de negocio **RN-CCJD-006**.

## Resultado Esperado
Todos os cenarios passam e o modulo fica revisado com build verde.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-clean-code-javadoc-review |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
