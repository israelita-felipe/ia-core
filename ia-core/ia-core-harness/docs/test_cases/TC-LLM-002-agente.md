# TC-LLM-002-agente

## Identificador
TC-LLM-002

## Título
Agente - conformidade de portas e adapters

## CDU Relacionado
UC-002 - docs/use_cases/UC-002-manter-agente.md

## RN Relacionada
RN-LLM-002 - docs/business-rules/RN-LLM-002-agente.md

## Descrição
Valida agente na camada de servico e de view: consumo de portas, adapters e ausencia de dependencias de infraestrutura no dominio.

## Pré-condições
- Modulos ia-core-* compilando
- Change ia-core-ports-adapters-padronizacao em implementacao

## Dados de Teste
- Porta/adapter do dominio LLM
- Service que consome a porta
- Manager da view correspondente

## Cenários de Teste

### Cenário de Sucesso - Porta expõe o comportamento
**Dado** a porta de agente
**Quando** o service solicita a operação
**Então** o adapter responde pelo contrato

### Cenário de Sucesso - Dependência inward
**Dado** o service de agente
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
- [ ] Porta consumida pelo service (RN-LLM-002)
- [ ] Sem import de infraestrutura no domínio (RN-LLM-002)
- [ ] View manager consome UseCase (RN-LLM-002)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-002** e valida a regra de negocio **RN-LLM-002**.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
