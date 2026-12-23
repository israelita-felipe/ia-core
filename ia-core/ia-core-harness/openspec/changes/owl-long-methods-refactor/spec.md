# Spec: Refatoração dos Métodos OWL Longos

## Resumo Executivo

Refatoração interna de quatro métodos OWL com mais de 30 linhas, preservando comportamento por meio de testes de caracterização.

## Escopo

### Incluído
- Testes de caracterização de `DefaultOwlService.addAxioms/checkInferrences`
- Testes de caracterização dos visitors de `OwlAxiomToFatoradoMapper`
- Extração de métodos privados coesos

### Não Incluído
- Alteração de contrato público ou de DTOs
- Troca do reasoner Openllet
- Novas funcionalidades

## Critérios de Aceite
- Os quatro métodos têm 30 linhas ou menos (ou justificativa registrada).
- Testes de caracterização passam antes e depois.
- `./mvnw clean install` e gate Checkstyle verdes.
