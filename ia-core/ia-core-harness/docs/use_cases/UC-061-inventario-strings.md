# UC-061 - Inventário de Strings Hardcoded

## Identificador
UC-061

## Objetivo
Mapear todas as strings hardcoded de UI, mensagens de erro, exceções e notificações em todos os módulos do ia-core que deveriam utilizar o mecanismo Translator (ADR-003).

## Rastreabilidade
- Fonte: Revisão completa do mecanismo de tradução (ia-core)
- Artefato OpenSpec: change `2026-12-07-revisao-tradutor-ia-core`, task T-001
- Documento AUP: este arquivo
- RN vinculados: RN-I18N-001
- TC vinculados: TC-CDU061

## Atores
- Engenheiro de Software (realiza o inventário)
- Analista de QA (valida o inventário)

## Pré-condições
- Acesso ao código-fonte de todos os 27 módulos do ia-core
- Conhecimento do padrão Translator (ADR-003)

## Pós-condições
- Documento de inventário de strings hardcoded criado em `docs/i18n/`
- Cada string mapeada com: arquivo, linha, tipo (UI/exceção/notificação), severidade, sugestão de chave i18n

## Fluxo principal
1. Executar busca por strings hardcoded em camadas view e service
2. Classificar cada string por tipo (UI label, placeholder, error message, notification, button text, exception)
3. Priorizar por severidade (crítica = exposta ao usuário final, média = log interno, baixa = mensagem de desenvolvedor)
4. Gerar documento de inventário com sugestão de chave i18n para cada string
5. Revisar e aprovar o inventário com o time

## Fluxos alternativos
- AF-1 (Strings já traduzidas): Strings que já usam `$(chave)` ou `getTranslator().getTranslation()` são ignoradas no inventário
- AF-2 (Strings internas): Strings de log interno ou mensagens de desenvolvedor são marcadas como baixa prioridade

## Fluxos de exceção
- EX-1 (Arquivo binário): Arquivos não-textuais são ignorados
- EX-2 (String condicional): Strings construídas dinamicamente são marcadas para revisão manual

## Pós-condições
- Inventário completo de strings hardcoded documentado
- Cada string tem sugestão de chave i18n
- Priorização por severidade definida

## Regras de negócio
- RN-I18N-001: Todas as strings visíveis ao usuário devem ser traduzidas

## Casos de teste
- TC-CDU061: Validação do inventário de strings hardcoded

## Nível de confiança
🟢 CONFIRMED (baseado em revisão de código realizada)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core (todos) |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
