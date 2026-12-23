# TC-VIEW-010-user-feign-adapter

## Identificador
TC-VIEW-010

## Título
User feign adapter - conformidade de portas e adapters

## CDU Relacionado
UC-015 - docs/use_cases/UC-015-manter-security.md

## RN Relacionada
RN-VIEW-010 - docs/business-rules/RN-VIEW-010-user-feign-adapter.md

## Descrição
Valida user feign adapter na camada de servico e de view: consumo de portas, adapters e ausencia de dependencias de infraestrutura no dominio.

## Pré-condições
- Modulos ia-core-* compilando
- Change ia-core-ports-adapters-padronizacao em implementacao

## Dados de Teste
- Porta/adapter do dominio VIEW
- Service que consome a porta
- Manager da view correspondente

## Cenários de Teste

### Cenário de Sucesso - Porta expõe o comportamento
**Dado** a porta de user feign adapter
**Quando** o service solicita a operação
**Então** o adapter responde pelo contrato

### Cenário de Sucesso - Dependência inward
**Dado** o service de user feign adapter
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
- [ ] Porta consumida pelo service (RN-VIEW-010)
- [ ] Sem import de infraestrutura no domínio (RN-VIEW-010)
- [ ] View manager consome UseCase (RN-VIEW-010)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-015** e valida a regra de negocio **RN-VIEW-010**.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
