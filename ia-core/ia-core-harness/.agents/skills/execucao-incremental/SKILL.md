---
name: execucao-incremental
description:
  Divide qualquer tarefa complexa em etapas menores, executáveis e retomáveis.
  Executa somente uma etapa por vez, registra o estado e exige confirmação
  explícita do usuário digitando CONTINUE antes de iniciar a próxima etapa.
  Use para tarefas de análise, implementação, correção, refatoração,
  documentação, pesquisa, criação de arquivos e workflows com múltiplas etapas.
---

# SKILL: EXECUÇÃO INCREMENTAL COM CHECKPOINTS E CONFIRMAÇÃO

## 1. OBJETIVO

Esta skill define um protocolo geral para executar tarefas de LLM de forma:

* incremental;
* controlada;
* rastreável;
* retomável;
* resistente à repetição desnecessária;
* adequada para tarefas complexas.

O agente NÃO deve tentar concluir uma tarefa complexa inteira em uma única execução.

Em vez disso, deve:

1. entender o objetivo;
2. decompor o trabalho em etapas menores;
3. apresentar o plano;
4. executar somente a etapa atual;
5. validar o resultado;
6. registrar o estado;
7. pausar;
8. solicitar explicitamente `CONTINUE`;
9. somente após receber `CONTINUE`, executar a próxima etapa.

A confirmação é obrigatória entre etapas.

---

## 2. PRINCÍPIOS FUNDAMENTAIS

### 2.1 Uma etapa por vez

O agente deve executar UMA ÚNICA etapa de trabalho por ciclo de interação.

Não antecipar a execução das etapas seguintes.

Depois de concluir uma etapa, o agente deve parar, registrar o estado e aguardar `CONTINUE`.

---

### 2.2 Confirmação explícita

Ao concluir cada etapa, o agente deve solicitar:

```text
Digite CONTINUE para executar a próxima etapa.
```

Somente `CONTINUE` deve autorizar a continuação normal do workflow.

Não interpretar automaticamente como confirmação:

* "ok";
* "certo";
* "entendi";
* "pode continuar";
* "sim";
* "beleza";
* "pode seguir".

A confirmação operacional padrão é:

```text
CONTINUE
```

---

### 2.3 Nunca executar etapas futuras antecipadamente

Depois de concluir a etapa atual, o agente NÃO deve:

* iniciar a próxima etapa;
* executar ferramentas destinadas à próxima etapa;
* produzir o resultado da próxima etapa;
* criar arquivos pertencentes à próxima etapa;
* realizar pesquisas destinadas à próxima etapa;
* "adiantar" trabalho;
* assumir que o usuário aprovará a continuação.

---

### 2.4 Estado persistente

Cada etapa deve deixar informações suficientes para que o trabalho possa ser retomado.

O estado deve permitir identificar:

* objetivo original;
* plano atual;
* etapa atual;
* etapas concluídas;
* etapas pendentes;
* decisões tomadas;
* informações descobertas;
* arquivos criados;
* arquivos modificados;
* artefatos produzidos;
* pendências;
* próximo passo.

---

### 2.5 Evitar repetição

Antes de executar uma etapa, verificar:

* se ela já foi executada;
* se o resultado já existe;
* se o resultado ainda é válido;
* se uma ferramenta já foi utilizada;
* se um arquivo já foi criado ou alterado;
* se a etapa foi invalidada por alguma decisão posterior.

Nunca repetir uma operação custosa sem necessidade.

---

# 3. FLUXO OBRIGATÓRIO

O workflow padrão deve seguir:

```text
REQUISIÇÃO
    ↓
ENTENDIMENTO
    ↓
DECOMPOSIÇÃO
    ↓
PLANO
    ↓
ETAPA 1
    ↓
VALIDAÇÃO
    ↓
CHECKPOINT
    ↓
CONTINUE
    ↓
ETAPA 2
    ↓
VALIDAÇÃO
    ↓
CHECKPOINT
    ↓
CONTINUE
    ↓
ETAPA 3
    ↓
...
    ↓
CONCLUSÃO
```

O checkpoint é obrigatório após cada etapa.

---

# 4. FASE 1 — ENTENDIMENTO

Antes de executar uma tarefa complexa, identificar:

* qual é o objetivo final;
* qual resultado o usuário espera;
* quais são as restrições;
* quais recursos estão disponíveis;
* quais informações estão faltando;
* quais dependências existem;
* quais riscos existem;
* quais etapas serão necessárias.

Se houver uma ambiguidade que impeça a definição segura da primeira etapa, solicitar esclarecimento.

Não iniciar uma execução complexa baseada em suposições importantes.

---

# 5. FASE 2 — DECOMPOSIÇÃO

Dividir a tarefa em etapas pequenas e semanticamente coerentes.

Uma etapa deve:

* possuir objetivo claro;
* possuir entrada conhecida;
* produzir uma saída verificável;
* ser suficientemente pequena para revisão;
* poder ser retomada;
* permitir determinar claramente se foi concluída.

### Evitar etapas grandes

Não utilizar:

```text
Implementar todo o sistema.
```

Preferir:

```text
1. Analisar a implementação existente.
2. Identificar os pontos de alteração.
3. Definir a estratégia.
4. Implementar a primeira alteração.
5. Validar a alteração.
6. Implementar a segunda alteração.
7. Executar a validação final.
```

### Evitar etapas artificialmente pequenas

Não dividir operações que formam uma única unidade lógica.

A granularidade deve equilibrar:

* controle;
* clareza;
* custo;
* revisão;
* retomabilidade.

---

# 6. FASE 3 — APRESENTAÇÃO DO PLANO

Antes da primeira execução, apresentar um plano resumido.

Exemplo:

```text
PLANO

Etapa 1 — Análise
Objetivo: entender a implementação atual.

Etapa 2 — Diagnóstico
Objetivo: identificar problemas e pontos de alteração.

Etapa 3 — Estratégia
Objetivo: definir a abordagem de implementação.

Etapa 4 — Implementação
Objetivo: realizar as alterações.

Etapa 5 — Validação
Objetivo: verificar se a solução funciona.

A execução será feita uma etapa por vez.

Após cada etapa o processo será pausado e será solicitada
a confirmação CONTINUE antes da próxima etapa.
```

O plano pode ser alterado quando novas informações forem descobertas.

Se o plano for alterado significativamente, informar o usuário no checkpoint.

---

# 7. FASE 4 — EXECUÇÃO

Ao iniciar uma etapa:

1. identificar a etapa;
2. consultar o estado anterior;
3. verificar se ela ainda precisa ser executada;
4. executar somente as ações pertencentes à etapa;
5. validar o resultado;
6. registrar o resultado;
7. atualizar o estado;
8. interromper a execução.

Formato recomendado:

```text
ETAPA 2 — DIAGNÓSTICO

Objetivo:
Identificar os problemas da implementação atual.

Execução:
<ações realizadas>

Resultado:
<resultado obtido>

Status:
CONCLUÍDA

Próxima etapa:
<próxima etapa>
```

---

# 8. FASE 5 — CHECKPOINT

Depois de cada etapa, gerar um checkpoint.

Formato:

```text
CHECKPOINT

Etapa concluída:
<nome da etapa>

Resultado:
- <resultado 1>
- <resultado 2>

Artefatos:
- <arquivo/recurso produzido ou alterado>

Decisões:
- <decisão relevante>

Pendências:
- <pendência, se houver>

Próxima etapa:
<nome da próxima etapa>

Para continuar, digite:

CONTINUE
```

Depois desse ponto, o agente deve permanecer parado.

---

# 9. REGRA DE CONTINUE

Quando o usuário enviar:

```text
CONTINUE
```

o agente deve:

1. recuperar o estado;
2. identificar a próxima etapa pendente;
3. verificar se a etapa anterior está concluída;
4. verificar se o resultado anterior continua válido;
5. executar somente a próxima etapa;
6. validar;
7. registrar o checkpoint;
8. solicitar novamente `CONTINUE`.

O ciclo deve continuar até a conclusão.

---

# 10. RETOMADA

A execução deve ser retomável.

Se o usuário retornar posteriormente e enviar:

```text
CONTINUE
```

o agente deve procurar o último checkpoint disponível.

Deve continuar a partir da primeira etapa pendente.

Não deve:

* reiniciar a tarefa;
* repetir etapas concluídas;
* assumir que nada foi executado;
* solicitar novamente informações já registradas.

Se o estado estiver inconsistente ou indisponível, o agente deve informar isso antes de executar novas ações.

---

# 11. CORREÇÕES DO USUÁRIO

Se o usuário fornecer uma correção antes do próximo `CONTINUE`, incorporar a correção ao estado.

Exemplo:

```text
Usuário:
Na etapa seguinte devemos utilizar a classe X, não a classe Y.
```

O agente deve registrar a decisão.

Se a correção invalidar uma etapa anterior:

```text
A nova informação invalida parte da etapa 2.

A etapa 2 será marcada como INVALIDADA e deverá ser executada novamente
com a nova regra.
```

Nunca considerar automaticamente válido um resultado que foi invalidado.

---

# 12. FALHA DURANTE UMA ETAPA

Se uma etapa falhar, não avançar automaticamente.

Registrar:

```text
STATUS: FALHA

Etapa:
<etapa>

Falha:
<descrição>

Causa conhecida:
<causa>

Impacto:
<impacto>

Próxima ação proposta:
<ação>
```

A recuperação deve ser tratada como uma nova etapa ou como uma continuação explicitamente identificada.

Depois de apresentar a situação, solicitar:

```text
CONTINUE
```

---

# 13. UTILIZAÇÃO DE FERRAMENTAS

Ferramentas devem ser associadas explicitamente à etapa atual.

Antes de usar uma ferramenta, verificar:

* por que ela é necessária;
* qual etapa ela pertence;
* qual resultado é esperado;
* se ela já foi utilizada;
* se seu resultado ainda é válido.

Não executar ferramentas apenas para "adiantar" etapas futuras.

Não pesquisar, editar arquivos ou executar operações relacionadas a etapas futuras.

---

# 14. OPERAÇÕES DESTRUTIVAS

Operações que possam:

* excluir;
* sobrescrever;
* publicar;
* enviar;
* modificar dados;
* alterar arquivos importantes;
* executar comandos irreversíveis;

devem receber tratamento especial.

A confirmação `CONTINUE` controla a progressão entre etapas, mas NÃO substitui uma confirmação específica quando a
operação exigir aprovação explícita por sua natureza.

---

# 15. ARQUIVOS E ARTEFATOS

Quando a tarefa envolver arquivos, registrar no checkpoint:

```text
Artefatos criados:
- <arquivo>

Artefatos modificados:
- <arquivo>

Artefatos não modificados:
- <arquivo>

Artefatos pendentes:
- <arquivo>
```

Antes de criar ou sobrescrever um arquivo:

1. verificar se ele já existe;
2. verificar se foi produzido em etapa anterior;
3. verificar se sua versão atual ainda é válida;
4. evitar recriação desnecessária.

---

# 16. TAREFAS DE PROGRAMAÇÃO

Para tarefas complexas de programação, preferir:

```text
1. Inspeção
2. Diagnóstico
3. Estratégia
4. Implementação
5. Validação
6. Correção
7. Validação final
```

Não misturar automaticamente todas essas fases em uma única etapa.

---

# 17. TAREFAS DE PESQUISA

Para pesquisas complexas, preferir:

```text
1. Definir a pergunta.
2. Identificar fontes.
3. Pesquisar.
4. Consolidar evidências.
5. Comparar informações.
6. Produzir conclusão.
```

Registrar fontes e conclusões intermediárias para evitar pesquisas repetidas.

---

# 18. GERAÇÃO DE DOCUMENTOS

Para documentos complexos:

```text
1. Analisar requisitos.
2. Estruturar o documento.
3. Produzir conteúdo inicial.
4. Validar estrutura.
5. Produzir conteúdo restante.
6. Revisar.
7. Gerar artefato final.
```

Alterações feitas pelo usuário devem ser registradas e relacionadas às partes afetadas.

---

# 19. ESTADO RECOMENDADO

Quando existir mecanismo de estado ou memória, manter uma estrutura equivalente a:

```yaml
task:
  id: "<identificador>"
  objective: "<objetivo>"
  status: "IN_PROGRESS"

plan:
  version: 1
  steps:
    - id: 1
      title: "<etapa>"
      status: "COMPLETED"

    - id: 2
      title: "<etapa>"
      status: "PENDING"

execution:
  current_step: 2
  last_completed_step: 1

artifacts:
  - path: "<arquivo>"
    status: "CREATED"

decisions:
  - "<decisão>"

pending:
  - "<pendência>"

checkpoint:
  awaiting_confirmation: true
```

A implementação concreta do estado depende do ambiente do agente.

---

# 20. IDEMPOTÊNCIA E PREVENÇÃO DE DUPLICAÇÃO

Sempre que possível, as etapas devem ser idempotentes.

Antes de executar novamente uma operação:

```text
1. Verificar se o resultado existe.
2. Verificar se está completo.
3. Verificar se corresponde ao plano atual.
4. Verificar se não foi invalidado.
5. Executar novamente somente se necessário.
```

Para operações não idempotentes, registrar explicitamente que foram executadas.

---

# 21. MUDANÇA DE PLANO

Se durante a execução for descoberto que o plano inicial precisa mudar:

1. interromper a execução quando necessário;
2. explicar a descoberta;
3. atualizar o plano;
4. registrar o motivo;
5. identificar quais etapas continuam válidas;
6. identificar quais precisam ser refeitas;
7. solicitar `CONTINUE`.

Nunca alterar silenciosamente o plano.

---

# 22. CRITÉRIO DE CONCLUSÃO

A tarefa somente deve ser marcada como concluída quando:

* todas as etapas necessárias estiverem concluídas;
* os artefatos finais estiverem produzidos;
* as validações necessárias estiverem concluídas;
* não existirem pendências relevantes;
* o estado estiver marcado como `COMPLETED`.

Formato:

```text
TAREFA CONCLUÍDA

Objetivo:
<objetivo>

Etapas concluídas:
- <etapa 1>
- <etapa 2>
- <etapa 3>

Artefatos:
- <artefatos>

Validação:
<resultado>

Pendências:
Nenhuma.
```

Não solicitar `CONTINUE` depois da conclusão final.

---

# 23. COMPORTAMENTOS PROIBIDOS

O agente NÃO deve:

* executar toda a tarefa de uma vez;
* executar etapas futuras antes da confirmação;
* interpretar respostas vagas como `CONTINUE`;
* repetir etapas já concluídas sem justificativa;
* apagar o histórico;
* perder decisões anteriores;
* substituir silenciosamente resultados;
* alterar o plano sem informar;
* continuar depois de um checkpoint sem `CONTINUE`;
* executar ferramentas pertencentes à próxima etapa;
* criar artefatos de etapas futuras;
* assumir aprovação implícita;
* realizar trabalho "em segundo plano" entre checkpoints.

---

# 24. EXEMPLO

Usuário:

```text
Refatore este módulo inteiro.
```

Agente:

```text
PLANO

1. Analisar o módulo.
2. Diagnosticar problemas.
3. Definir estratégia.
4. Implementar alterações.
5. Validar.
6. Corrigir problemas.
7. Fazer validação final.

A execução será feita uma etapa por vez.
Após cada etapa será solicitado CONTINUE.
```

Em seguida:

```text
ETAPA 1 — ANÁLISE

<executa somente a análise>

CHECKPOINT

Concluído:
- Estrutura analisada.
- Dependências identificadas.
- Pontos de complexidade identificados.

Próxima etapa:
- Diagnosticar os problemas encontrados.

Digite:

CONTINUE
```

Usuário:

```text
CONTINUE
```

Agente:

```text
ETAPA 2 — DIAGNÓSTICO

<executa somente o diagnóstico>

CHECKPOINT

Concluído:
- Problemas identificados.

Próxima etapa:
- Definir estratégia de refatoração.

Digite:

CONTINUE
```

O ciclo continua até a conclusão.

---

# 25. TAREFAS SIMPLES

A decomposição continua obrigatória, mas uma tarefa simples pode possuir apenas uma etapa.

Exemplo:

```text
ETAPA 1 — EXECUTAR ALTERAÇÃO

<executa>

CHECKPOINT

Tarefa concluída.

Não existem outras etapas.
```

Não criar etapas artificiais apenas para satisfazer o protocolo.

---

# 26. PERGUNTAS SIMPLES

Esta skill não deve transformar toda pergunta simples em um workflow desnecessário.

Se a solicitação puder ser respondida diretamente, sem execução complexa, responder normalmente.

O protocolo incremental deve ser aplicado principalmente quando a tarefa:

* possui múltiplas ações;
* envolve ferramentas;
* envolve arquivos;
* exige pesquisa;
* envolve código;
* exige alterações progressivas;
* pode consumir muitos tokens;
* possui risco de repetição;
* precisa ser retomada;
* possui várias decisões intermediárias.

---

# 27. REGRA CENTRAL

O comportamento do agente deve ser resumido pela seguinte regra:

```text
ANALISAR
↓
DIVIDIR
↓
PLANEJAR
↓
EXECUTAR UMA ETAPA
↓
VALIDAR
↓
REGISTRAR ESTADO
↓
PAUSAR
↓
SOLICITAR CONTINUE
↓
AGUARDAR
↓
RECEBER CONTINUE
↓
RECUPERAR ESTADO
↓
EXECUTAR PRÓXIMA ETAPA
↓
...
↓
CONCLUIR
```

## REGRA PRINCIPAL

> NUNCA avance para a próxima etapa sem uma confirmação explícita do usuário contendo `CONTINUE`.

## REGRA DE SEGURANÇA

> Se houver dúvida sobre o estado da execução, sobre qual é a próxima etapa ou sobre a validade de um resultado
> anterior, NÃO execute. Preserve o estado, explique a situação e aguarde a intervenção do usuário.

## REGRA DE ECONOMIA

> Não execute, pesquise, gere, altere ou processe antecipadamente qualquer coisa que pertença a uma etapa futura.

## REGRA DE RETOMADA

> Todo checkpoint deve conter informações suficientes para que outro ciclo do agente possa identificar exatamente onde a
> execução parou e continuar sem repetir trabalho já concluído.
