# UC-071 - Estágio Físico

## Identificador
UC-071

## Objetivo
Implementar script de estágio físico e integrar com state.json para rastrear existência, modificação e status dos artefatos em docs/.

## Rastreabilidade
- Fonte: Melhorias de Rastreabilidade e Governança SDD
- Artefato OpenSpec: change `2026-12-07-melhorias-rastreabilidade-governanca-sdd`, task T-004
- Documento AUP: este arquivo
- RN vinculados: RN-TRAC-004
- TC vinculados: TC-TRAC-004

## Atores
- Engenheiro de Software (implementa script de estágio físico)
- Analista de QA (valida rastreamento de estado físico)

## Pré-condições
- state.json existente e configurado
- Artefatos AIUP em docs/

## Pós-condições
- state.json inclui seção stagio_fisico com estado físico dos artefatos
- Próximo passo do fluxo sugerido com base na existência dos arquivos
- Monitoramento contínuo do estado físico dos artefatos

## Fluxo principal
1. Implementar script Python para detectar estado físico dos artefatos em docs/
2. Integrar com state.json na seção stagio_fisico
3. Sugerir próximo passo do fluxo com base na existência dos arquivos
4. Validar integração com state.json existente

## Fluxos alternativos
- AF-1 (Artefato ausente): Estado físico marcado como ausente, próximo passo é criação

## Fluxos de exceção
- EX-1 (Arquivo corrompido): Estado físico marcado como corrompido, próximo passo é reparação

## Pós-condições
- state.json inclui seção stagio_fisico
- Próximo passo do fluxo sugerido automaticamente

## Regras de negócio
- RN-TRAC-004: Estado físico dos artefatos deve ser rastreado

## Casos de teste
- TC-TRAC-004: Validação de estágio físico

## Nível de confiança
🟢 CONFIRMED (baseado em requisitos da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-harness |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
