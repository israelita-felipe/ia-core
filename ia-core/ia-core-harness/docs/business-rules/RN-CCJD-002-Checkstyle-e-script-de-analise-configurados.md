# RN-CCJD-002-Checkstyle-e-script-de-analise-configurados

## Visao Geral
O projeto deve ter configuracao canonica de Checkstyle e um script que meca javadoc ausente, metodos longos, numeros magicos, imports, codigo comentado e catches genericos por modulo.

## Referencia
- **CDU**: UC-093 (Analise automatizada de qualidade)
- **Service**: todos os modulos ia-core-*
- **Modulo**: reactor ia-core
- **Regra**: CCJD-002

## Regra

### CCJD-002 - Checkstyle e script de analise configurados
- **Nome**: Checkstyle e script de analise configurados
- **Descricao**: O projeto deve ter configuracao canonica de Checkstyle e um script que meca javadoc ausente, metodos longos, numeros magicos, imports, codigo comentado e catches genericos por modulo.
- **Severidade**: ALTA
- **Referencia CDU**: UC-093

## Critérios
- checkstyle/checkstyle.xml existe e e XML valido
- Script analyze-code-quality.py executa em modo texto e --json
- Metricas por modulo e por arquivo
- Limiares e excecoes documentados

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-* |
| Linked OpenSpec change | ia-core-clean-code-javadoc-review |
