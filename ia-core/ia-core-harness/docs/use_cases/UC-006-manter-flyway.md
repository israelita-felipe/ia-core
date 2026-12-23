# UC-006 - Manter Flyway

## Identificador
UC-006

## Título
Manter Flyway

## Descrição
Caso de uso migrado do CDU original. Consulte a fonte para detalhes completos.

## Rastreabilidade
- Fonte: CDU original migrado para padrão AIUP
- Artefato OpenSpec: corresponde a change de implementação
- Documento AUP: este arquivo

## Atores
- Usuário Final

## Pré-condições
- Sistema em execução

## Pós-condições
- Caso de uso executado com sucesso

---
*Este documento segue o padrão AI Unified Process (AIUP).*

## Rastreabilidade complementar (ia-core-ports-adapters-padronizacao)

- RN: RN-FLYWAY-001
- TC: TC-FLYWAY-001

## Objetivo
Caso de uso migrado do CDU original. Consulte a fonte para detalhes completos.

## Fluxo principal
1. O ator inicia a operação do caso de uso
2. O sistema valida os dados e as regras de negócio aplicáveis
3. O sistema executa a operação na camada de serviço
4. O sistema retorna o resultado ao ator

## Fluxos alternativos
- AF-1: dados inválidos - o sistema informa o erro e mantém o estado anterior.
- AF-2: operação não autorizada - o sistema nega a execução e registra a tentativa.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
