# TC-PA-002-archunit-compliance

## Identificador
TC-PA-002

## Título
Archunit compliance - conformidade de portas e adapters

## CDU Relacionado
UC-019 - docs/use_cases/UC-019-operacoescrudservico.md

## RN Relacionada
RN-PA-002 - docs/business-rules/RN-PA-002-archunit-compliance.md

## Descrição
Valida archunit compliance na camada de servico e de view: consumo de portas, adapters e ausencia de dependencias de infraestrutura no dominio.

## Pré-condições
- Modulos ia-core-* compilando
- Change ia-core-ports-adapters-padronizacao em implementacao

## Dados de Teste
- Porta/adapter do dominio PA
- Service que consome a porta
- Manager da view correspondente

## Cenários de Teste

### Cenário de Sucesso - Porta expõe o comportamento
**Dado** a porta de archunit compliance
**Quando** o service solicita a operação
**Então** o adapter responde pelo contrato

### Cenário de Sucesso - Dependência inward
**Dado** o service de archunit compliance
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
- [ ] Porta consumida pelo service (RN-PA-002)
- [ ] Sem import de infraestrutura no domínio (RN-PA-002)
- [ ] View manager consome UseCase (RN-PA-002)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-019** e valida a regra de negocio **RN-PA-002**.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |

## Rastreabilidade complementar

- CDU: UC-003, UC-015, UC-018
