# RN: BusinessRuleChain

## Visão Geral
Define a regra de negócio para execução encadeada de regras de validação com suporte a parada condicional (stopCondition) e acumulo de erros, permitindo validações complexas e reutilizáveis.

## Referência
- **CDU**: CDU-BR-002 (ClasseBusinessRuleChain)
- **Service**: ia-core-service
- **Módulo**: ia-core-service
- **Regra**: RN-CHAIN-STOP

## Regras Implementadas

### RN-CHAIN-STOP - BusinessRuleChain com stopCondition e acumulo de erros
- **Nome**: BusinessRuleChain com stopCondition e acumulo de erros
- **Descrição**: Garante que as regras de negócio sejam executadas em cadeia, com possibilidade de parada condicional quando uma falha crítica ocorre, e acumulo de todos os erros encontrados para relatório unificado.
- **Critérios**:
  - As regras devem ser executadas sequencialmente na cadeia
  - Uma parada condicional (stopCondition) deve interromper a cadeia quando configurado
  - Todos os erros de validação devem ser acumulados, não apenas o primeiro
  - O resultado final deve indicar se a cadeia foi aprovada ou rejeitada
  - Cada erro deve ser associado ao código da rule que o gerou
- **Severidade**: ERRO
- **Referência CDU**: CDU-BR-002-ClasseBusinessRuleChain

## Padrão de Implementação
O padrão Business Rule Chain é implementado na classe `BusinessRuleChain` (ia-core-service), permitindo registro dinâmico de regras, execução sequencial e acumulo de erros.

## Referências
- ADR-201: Padrão Business Rule Chain
- ADR-018: Usar Business Rule Chain para Validações de Negócio
- Classe: `com.ia.core.service.rules.BusinessRuleChain`
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)
