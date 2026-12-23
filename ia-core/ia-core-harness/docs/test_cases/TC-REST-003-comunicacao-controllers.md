# TC-REST-003-comunicacao-controllers

## Identificador
TC-REST-003

## Título
Comunicacao controllers - conformidade de portas e adapters

## CDU Relacionado
UC-003 - docs/use_cases/UC-003-manter-communication.md

## RN Relacionada
RN-REST-003 - docs/business-rules/RN-REST-003-comunicacao-controllers.md

## Descrição
Valida comunicacao controllers na camada de servico e de view: consumo de portas, adapters e ausencia de dependencias de infraestrutura no dominio.

## Pré-condições
- Modulos ia-core-* compilando
- Change ia-core-ports-adapters-padronizacao em implementacao

## Dados de Teste
- Porta/adapter do dominio REST
- Service que consome a porta
- Manager da view correspondente

## Cenários de Teste

### Cenário de Sucesso - Porta expõe o comportamento
**Dado** a porta de comunicacao controllers
**Quando** o service solicita a operação
**Então** o adapter responde pelo contrato

### Cenário de Sucesso - Dependência inward
**Dado** o service de comunicacao controllers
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
- [ ] Porta consumida pelo service (RN-REST-003)
- [ ] Sem import de infraestrutura no domínio (RN-REST-003)
- [ ] View manager consome UseCase (RN-REST-003)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-003** e valida a regra de negocio **RN-REST-003**.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
