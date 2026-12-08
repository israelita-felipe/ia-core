# RN-HARNESS-001 - Gate obrigatório da metodologia de codificação

## Metadados
- ID: RN-HARNESS-001
- Nome: Gate obrigatório da metodologia de codificação
- Severidade: BLOQUEANTE
- Referência CDU: UC-055
- Versão: 1.0.0
- Status: Approved

## Regra
Uma task OpenSpec aprovada é necessária, mas não suficiente para alterar código.
Toda implementação, correção ou refatoração deve apresentar evidências do percurso
Reversa (reconhecimento, escavação, interpretação, geração e revisão), satisfazer
os artefatos e critérios AIUP aplicáveis, respeitar ADRs/stack e seguir as regras
globais de delegação Alethe.

## Critérios
- Identificar arquivos, padrões e testes existentes antes de mudar código.
- Rastrear o requisito a use case/CDU, regra de negócio, test case e camadas
  documentadas; não inventar o que estiver ausente.
- Executar teste falhando antes da implementação sempre que o comportamento puder
  ser testado; depois confirmar Green e refatorar sem regressão.
- Delegar apenas pelo Alethe global com classificação/brief; aguardar resultados,
  limitar aninhamento e não permitir commits de workers.
- Revisor reprova quando faltar evidência aplicável ou qualquer teste/check falhar.
- Cada task tem status/evidência persistidos e checkbox sincronizada ao concluir.
- Implementação não começa antes de validação formal OpenSpec e AIUP.
- Arquivamento exige pergunta/resposta afirmativa explícita e preserva o histórico.

## Severidade e exceções
Ausência de aprovação/artefato necessário, violação arquitetural, teste/check
falhando ou delegação fora da política é bloqueante. Uma lacuna só pode ser aceita
após resolução ou decisão explícita do responsável pelo requisito, nunca por
suposição do implementador.

## Rastreabilidade
- CDU: `docs/use_cases/UC-055-metodologia-de-codificacao.md`
- Test case: `docs/test_cases/TC-CDU055-metodologia-de-codificacao.md`
- Change OpenSpec: `openspec/changes/2026-12-05-gate-codificacao-metodologia/`
- Gate: `.agents/rules/coding-methodology-governance.md`
