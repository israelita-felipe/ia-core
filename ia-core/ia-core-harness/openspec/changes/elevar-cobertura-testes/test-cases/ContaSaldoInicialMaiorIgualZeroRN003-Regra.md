# Caso de Teste: ContaSaldoInicialMaiorIgualZeroRN003 - Rule Layer

## Descrição
Testa a regra de negócio CONTA_RN003 que valida o saldo inicial da conta.

## Classe Testada
`com.ia.biblia.service.conta.rules.ContaSaldoInicialMaiorIgualZeroRN003`

## Classe de Teste
`com.ia.biblia.service.conta.rules.ContaSaldoInicialMaiorIgualZeroRN003Test`

## Base Test Class
`com.ia.test.CoreBaseUnitTest`

## Tipo de Teste
Unit Test (Rule Layer)

## CDU Referência
CDU099-GerenciarConta

## RN Referência
CONTA_RN003 - ContaSaldoInicialMaiorIgualZeroRN003

## Cenários

### Cenário 1: Saldo inicial zero
**Dado** uma ContaDTO com saldoInicial = 0
**Quando** valida a regra CONTA_RN003
**Então** o resultado deve ser válido (sem erros)

### Cenário 2: Saldo inicial positivo
**Dado** uma ContaDTO com saldoInicial > 0
**Quando** valida a regra CONTA_RN003
**Então** o resultado deve ser válido (sem erros)

### Cenário 3: Saldo inicial negativo
**Dado** uma ContaDTO com saldoInicial < 0
**Quando** valida a regra CONTA_RN003
**Então** deve retornar erro "conta.rule.saldo.inicial.maior.igual.zero"

### Cenário 4: Saldo inicial não informado (nulo)
**Dado** uma ContaDTO com saldoInicial nulo
**Quando** valida a regra CONTA_RN003
**Então** a regra é ignorada (sem erros)

## Referências
- CDU099-GerenciarConta
- RN/CONTA/README.md#conta_rn003
- ADR-012: Testing Patterns
- ADR-018: Business Rule Chain Pattern
