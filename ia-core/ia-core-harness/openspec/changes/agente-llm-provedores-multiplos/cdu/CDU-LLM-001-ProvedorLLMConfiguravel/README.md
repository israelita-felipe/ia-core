# CDU-LLM-001: Configurar Provedor de LLM para Captura de Milagres

## Metadados

| Campo | Valor |
|-------|-------|
| CDU | CDU-LLM-001 |
| Nome | Configurar Provedor de LLM para Captura de Milagres |
| Versão | 1.0 |
| Status | Proposed |
| Módulo alvo | biblia-service |
| Domínio | Ingestão de milagres eucarísticos (captura autônoma) |
| Change vinculada | agente-llm-provedores-multiplos |
| Data | 2026-11-13 |
| Autor | DevAssist / Israel Araújo |

## Descrição

Permitir que o usuário configure qualquer provedor de LLM (Kilo, OpenAI, Claude/Anthropic, ou qualquer endpoint OpenAI-compatible) para o agente de captura de milagres, sem depender exclusivamente do Kilo Gateway.

## Atores

| Ator | Papel |
|------|-------|
| Administrador do Sistema | Configura o provedor de LLM via `application.yml` ou variáveis de ambiente |
| Operador de DF-e | Acompanha os resultados da captura nas telas existentes |
| Sistema (Captura de Milagres) | Usa o provedor configurado para pesquisar e extrair milagres |

## Pré-condições

1. Change `agente-navegacao-autonoma` implementada e funcionando (captura via Kilo Gateway)
2. Aplicação em execução com acesso à rede para o provedor configurado

## Pós-condições

1. O usuário pode selecionar qualquer provedor suportado (KILO, OPENAI, ANTHROPIC, OPENSPEC)
2. Cada provedor valida suas próprias credenciais antes de chamar a API
3. A captura funciona com o provedor selecionado, persistindo milagres com URL fonte e texto original
4. A configuração existente (Kilo) continua funcionando sem alteração (retrocompatibilidade)

## Fluxo Principal

### Cenário 1: Configurar e usar provedor OpenAI

**Dado** que o administrador configurou `biblia.milagres.agente.provedor=OPENAI` e `biblia.milagres.agente.apiKey=<chave-openai>`

**Quando** o job Quartz dispara a captura de milagres

**Então** o sistema usa o `OpenAiLlmProvider` para chamar a API OpenAI

**E** o modelo retorna JSON com milagres contendo `urlFonte` e `textoOriginal`

**E** os milagres válidos são persistidos no repositório

### Cenário 2: Configurar e usar provedor Anthropic Claude

**Dado** que o administrador configurou `biblia.milagres.agente.provedor=ANTHROPIC` e `biblia.milagres.agente.apiKey=<chave-claude>`

**Quando** o job Quartz dispara a captura de milagres

**Então** o sistema usa o `AnthropicLlmProvider` para chamar a API Anthropic

**E** as mensagens são transformadas do formato OpenAI para o formato Anthropic

**E** a resposta é transformada de volta para o formato interno comum

## Fluxos Alternativos

### AF-01: Provedor Kilo (retrocompatibilidade)

**Dado** que o administrador mantém `biblia.milagres.agente.provedor=KILO` (ou não configura, pois é o padrão)

**Quando** a captura é executada

**Então** o sistema usa o `KiloLlmProvider` com o comportamento existente da change `agente-navegacao-autonoma`

## Fluxos de Exceção

### FE-01: Chave de API ausente

**Dado** que o provedor configurado não tem `apiKey` definida

**Quando** a captura é iniciada

**Então** o sistema lança `IllegalStateException` com mensagem explícita informando qual provedor está sem chave

**E** nenhuma chamada remota é feita

**E** nenhum milagre é persistido

### FE-02: Provedor desconhecido

**Dado** que o valor de `biblia.milagres.agente.provedor` não corresponde a nenhum `LlmProviderType`

**Quando** o `LlmProviderFactory` tenta criar o provedor

**Então** o sistema lança `IllegalStateException` informando que o provedor não é suportado

## Regras de Negócio (Referenciando RNs)

| RN | Nome | Descrição |
|----|------|-----------|
| AGT_006 | Provedor de LLM configurável | O usuário pode escolher qualquer provedor suportado via configuração |
| AGT_007 | Validação de configuração por provedor | Cada provedor valida suas próprias credenciais e endpoint antes de chamar |
| AGT_008 | Formato de resposta unificado | Todo provedor retorna resposta no formato interno comum (JSON com tool_calls ou content) |
| AGT_009 | Retrocompatibilidade | Configuração existente (Kilo) continua funcionando sem alteração |

## Estrutura de Dados

Não há alteração no modelo de dados JPA. As alterações são:

- `MiracleScraperProperties.AgenteConfig`: campos `provedor`, `modelo`, `apiKey`, `baseUrl`, `temperatura`
- Nova interface `LlmProvider` e implementações concretas
- Nova classe `LlmProviderFactory`

## Referências

- Change `agente-navegacao-autonoma` (implementação base do Kilo Gateway)
- ADR CORE-098: Ciclo de Implementação de Agentes
- ADR CORE-066: OpenSpec para Especificação
