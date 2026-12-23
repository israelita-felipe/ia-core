# TC-CCJD-002-Analise-automatizada-de-qualidade

## Identificador
TC-CCJD-002

## Título
Analise automatizada de qualidade

## CDU Relacionado
UC-093 - Analise automatizada de qualidade

## RN Relacionada
RN-CCJD-002 - Checkstyle e script de analise configurados

## Descrição
Executar o Checkstyle e o script de analise e validar que as metricas sao produzidas por modulo.

## Pré-condições
- Modulos ia-core-* compilando
- Build do reactor executavel
- Artefatos de revisao disponiveis

## Dados de Teste
- Modulo alvo do grupo 2
- Relatorio de analise do modulo

## Cenários de Teste

### Cenário - Checkstyle valido
**Dado** a configuracao de Checkstyle
**Quando** se valida o XML
**Então** a configuracao e aceita sem erro

### Cenário - Script em modo texto
**Dado** o script de analise
**Quando** e executado sobre um modulo
**Então** o relatorio textual traz contagens por metrica

### Cenário - Script em JSON
**Dado** o script de analise
**Quando** e executado com --json
**Então** o JSON traz uma entrada por modulo com as metricas

## Cenário de Teste

**Passos:**
1. Executar o script de analise no modulo.
2. Aplicar as correcoes e excecoes do checklist.
3. Executar o build do reactor.

**Resultado Esperado:**
Modulo revisado, relatorio atualizado e build verde.

## Validações Esperadas
- [ ] Checkstyle XML valido (RN-CCJD-002)
- [ ] Saida texto e JSON do analisador (RN-CCJD-002)
- [ ] Metricas por modulo (RN-CCJD-002)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-093** e valida a regra de negocio **RN-CCJD-002**.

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
