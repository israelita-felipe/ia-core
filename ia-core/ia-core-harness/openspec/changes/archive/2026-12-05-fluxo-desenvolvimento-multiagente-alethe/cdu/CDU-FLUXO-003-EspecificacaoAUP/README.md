# CDU-FLUXO-003: Especificação AUP

## Identificador
CDU-FLUXO-003

## Título
Especificação de Casos de Uso e Testes (AUP)

## Descrição
Revisa e aprova os CDU e TC gerados pelo Analista, preparando-os para conversão em tasks OpenSpec de implementação.

## Atores
- Analista (persona)
- Arquiteto (persona)

## Pré-condições
- CDU-FLUXO-002 concluído
- CDU e TC gerados em docs/

## Pós-condições
- CDU e TC aprovados
- Fase atual definida como "especificar_aup"

## Regras de Negócio
- RN-FLUXO-003: Somente CDU/TC aprovados podem ser convertidos para tasks OpenSpec
- RN-FLUXO-004: Cada CDU aprovado deve ter rastreabilidade bidirecional com o TC correspondente
- CDU, TC e RN permanecem em `docs/` (responsabilidade do AIUP), NÃO são artefatos OpenSpec

## Rastreabilidade
- Fonte: AI Unified Process (fase Elaboration/Transition)
- Relacionado a: CDU-FLUXO-002 (anterior)
- Documentos AUP: `docs/use_cases/`, `docs/test_cases/`, `docs/business-rules/`
- Não produz artefatos OpenSpec (CDU/TC/RN são do AIUP)
