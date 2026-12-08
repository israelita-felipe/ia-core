# UC-068 - Confidence Report Automatizado

## Identificador
UC-068

## Objetivo
Implementar automação para geração de relatório de confiança (🟢/🟡/🔴) consolidando marcações de confiança de todos os artefatos AIUP (CDU, RN, TC) em docs/.

## Rastreabilidade
- Fonte: Melhorias de Rastreabilidade e Governança SDD
- Artefato OpenSpec: change `2026-12-07-melhorias-rastreabilidade-governanca-sdd`, task T-001
- Documento AUP: este arquivo
- RN vinculados: RN-TRAC-001
- TC vinculados: TC-TRAC-001

## Atores
- Engenheiro de Software (implementa script de automação)
- Analista de QA (valida relatório de confiança)

## Pré-condições
- Artefatos AIUP existentes em docs/ (CDU, RN, TC)
- Scripts Python existentes em scripts/

## Pós-condições
- Script de validação de confiança criado em scripts/
- Relatório de confiança gerado em docs/coverage/
- 100% dos artefatos AIUP têm nível de confiança definido

## Fluxo principal
1. Implementar script Python para varrer todos os arquivos de CDU, RN, TC em docs/
2. Extrair marcações de confiança (🟢/🟡/🔴) de cada artefato
3. Consolidar estatísticas de confiança por tipo de artefato
4. Gerar relatório HTML em docs/coverage/
5. Validar que 100% dos artefatos têm nível de confiança definido

## Fluxos alternativos
- AF-1 (Artefato sem confiança): Artefatos sem marcação são reportados como pendentes
- AF-2 (Marcação inválida): Marcações fora do padrão 🟢/🟡/🔴 são reportadas como erro

## Fluxos de exceção
- EX-1 (Arquivo malformado): Arquivos com sintaxe inválida são ignorados com aviso

## Pós-condições
- Relatório de confiança gerado e acessível
- Todas as especificações têm nível de confiança definido

## Regras de negócio
- RN-TRAC-001: Níveis de confiança obrigatórios para todos os artefatos AIUP

## Casos de teste
- TC-TRAC-001: Validação do relatório de confiança

## Nível de confiança
🟢 CONFIRMED (baseado em requisitos da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-harness |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
