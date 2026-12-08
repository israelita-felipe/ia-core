# ADR-201: Padrão de Regras de Negócio com Business Rule Chain

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma abordagem flexível e composável para implementar validações de negócio que possam ser combinadas em cadeias, permitam execução sequencial com parada condicional, acumulem erros de múltiplas regras e tenham identificação única para rastreabilidade.

## Drivers de Decisão

- Regras de negócio composáveis e reutilizáveis
- Execução sequencial com parada condicional
- Acumulação de erros de múltiplas regras
- Identificação única para rastreabilidade (códigos PREFIXO_001)
- Suporte a internacionalização (i18n) nas mensagens de erro

## Opções Consideradas

### Opção A: Validação inline nos serviços

**Prós:** Simples, direto
**Contras:** Não reutilizável, difícil de manter, não acumulativo de erros

### Opção B: Jakarta Validation apenas

**Prós:** Nativo, declarativo, amplamente suportado
**Contras:** Limitado para regras complexas de negócio, não suporta cadeias de responsabilidade

### Opção C: Business Rule Chain Pattern (ESCOLHIDA)

**Prós:** Composição flexível, rastreável via códigos únicos, suporte a i18n, condição de parada configurável, acumulação de múltiplos erros
**Contras:** Mais boilerplate que validação inline

## Resultado da Decisão

Adotar Business Rule Chain Pattern com interface `BusinessRule<T>` e classe `BusinessRuleChain<T>` para composição de validações de negócio.

## Consequências

### Positivas

- Regras reutilizáveis entre serviços
- Composição flexível de validações
- Código único para rastreabilidade (formato: DOMÍNIO_001)
- Condição de parada configurável via `stopWhen()`
- Acumulação de múltiplos erros no `ValidationResult`
- Suporte a i18n via `Translator`
- Interface serializable para uso em contextos distribuídos

### Negativas

- Mais boilerplate que validação inline
- Cadeias longas podem ser difíceis de debugar
- Necessidade de entender o padrão para estender

## Confirmação de Implementação

- Interface `BusinessRule<T>` em `ia-core-service/src/main/java/com/ia/core/service/rules/BusinessRule.java`
- Classe `BusinessRuleChain<T>` em `ia-core-service/src/main/java/com/ia/core/service/rules/BusinessRuleChain.java`
- Exemplo de regra: `ContextoImutavelAposPersistenciaRule` (CTX_001)
- Exemplo de regra: `CancelamentoImpedePersistenciaRule` (CTX_002)
- Exemplo de regra: `IsUpdateVerificaIDModeloRule` (CTX_003)
- Exemplo de regra: `DadosContextoConsistentesRule` (CTX_004)
- Exemplo de regra: `GetToSaveRetornaDTOOriginalRule` (CTX_005)
- Exemplo de regra: `CancelReasonInformadoRule` (CTX_006)

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-service`)