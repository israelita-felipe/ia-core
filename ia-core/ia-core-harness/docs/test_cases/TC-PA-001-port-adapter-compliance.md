# TC-PA-001-port-adapter-compliance

## Identificador
TC-PA-001

## Título
Port adapter compliance - conformidade de portas e adapters

## CDU Relacionado
UC-019 - docs/use_cases/UC-019-operacoescrudservico.md

## RN Relacionada
RN-PA-001 - docs/business-rules/RN-PA-001-port-adapter-compliance.md

## Descrição
Valida port adapter compliance na camada de servico e de view: consumo de portas, adapters e ausencia de dependencias de infraestrutura no dominio.

## Pré-condições
- Modulos ia-core-* compilando
- Change ia-core-ports-adapters-padronizacao em implementacao

## Dados de Teste
- Porta/adapter do dominio PA
- Service que consome a porta
- Manager da view correspondente

## Cenários de Teste

### Cenário de Sucesso - Porta expõe o comportamento
**Dado** a porta de port adapter compliance
**Quando** o service solicita a operação
**Então** o adapter responde pelo contrato

### Cenário de Sucesso - Dependência inward
**Dado** o service de port adapter compliance
**Quando** se inspecionam as dependências
**Então** nenhuma classe de infraestrutura é importada

### Cenário de Exceção - View manager implementa UseCase
**Dado** o manager da view
**Quando** se inspeciona a declaração
**Então** ele consome o UseCase em vez de implementá-lo

### Cenário de Sucesso - Port com escrita usa CrudUseCase
**Dado** um port de caso de uso que expõe `save`/`delete`
**Quando** se inspeciona a declaração
**Então** ele estende `CrudUseCase<DTO>` e não referencia a entidade no contrato

### Cenário de Sucesso - Port somente leitura usa ReadOnlyUseCase
**Dado** um port de caso de uso que expõe apenas `count`/`find`/`findAll`
**Quando** se inspeciona a declaração
**Então** ele estende `ReadOnlyUseCase<DTO>`

### Cenário de Exceção - BaseUseCase referenciado
**Dado** o código-fonte do repositório
**Quando** se pesquisa por `BaseUseCase`
**Então** não há nenhuma ocorrência em arquivos Java ativos

## Cenário de Teste

**Passos:**
1. Executar os testes do módulo.
2. Executar o teste ArchUnit de dependência.

**Resultado Esperado:**
Comportamento validado e dependências apontando para dentro.

## Validações Esperadas
- [ ] Porta consumida pelo service (RN-PA-001)
- [ ] Sem import de infraestrutura no domínio (RN-PA-001)
- [ ] View manager consome UseCase (RN-PA-001)
- [ ] Nenhuma referência a `BaseUseCase` no código ativo (RN-PA-001)
- [ ] Ports de escrita estendem `CrudUseCase`; ports de leitura estendem `ReadOnlyUseCase` (RN-PA-001)
- [ ] O tipo da entidade não é parâmetro dos contratos de use case (RN-PA-001)

## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-019** e valida a regra de negocio **RN-PA-001**.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-ports-adapters-padronizacao |
