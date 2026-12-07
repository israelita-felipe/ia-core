# UC-067 - Testes de Tradução

## Identificador
UC-067

## Objetivo
Criar testes executáveis (JUnit 5) para validar cobertura de tradução e ausência de strings hardcoded críticas.

## Rastreabilidade
- Fonte: Revisão completa do mecanismo de tradução (ia-core)
- Artefato OpenSpec: change `2026-12-07-revisao-tradutor-ia-core`, task T-007
- Documento AUP: este arquivo
- RN vinculados: RN-I18N-005
- TC vinculados: TC-CDU067

## Atores
- Engenheiro de QA (cria e executa testes)

## Pré-condições
- Substituições de strings concluídas (UC-062, UC-063)
- Arquivos .properties criados (UC-064, UC-065)

## Pós-condições
- Testes JUnit 5 criados e aprovados
- Cobertura de testes de tradução ≥ 85% (ADR-012)

## Fluxo principal
1. Criar testes para cada módulo modificado:
   a. Teste que verifica se cada chave de tradução retorna valor não-vazio
   b. Teste que verifica se strings hardcoded críticas foram substituídas
   c. Teste de integração que verifica consistência entre pt_BR e en
2. Executar testes e corrigir falhas
3. Gerar relatório de cobertura de tradução

## Fluxos alternativos
- AF-1 (Módulo sem testes existentes): Criar classe de teste do zero

## Fluxos de exceção
- EX-1 (Chave ausente): Teste falha se chave referenciada no código não existe no .properties

## Pós-condições
- Testes de tradução aprovados
- Cobertura ≥ 85%

## Regras de negócio
- RN-I18N-005: Testes de cobertura de tradução

## Casos de teste
- TC-CDU067: Validação de testes de tradução

## Nível de confiança
🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | Todos os módulos modificados |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
