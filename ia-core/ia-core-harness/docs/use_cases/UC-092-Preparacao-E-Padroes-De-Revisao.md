# UC-092 - Preparacao e padroes de revisao

## Identificador
UC-092

## Titulo
Preparacao e padroes de revisao

## Objetivo
Definir o checklist padronizado de revisao por classe, as convencoes de nomenclatura e a ordem de prioridade dos modulos antes de iniciar a revisao.

## Rastreabilidade
- Fonte: change `ia-core-clean-code-javadoc-review` (CDU-CCJD-001)
- Artefato OpenSpec: change `ia-core-clean-code-javadoc-review`
- Documento AUP: este arquivo
- RN vinculados: RN-CCJD-001
- TC vinculados: TC-CCJD-001
- ADRs relacionados: ADR-014 (Javadoc), ADR-010 (nomenclatura)

## Atores
- Engenheiro de Software
- Revisor de Codigo
- Arquiteto

## Pré-condições
- Ecossistema ia-core-* com 30+ modulos e ~1.590 classes Java
- Regras CC-001..CC-010 e JD-001..JD-007 acordadas na change

## Pós-condições
- docs/reviews/clean-code-javadoc-checklist.md publicado
- docs/reviews/naming-convention.md publicado
- docs/reviews/review-priority-order.md publicado

## Fluxo principal
1. Revisor lista as regras de clean code e javadoc da change
2. Engenheiro consolida o checklist por classe com criterios de conclusao
3. Arquiteto define sufixos de classe por camada e regra de idioma
4. Equipe define a ordem de revisao (model -> service -> security -> llm -> demais)
5. Artefatos sao versionados em docs/reviews/

## Fluxos alternativos
- AF-1: modulo novo e inserido na ordem de prioridade apos avaliacao do Arquiteto

## Fluxos de exceção
- EX-1: regra sem aplicabilidade em um modulo e marcada N/A com justificativa no checklist

## Regras de negócio
- RN-CCJD-001: Checklist de revisao padronizado por classe

## Casos de teste
- TC-CCJD-001: Checklist e convencoes de revisao

## Nivel de confiança
🟢 CONFIRMED (derivado das regras CC/JD e do design da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-clean-code-javadoc-review |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
