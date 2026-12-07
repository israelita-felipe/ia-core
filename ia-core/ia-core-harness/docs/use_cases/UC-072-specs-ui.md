# UC-072 - Specs de UI via Visor

## Identificador
UC-072

## Objetivo
Criar skill e extrair specs de UI (screenshots via Visor e tokens de design) para views Vaadin que não têm especificação correspondente.

## Rastreabilidade
- Fonte: Melhorias de Rastreabilidade e Governança SDD
- Artefato OpenSpec: change `2026-12-07-melhorias-rastreabilidade-governanca-sdd`, task T-005
- Documento AUP: este arquivo
- RN vinculados: RN-TRAC-005
- TC vinculados: TC-TRAC-005

## Atores
- Engenheiro de Software (executa extração de specs de UI)
- Designer UX (valida tokens de design)

## Pré-condições
- Views Vaadin existentes em ia-core-*-view
- Skill Visor disponível para capturas de tela

## Pós-condições
- Specs de UI criadas em docs/ui/ para views sem especificação
- Tokens de design em docs/design-system/
- Cada spec vinculada ao UC correspondente

## Fluxo principal
1. Identificar views Vaadin sem specs de UI correspondentes
2. Executar skill Visor para capturar screenshots de cada view
3. Extrair tokens de design (cores, tipografia, espaçamento)
4. Criar specs de UI em docs/ui/ vinculadas aos UC correspondentes
5. Validar que cada spec tem screenshot e tokens de design

## Fluxos alternativos
- AF-1 (View sem screenshot): View sem screenshot é documentada com aviso

## Fluxos de exceção
- EX-1 (View inacessível): View que não pode ser renderizada é documentada como pendente

## Pós-condições
- Specs de UI criadas para views sem especificação
- Tokens de design documentados
- Cada spec vinculada ao UC correspondente

## Regras de negócio
- RN-TRAC-005: Views devem ter specs de UI correspondentes

## Casos de teste
- TC-TRAC-005: Validação de specs de UI

## Nível de confiança
🟢 CONFIRMED (baseado em requisitos da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-harness |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
