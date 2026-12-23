# UC-093 - Ferramentas de analise de qualidade

## Identificador
UC-093

## Titulo
Ferramentas de analise de qualidade

## Objetivo
Configurar o Checkstyle canonico e o script de analise de qualidade que medem javadoc ausente, metodos longos, numeros magicos, imports e catches genericos.

## Rastreabilidade
- Fonte: change `ia-core-clean-code-javadoc-review` (CDU-CCJD-002)
- Artefato OpenSpec: change `ia-core-clean-code-javadoc-review`
- Documento AUP: este arquivo
- RN vinculados: RN-CCJD-002
- TC vinculados: TC-CCJD-002
- ADRs relacionados: ADR-014 (Javadoc), ADR-010 (nomenclatura)

## Atores
- Engenheiro de Software
- Engenheiro de Qualidade

## Pré-condições
- Checklist e convencoes definidos (UC-092)
- Maven configurado no reactor ia-core

## Pós-condições
- checkstyle/checkstyle.xml canonico na raiz do reactor
- scripts/analyze-code-quality.py executavel em modo texto e --json
- Relatorio de metricas por modulo disponivel

## Fluxo principal
1. Engenheiro cria a configuracao de Checkstyle para imports, javadoc e boas praticas
2. Engenheiro implementa o script de analise com heuristicas documentadas
3. Script e executado em um modulo piloto e o relatorio e revisado
4. Equipe acorda os limiares e as excecoes aceitas

## Fluxos alternativos
- AF-1: modulo pode referenciar a configuracao canonica em vez de duplicar o arquivo

## Fluxos de exceção
- EX-1: falso positivo da heuristica e documentado como excecao no relatorio do modulo

## Regras de negócio
- RN-CCJD-002: Checkstyle e script de analise configurados

## Casos de teste
- TC-CCJD-002: Analise automatizada de qualidade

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
