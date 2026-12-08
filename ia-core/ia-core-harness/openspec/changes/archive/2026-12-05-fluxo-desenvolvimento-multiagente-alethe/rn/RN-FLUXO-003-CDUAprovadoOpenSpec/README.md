# RN-FLUXO-003: Somente CDU Aprovado Converte para OpenSpec

## Identificador
RN-FLUXO-003

## Título
Somente CDU Aprovado Converte para OpenSpec

## Descrição
Somente Casos de Uso (CDU) que tenham sido revisados e aprovados podem ser convertidos em artefatos OpenSpec.

## Regras
- CDU não aprovado não gera tasks OpenSpec
- Aprovação deve ser registrada no estado-projeto.json
- Gerador OpenSpec deve verificar aprovação antes de gerar

## Rastreabilidade
- CDU: CDU-FLUXO-003
