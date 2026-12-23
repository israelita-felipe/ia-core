# TC-COM-003-modelo-mensagem

## Identificador
TC-COM-003

## Título
Modelo mensagem - conformidade de portas e adapters

## CDU Relacionado
UC-003 - docs/use_cases/UC-003-manter-communication.md

## RN Relacionada
RN-COM-003 - docs/business-rules/RN-COM-003-modelo-mensagem.md

## Descrição
Valida modelo mensagem na camada de servico e de view: consumo de portas, adapters e ausencia de dependencias de infraestrutura no dominio.

## Pré-condições
- Modulos ia-core-* compilando
- Change ia-core-ports-adapters-padronizacao em implementacao

## Dados de Teste
- Porta/adapter do dominio COM
- Service que consome a porta
- Manager da view correspondente

## Cenários de Teste

### Cenário de Sucesso - Porta expõe o comportamento
**Dado** a porta de modelo mensagem
**Quando** o service solicita a operação
**Então** o adapter responde pelo contrato

### Cenário de Sucesso - Dependência inward
**Dado** o service de modelo mensagem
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
- [ ] Porta consumida pelo service (RN-COM-003)
- [ ] Sem import de infraestrutura no domínio (RN-COM-003)
- [ ] View manager consome UseCase (RN-COM-003)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-003** e valida a regra de negocio **RN-COM-003**.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
