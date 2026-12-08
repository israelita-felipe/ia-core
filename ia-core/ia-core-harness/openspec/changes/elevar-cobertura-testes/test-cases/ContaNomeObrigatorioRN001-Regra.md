# Caso de Teste: ContaNomeObrigatorioRN001 - Rule Layer

## Descrição
Testa a regra de negócio CONTA_RN001 que valida o nome da conta como obrigatório.

## Classe Testada
`com.ia.biblia.service.conta.rules.ContaNomeObrigatorioRN001`

## Classe de Teste
`com.ia.biblia.service.conta.rules.ContaNomeObrigatorioRN001Test`

## Base Test Class
`com.ia.test.CoreBaseUnitTest`

## Tipo de Teste
Unit Test (Rule Layer)

## CDU Referência
CDU099-GerenciarConta

## RN Referência
CONTA_RN001 - ContaNomeObrigatorioRN001

## Cenários

### Cenário 1: Nome válido
**Dado** uma ContaDTO com nome "Conta Corrente" e tipo BANCARIA
**Quando** valida a regra CONTA_RN001
**Então** o resultado deve ser válido (sem erros)

### Cenário 2: Nome nulo
**Dado** uma ContaDTO com nome nulo
**Quando** valida a regra CONTA_RN001
**Então** deve retornar erro "conta.rule.nome.obrigatorio"

### Cenário 3: Nome vazio
**Dado** uma ContaDTO com nome ""
**Quando** valida a regra CONTA_RN001
**Então** deve retornar erro "conta.rule.nome.obrigatorio"

### Cenário 4: Nome apenas espaços
**Dado** uma ContaDTO com nome "   "
**Quando** valida a regra CONTA_RN001
**Então** deve retornar erro "conta.rule.nome.obrigatorio"

### Cenário 5: DTO nulo
**Dado** um ContaDTO nulo
**Quando** valida a regra CONTA_RN001
**Então** deve retornar erro

## Referências
- CDU099-GerenciarConta
- RN/CONTA/README.md#conta_rn001
- ADR-012: Testing Patterns
- ADR-018: Business Rule Chain Pattern
