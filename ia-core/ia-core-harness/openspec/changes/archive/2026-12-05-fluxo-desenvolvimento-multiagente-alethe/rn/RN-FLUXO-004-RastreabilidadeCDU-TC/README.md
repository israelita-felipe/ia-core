# RN-FLUXO-004: Rastreabilidade Bidirecional CDU ↔ TC

## Identificador
RN-FLUXO-004

## Título
Rastreabilidade Bidirecional entre CDU e TC

## Descrição
Todo Caso de Uso (CDU) aprovado deve ter rastreabilidade bidirecional com o(s) Caso(s) de Teste (TC) correspondente(s), garantindo que cada requisito tenha validação associada e cada teste esteja vinculado a um requisito.

## Regras
- CDU aprovado deve ter pelo menos um TC associado
- TC deve referenciar o CDU de origem
- Rastreabilidade bidirecional CDU ↔ TC deve ser mantida em `docs/use_cases/` e `docs/test_cases/`
- CDU sem TC não pode ser considerado aprovado para o AIUP
- CDU, TC e RN são responsabilidade do AIUP (AI Unified Process) em `docs/`, NÃO do OpenSpec

## Rastreabilidade
- CDU: CDU-FLUXO-003
- Localização: `docs/use_cases/` e `docs/test_cases/` (AIUP)
