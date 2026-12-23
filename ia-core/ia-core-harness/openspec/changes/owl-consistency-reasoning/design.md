# Design: Consistência e Raciocínio das Ontologias de Diálogo e Produto

## Contexto: estado atual

| Componente | Existe hoje | Lacuna |
|---|---|---|
| `OpenlletReasonerService` (`ia-core-llm-service/owl/service`) | Raciocinador OWL (Openllet) | Sem contrato de resultado estruturado nem uso explícito pelos fluxos de diálogo |
| `DefaultOwlService.checkInferrences(OntologiaDTO)` / `(manager, ontology)` | Verifica consistência e inferências | Retorno técnico (`AnaliseInferenciaDTO`), sem explicação ao usuário |
| `LlmSessionService.updateOntology(sessionId, manchesterAxiom)` | Adiciona axioma, verifica consistência, grava `ontologiaConsistente` e incrementa `inconsistenciasCorrigidas` | Não reverte o axioma inconsistente; não retorna a explicação |
| `EntendimentoOntologiaService` | Atualiza `contextoEntendimento` | Não verifica consistência |
| `ConstrucaoOntologiaService` | Aplica axiomas e acumula no produto | Pode concluir com ontologia inconsistente |
| `ResultadoConstrucaoOntologiaDTO` | `ontology`, `statistics`, `mensagem`, `errorMessage` | Sem status/explicações de consistência |

## Decisions

### D-01: Um único serviço de consistência para as duas ontologias
`ConsistenciaOntologiaService` recebe uma ontologia Manchester + identificação do tipo (`ENTENDIMENTO`/`PRODUTO`) e devolve `ConsistenciaResultDTO`. Evita duas implementações divergentes.

### D-02: Gate na aplicação do axioma
Antes de persistir um axioma (entendimento ou produto):
1. guardar o conteúdo anterior;
2. aplicar o axioma em memória e rodar o raciocinador;
3. se inconsistente: restaurar o conteúdo anterior, registrar explicação e retornar `inconsistente` com a pergunta de esclarecimento;
4. se consistente: persistir.

### D-03: A ontologia de entendimento continua interna
A inconsistência do entendimento vira orientação conversacional (ex.: "o conceito X conflita com Y; você quis dizer...?"), nunca o conteúdo da ontologia.

### D-04: Raciocínio reutilizado
Usar `OpenlletReasonerService`/`DefaultOwlService` existentes; nenhum raciocinador novo. Expor apenas um método de verificação com timeout e cache por hash do conteúdo (evita re-raciocinar conteúdo idêntico).

### D-05: Resultado do job expõe consistência
`ResultadoConstrucaoOntologiaDTO` ganha `consistencia` (status, classes insatisfatíveis, explicações). O job só conclui (`CONCLUIDO`) com a ontologia produto consistente; caso contrário retorna `EM_ANDAMENTO` com a pergunta de esclarecimento.

### D-06: Limite de tentativas por turno
Máximo de `N` (default 3) tentativas de axioma por turno para evitar loop quando o usuário insiste em axioma inconsistente; após o limite, a explicação é devolvida e o turno encerra sem persistir.

## Architecture

```
EntendimentoOntologiaService ─┐
                              ├─► ConsistenciaOntologiaService ─► OpenlletReasonerService / DefaultOwlService
ConstrucaoOntologiaService ───┘            │
                                          ├─► ConsistenciaResultDTO
                                          └─► (reverter axioma + explicação)
```

## Riscos e mitigação

| Risco | Mitigação |
|---|---|
| Custo do raciocinador a cada turno | Cache por hash + timeout + só raciocina quando há novo axioma |
| Explicações técnicas incompreensíveis | Traduzir a explicação para linguagem natural com o Translator |
| Loop de axiomas inconsistentes | D-06 (limite por turno) |
| Falso inconsistente por axioma parcial | Aplicar o axioma completo (bloco Manchester inteiro) antes de raciocinar |
