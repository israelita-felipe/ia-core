# UC-065 - Suporte a Múltiplos Idiomas

## Identificador
UC-065

## Objetivo
Adicionar suporte a múltiplos idiomas (_en.properties) para módulos que possuem apenas `_pt_BR.properties`.

## Rastreabilidade
- Fonte: Revisão completa do mecanismo de tradução (ia-core)
- Artefato OpenSpec: change `2026-12-07-revisao-tradutor-ia-core`, task T-005
- Documento AUP: este arquivo
- RN vinculados: RN-I18N-002
- TC vinculados: TC-CDU065

## Atores
- Engenheiro de Software (cria arquivos _en.properties)
- Tradutor (revisa traduções para inglês)

## Pré-condições
- Módulos com apenas `translations_*_pt_BR.properties` identificados

## Pós-condições
- Todos os módulos com .properties possuem tanto `_pt_BR.properties` quanto `_en.properties`

## Fluxo principal
1. Identificar módulos com apenas `translations_*_pt_BR.properties`
2. Para cada módulo:
   a. Copiar `translations_*_pt_BR.properties` para `translations_*_en.properties`
   b. Traduzir cada valor para inglês
   c. Manter as chaves idênticas entre os dois arquivos
3. Verificar consistência de chaves entre pt_BR e en

## Fluxos alternativos
- AF-1 (Módulo sem .properties): Se um módulo não tem nenhum .properties, criar ambos do zero com as chaves usadas no código

## Fluxos de exceção
- EX-1 (Termo sem tradução direta): Termos técnicos ou nomes próprios são mantidos em inglês em ambos os arquivos

## Pós-condições
- Suporte a pt_BR e en em todos os módulos
- Chaves consistentes entre idiomas

## Regras de negócio
- RN-I18N-002: Suporte a múltiplos idiomas (pt_BR e en)

## Casos de teste
- TC-CDU065: Validação de suporte a múltiplos idiomas

## Nível de confiança
🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service-model, ia-core-quartz-service-model, ia-core-flyway-service-model, ia-core-communication-service-model, ia-core-llm-service-model |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
