# ADR-205: Padrão de Contexto de Execução (ServiceExecutionContext)

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma forma padronizada de passar dados através da cadeia de execução de serviços, encapsulando o estado durante operações de save, update e delete, sem expor campos internos.

## Drivers de Decisão

- Encapsulamento do estado durante execução de operações de serviço
- Passagem de dados através da cadeia de execução sem expor campos internos
- Suporte a cancelamento de operações com motivo
- Detecção automática de operações de atualização vs inserção

## Opções Consideradas

### Opção A: Passar múltiplos parâmetros nos métodos de serviço

**Prós:** Simples para operações simples
**Contras:** Não escala, difícil de manter, não suporta estado intermediário

### Opção B: Objeto de contexto de execução (ESCOLHIDA)

**Prós:** Encapsulamento, fluência, suporte a cancelamento, detecção automática de update/insert
**Contras:** Classe adicional para manter

## Resultado da Decisão

Adotar `ServiceExecutionContext<T, D>` para encapsular o estado durante execução de operações de serviço.

## Consequências

### Positivas

- Encapsulamento do estado durante execução
- Interface fluente para encadeamento de chamadas
- Suporte a cancelamento com motivo
- Detecção automática de operações de atualização (baseada na presença de ID no modelo)
- Rastreabilidade de DTO original, modelo, entidade salva e resultado

### Negativas

- Classe adicional para manter
- Necessidade de entender o padrão para usar corretamente

## Confirmação de Implementação

- Classe `ServiceExecutionContext<T, D>` em `ia-core-service/src/main/java/com/ia/core/service/context/ServiceExecutionContext.java`
- Regras de negócio associadas: CTX_001 a CTX_006
- Detecção automática de isUpdate baseada na presença de ID no modelo

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-service`)