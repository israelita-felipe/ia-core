# ADR-209: Padrão de Tradução Internacionalização (Translator)

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma abordagem padronizada para internacionalização (i18n) de mensagens de erro, validação e interface, permitindo suporte a múltiplos idiomas e mensagens contextualizadas.

## Drivers de Decisão

- Suporte a múltiplos idiomas
- Mensagens contextualizadas para validação e erro
- Integração com regras de negócio e validadores
- Suporte a carregamento de arquivos de tradução externos

## Opções Consideradas

### Opção A: ResourceBundle nativo do Java

**Prós:** Nativo, simples
**Contras:** Limitado, não suporta recarga dinâmica, sem integração com validadores

### Opção B: Tradutor customizado com carregamento de arquivos (ESCOLHIDA)

**Prós:** Carregamento de arquivos de tradução, integração com validadores, suporte a múltiplos idiomas
**Contras:** Classe adicional para manter

## Resultado da Decisão

Adotar padrão `Translator` com implementação `CoreTranslator` que carrega arquivos de tradução e fornece métodos para obtenção de mensagens traduzidas.

## Consequências

### Positivas

- Suporte a múltiplos idiomas
- Integração com regras de negócio e validadores
- Carregamento de arquivos de tradução externos
- Mensagens contextualizadas para erro e validação

### Negativas

- Classe adicional para manter
- Necessidade de gerenciar arquivos de tradução

## Confirmação de Implementação

- Interface `Translator` em `ia-core-service/src/main/java/com/ia/core/service/translator/Translator.java`
- Classe `CoreTranslator` em `ia-core-service/src/main/java/com/ia/core/service/translator/CoreTranslator.java`
- Uso em `BusinessRule.getTranslator()` e `IServiceValidator.getTranslator()`

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-service`)