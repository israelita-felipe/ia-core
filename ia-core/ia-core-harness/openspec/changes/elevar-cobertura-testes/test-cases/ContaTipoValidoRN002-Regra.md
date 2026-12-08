# Caso de Teste: ContaTipoValidoRN002 - Rule Layer

## Descrição
Testa a regra de negócio CONTA_RN002 que valida o tipo da conta.

## Classe Testada
`com.ia.biblia.service.conta.rules.ContaTipoValidoRN002`

## Classe de Teste
`com.ia.biblia.service.conta.rules.ContaTipoValidoRN002Test`

## Base Test Class
`com.ia.test.CoreBaseUnitTest`

## Tipo de Teste
Unit Test (Rule Layer)

## CDU Referência
CDU099-GerenciarConta

## RN Referência
CONTA_RN002 - ContaTipoValidoRN002

## Cenários

### Cenário 1: Tipo válido BANCARIA
**Dado** uma ContaDTO com tipo BANCARIA
**Quando** valida a regra CONTA_RN002
**Então** o resultado deve ser válido (sem erros)

### Cenário 2: Tipo válido CONTABIL
**Dado** uma ContaDTO com tipo CONTABIL
**Quando** valida a regra CONTA_RN002
**Então** o resultado deve ser válido (sem erros)

### Cenário 3: Tipo nulo
**Dado** uma ContaDTO com tipo nulo
**Quando** valida a regra CONTA_RN002
**Então** deve retornar erro "conta.rule.tipo.valido"

### Cenário 4: DTO nulo
**Dado** um ContaDTO nulo
**Quando** valida a regra CONTA_RN002
**Então** deve retornar erro "conta.rule.tipo.valido"

## Referências
- CDU099-GerenciarConta
- RN/CONTA/README.md#conta_rn002
- ADR-012: Testing Patterns
- ADR-018: Business Rule Chain Pattern
