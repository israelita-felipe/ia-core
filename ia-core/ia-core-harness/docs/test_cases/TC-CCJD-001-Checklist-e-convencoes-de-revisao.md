# TC-CCJD-001-Checklist-e-convencoes-de-revisao

## Identificador
TC-CCJD-001

## Título
Checklist e convencoes de revisao

## CDU Relacionado
UC-092 - Checklist e convencoes de revisao

## RN Relacionada
RN-CCJD-001 - Checklist de revisao padronizado por classe

## Descrição
Verificar que o checklist e as convencoes existem, cobrem todas as regras e sao aplicaveis.

## Pré-condições
- Modulos ia-core-* compilando
- Build do reactor executavel
- Artefatos de revisao disponiveis

## Dados de Teste
- Modulo alvo do grupo 1
- Relatorio de analise do modulo

## Cenários de Teste

### Cenário - Checklist completo
**Dado** o checklist de revisao
**Quando** se procura cada regra CC-001..CC-010 e JD-001..JD-007
**Então** todas as regras estao presentes com criterio de conclusao

### Cenário - Convencoes de nomenclatura
**Dado** o documento de nomenclatura
**Quando** se consulta o sufixo de cada camada
**Então** classe, metodo, campo e booleano tem convencao definida

### Cenário - Ordem de prioridade
**Dado** a lista de modulos
**Quando** se verifica a ordem
**Então** model, service, security, llm e demais estao ordenados com justificativa

## Cenário de Teste

**Passos:**
1. Executar o script de analise no modulo.
2. Aplicar as correcoes e excecoes do checklist.
3. Executar o build do reactor.

**Resultado Esperado:**
Modulo revisado, relatorio atualizado e build verde.

## Validações Esperadas
- [ ] Checklist cobre CC e JD (RN-CCJD-001)
- [ ] Convencoes por camada/tipo (RN-CCJD-001)
- [ ] Ordem de prioridade documentada (RN-CCJD-001)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-092** e valida a regra de negocio **RN-CCJD-001**.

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
