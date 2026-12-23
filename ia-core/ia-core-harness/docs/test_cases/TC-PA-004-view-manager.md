# TC-PA-004-view-manager

## Identificador
TC-PA-004

## Título
View manager - conformidade de portas e adapters

## CDU Relacionado
UC-015 - docs/use_cases/UC-015-manter-security.md

## RN Relacionada
RN-PA-004 - docs/business-rules/RN-PA-004-view-manager.md

## Descrição
Valida view manager na camada de servico e de view: consumo de portas, adapters e ausencia de dependencias de infraestrutura no dominio.

## Pré-condições
- Modulos ia-core-* compilando
- Change ia-core-ports-adapters-padronizacao em implementacao

## Dados de Teste
- Porta/adapter do dominio PA
- Service que consome a porta
- Manager da view correspondente

## Cenários de Teste

### Cenário de Sucesso - Porta expõe o comportamento
**Dado** a porta de view manager
**Quando** o service solicita a operação
**Então** o adapter responde pelo contrato

### Cenário de Sucesso - Dependência inward
**Dado** o service de view manager
**Quando** se inspecionam as dependências
**Então** nenhuma classe de infraestrutura é importada

### Cenário de Exceção - View manager implementa UseCase
**Dado** o manager da view
**Quando** se inspeciona a declaração
**Então** ele consome o UseCase em vez de implementá-lo

## Cenário de Teste

**Passos:**
1. Executar os testes do módulo.
2. Executar o teste ArchUnit de dependência.

**Resultado Esperado:**
Comportamento validado e dependências apontando para dentro.

## Validações Esperadas
- [ ] Porta consumida pelo service (RN-PA-004)
- [ ] Sem import de infraestrutura no domínio (RN-PA-004)
- [ ] View manager consome UseCase (RN-PA-004)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-015** e valida a regra de negocio **RN-PA-004**.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |

## Rastreabilidade complementar

- CDU: UC-003, UC-011, UC-018
