# TC-VIEW-016-contato-mensagem-feign-adapter

## Identificador
TC-VIEW-016

## Título
Contato mensagem feign adapter - conformidade de portas e adapters

## CDU Relacionado
UC-003 - docs/use_cases/UC-003-manter-communication.md

## RN Relacionada
RN-VIEW-016 - docs/business-rules/RN-VIEW-016-contato-mensagem-feign-adapter.md

## Descrição
Valida contato mensagem feign adapter na camada de servico e de view: consumo de portas, adapters e ausencia de dependencias de infraestrutura no dominio.

## Pré-condições
- Modulos ia-core-* compilando
- Change ia-core-ports-adapters-padronizacao em implementacao

## Dados de Teste
- Porta/adapter do dominio VIEW
- Service que consome a porta
- Manager da view correspondente

## Cenários de Teste

### Cenário de Sucesso - Porta expõe o comportamento
**Dado** a porta de contato mensagem feign adapter
**Quando** o service solicita a operação
**Então** o adapter responde pelo contrato

### Cenário de Sucesso - Dependência inward
**Dado** o service de contato mensagem feign adapter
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
- [ ] Porta consumida pelo service (RN-VIEW-016)
- [ ] Sem import de infraestrutura no domínio (RN-VIEW-016)
- [ ] View manager consome UseCase (RN-VIEW-016)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-003** e valida a regra de negocio **RN-VIEW-016**.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
