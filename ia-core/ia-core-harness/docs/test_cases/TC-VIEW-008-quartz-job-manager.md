# TC-VIEW-008-quartz-job-manager

## Identificador
TC-VIEW-008

## Título
Quartz job manager - conformidade de portas e adapters

## CDU Relacionado
UC-011 - docs/use_cases/UC-011-manter-quartz.md

## RN Relacionada
RN-VIEW-008 - docs/business-rules/RN-VIEW-008-quartz-job-manager.md

## Descrição
Valida quartz job manager na camada de servico e de view: consumo de portas, adapters e ausencia de dependencias de infraestrutura no dominio.

## Pré-condições
- Modulos ia-core-* compilando
- Change ia-core-ports-adapters-padronizacao em implementacao

## Dados de Teste
- Porta/adapter do dominio VIEW
- Service que consome a porta
- Manager da view correspondente

## Cenários de Teste

### Cenário de Sucesso - Porta expõe o comportamento
**Dado** a porta de quartz job manager
**Quando** o service solicita a operação
**Então** o adapter responde pelo contrato

### Cenário de Sucesso - Dependência inward
**Dado** o service de quartz job manager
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
- [ ] Porta consumida pelo service (RN-VIEW-008)
- [ ] Sem import de infraestrutura no domínio (RN-VIEW-008)
- [ ] View manager consome UseCase (RN-VIEW-008)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-011** e valida a regra de negocio **RN-VIEW-008**.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
