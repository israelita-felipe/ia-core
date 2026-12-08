# TC-FLUXO-001: Teste de Exploração de Código

## Identificador
TC-FLUXO-001

## Título
Verificar que o Explorador lê código e gera panorama

## Descrição
Verifica que a persona Explorador consegue ler o código do ia-core e gerar um panorama salvo em state.json.

## Pré-condições
- Repositório ia-core acessível
- Harness instalado

## Passos
1. Executar persona Explorador sobre o ia-core
2. Verificar que `state.json` foi atualizado
3. Verificar que `fase_atual` é "descricao"

## Resultado Esperado
- `state.json` contém `fase_atual: "descricao"`
- Panorama do código está presente no estado

## Rastreabilidade
- CDU: CDU-FLUXO-001
- RN: RN-FLUXO-001
- Artefato de estado: `state.json` (raiz do harness)
- Não é artefato OpenSpec (CDU/TC são do AIUP)
