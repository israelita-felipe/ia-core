# RN-FLUXO-001: Não Modificar Código Durante Exploração

## Identificador
RN-FLUXO-001

## Título
Não Modificar Código Durante Exploração

## Descrição
Durante a fase de exploração, a persona Explorador NÃO deve modificar nenhum arquivo no repositório ia-core. Todas as gravações ficam restritas ao harness e aos artefatos OpenSpec gerados.

## Regras
- Leitura apenas do código existente
- Gravação apenas em `.agents/` do harness
- Nenhuma alteração no código de produção do ia-core

## Rastreabilidade
- CDU: CDU-FLUXO-001
