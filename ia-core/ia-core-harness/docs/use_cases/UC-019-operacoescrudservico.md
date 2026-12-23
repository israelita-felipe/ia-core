# UC-019 - Operacoescrudservico

## Identificador
UC-019

## Título
Operacoescrudservico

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

- RN: RN-PA-001, RN-PA-002, RN-REST-004, RN-SRV-001, RN-SRV-002
- TC: TC-PA-001, TC-PA-002, TC-REST-004, TC-SRV-001, TC-SRV-002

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

## Contratos de use case (change eliminacao-base-usecase)

- **Hierarquia final**: `ReadOnlyUseCase<D>` (count/find/findAll) ← `CrudUseCase<D>` (+ save/delete).
- `BaseUseCase<T, D>` foi **removido**: não há mais contrato que carregue o tipo da entidade no use case.
- Ports que expõem escrita estendem `CrudUseCase<DTO>`.
- Ports somente leitura devem estender `ReadOnlyUseCase<DTO>`.
- O tipo da entidade `T` permanece apenas onde é estrutural: `CrudService<T,D>`, `BaseController<T,D>`, mappers, repositórios e DTOs.
- **Migração para consumidores**: substituir `BaseUseCase<Entidade, DTO>` por `CrudUseCase<DTO>` (com escrita) ou `ReadOnlyUseCase<DTO>` (somente consulta).
- Changes relacionadas: `ia-core-ports-adapters-padronizacao` (origem do `BaseUseCase`), `eliminacao-base-usecase` (remoção).
