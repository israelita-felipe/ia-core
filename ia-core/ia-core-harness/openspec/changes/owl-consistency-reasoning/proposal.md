# Proposal: Consistência e Raciocínio das Ontologias de Diálogo e Produto

## Why

Os fluxos de diálogo com ontologia (`llm-dialogue-ontology-flows`) mantêm duas ontologias:

1. **ontologia de entendimento**: os assuntos, ideias e fluxos da conversa (estado interno);
2. **ontologia produto**: a ontologia de domínio gerada na construção.

Hoje a consistência é verificada apenas de forma incidental (`DefaultOwlService.checkInferrences` quando um axioma é adicionado à sessão), sem:

- checagem explícita da ontologia de entendimento após cada atualização;
- contrato de resultado (consistente/inconsistente, classes insatisfatíveis, axiomas conflitantes, explicações);
- bloqueio ou reversão do axioma que tornou a ontologia inconsistente;
- feedback ao usuário sobre o que precisa ser esclarecido;
- status de consistência persistido e retornado no resultado do job.

Sem isso, o diálogo pode acumular axiomas contraditórios e a ontologia produto pode ser concluída inconsistente.

## What Changes

- **Contrato de consistência** (`ConsistenciaResultDTO`): `consistente`, `classesInsatisfativeis`, `axiomasConflitantes`, `explicacoes`, `ontologia` (ENTENDIMENTO | PRODUTO), `timestamp`.
- **Serviço de raciocínio** (`ConsistenciaOntologiaService`) sobre o `OpenlletReasonerService`/`DefaultOwlService`:
  - `verificarEntendimento(sessionId)` após cada atualização da ontologia de entendimento;
  - `verificarProduto(jobId)` antes de concluir cada axioma e antes de finalizar o job;
  - em inconsistência: reverter o último axioma aplicado, registrar a explicação e devolver pergunta de esclarecimento.
- **Integração nos fluxos**: `EntendimentoOntologiaService` e `ConstrucaoOntologiaService` usam o novo serviço.
- **Persistência**: status de consistência no `LlmSession` e no `ResultadoConstrucaoOntologiaDTO`.
- **Exposição no diálogo**: mensagem clara ao usuário sobre inconsistência (sem expor a ontologia de entendimento).

## Out of Scope

- Substituir o raciocinador Openllet.
- Inferência ontológica avançada (explicações formais de justificação além do que o reasoner entrega).
- Interface de visualização da ontologia de entendimento (permanece interna).

## Impact

| Módulo | Impacto |
|---|---|
| `ia-core-llm-service` | Novo serviço de consistência e integração nos fluxos F2/F3 |
| `ia-core-llm-service-model` | Novo DTO de resultado de consistência |
| `ia-core-harness` | Artefatos OpenSpec/AIUP |

Blast radius esperado: **SOFT** (novos contratos, sem remoção de invariantes).
