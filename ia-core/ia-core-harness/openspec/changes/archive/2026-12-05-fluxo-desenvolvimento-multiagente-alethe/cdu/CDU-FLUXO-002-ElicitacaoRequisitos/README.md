# CDU-FLUXO-002: Elicitação de Requisitos (AUP)

## Identificador
CDU-FLUXO-002

## Título
Elicitação de Requisitos e Geração de CDU/TC/RN

## Descrição
A persona Analista consome o panorama gerado pelo Explorador e produz casos de uso (CDU), casos de teste (TC) e business rules (RN) seguindo o padrão AI Unified Process.

## Atores
- Analista (persona)

## Pré-condições
- CDU-FLUXO-001 concluído
- Panorama disponível em state.json

## Pós-condições
- CDU gerados em `docs/use_cases/`
- TC gerados em `docs/test_cases/`
- RN gerados em `docs/business-rules/`
- Fase atual definida como "especificar_aup"

## Fluxo Principal
1. Analista consome o panorama do state.json
2. Gera casos de uso baseados nos requisitos identificados
3. Gera casos de teste para cada caso de uso
4. Gera business rules (RN) para cada requisito
5. Salva em `docs/use_cases/`, `docs/test_cases/` e `docs/business-rules/`

## Regras de Negócio
- RN-FLUXO-002: Cada CDU deve ter pelo menos um TC associado
- RN-FLUXO-003: CDU e TC devem ser rastreáveis ao panorama do código
- CDU, TC e RN são responsabilidade do AIUP em `docs/`, NÃO do OpenSpec

## Rastreabilidade
- Fonte: AI Unified Process (fase Inception/Elaboration)
- Relacionado a: CDU-FLUXO-001 (anterior), CDU-FLUXO-003 (próximo)
- Documentos AUP: `docs/use_cases/`, `docs/test_cases/`, `docs/business-rules/`
- Não produz artefatos OpenSpec (CDU/TC/RN são do AIUP)
