---
status: accepted
date: 2026-12-05
decision-makers:
  - Equipe de Arquitetura
consulted:
  - Time de Desenvolvimento
informed:
  - Todos os desenvolvedores do harness
---

# ADR-054: Uso de RN para Documentação de Regras de Negócio

## Status

✅ Aceito

## Contexto e Problema

O harness ia-core-harness precisa de uma estratégia consistente para documentação de regras de negócio que garanta clareza, rastreabilidade e alinhamento com casos de uso e testes. As regras de negócio implementadas em código precisam de documentação padronizada para rastreabilidade e manutenção.

## Drivers de Decisão

- Documentação consistente de regras de negócio
- Rastreabilidade entre CDUs, regras e testes
- Estrutura centralizada por módulo funcional
- Padrão de nomenclatura consistente para códigos de regras

## Opções Consideradas

### Opção A: Regras de negócio documentadas apenas no código

**Prós:**
- Sem documentos separados
- Código é a fonte da verdade

**Contras:**
- Difícil de encontrar e revisar regras
- Sem rastreabilidade com CDUs
- Dificulta comunicação com stakeholders não técnicos

### Opção B: Estrutura centralizada de RNs no OpenSpec

**Prós:**
- Documentação completa e estruturada
- Rastreabilidade direta com CDUs
- Facilita compreensão por desenvolvedores e analistas
- Inclui exemplos de implementação

**Contras:**
- Overhead de manutenção de documentos separados
- Necessidade de manter sincronia com o código

## Resultado da Decisão

Adotar estrutura centralizada para documentação de regras de negócio no harness ia-core-harness, ao lado da estrutura de CDUs.

### Estrutura de Diretórios

```
openspec/changes/<change>/rn/
├── ModuloFuncionalidade1/
│   └── README.md
├── ModuloFuncionalidade2/
│   └── README.md
└── ...
```

### Padrão de Nomenclatura de Regras

**Formato:** `<PREFIXO>_<NUMERO>`

- 3 letras em maiúsculas identificando o módulo (PREFIXO)
- 3 dígitos sequenciais por módulo (001, 002, 003, ...)
- Reinicia numeração para cada módulo
- Exemplos: `FAM_001`, `PES_001`, `FIN_001`

### Estrutura do Documento de Regras de Negócio

Cada módulo funcional deve ter um documento `README.md` com:

1. **Visão Geral**: Propósito do módulo e escopo das regras
2. **Referência**: CDU, Service, Módulo
3. **Regras de Negócio**: Cada regra com:
   - Nome, Descrição, Critérios (lista)
   - Severidade: ERRO | AVISO | INFORMATIVO
   - Referência CDU
4. **Padrão de Implementação**: Exemplo de código Java
5. **Referências**: CDUs e ADRs relacionados

## Consequências

### Positivas

- Documentação consistente e padronizada
- Rastreabilidade completa entre CDUs, regras e testes
- Facilidade de manutenção e evolução das regras

### Negativas

- Curva de aprendizado inicial
- Sobrecarga de documentação para regras simples

## Confirmação de Implementação

- A skill `openspec-create-domain-artifacts` gera RNs seguindo este padrão
- Cada RN MUST ter código no formato `<PREFIXO>_<NNN>`
- Cada CDU MUST listar as RNs que referencia

## Referências

1. Business Rules Manifesto: https://businessrulesgroup.org/brmanifesto.htm
2. ADR-053: CDU para Documentação de Casos de Uso
3. ADR-018: Business Rule Chain Pattern
4. ADR-019: Service Validator Pattern