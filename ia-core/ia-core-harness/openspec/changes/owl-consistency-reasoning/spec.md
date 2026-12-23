# Spec: Consistência e Raciocínio das Ontologias de Diálogo e Produto

## Resumo Executivo

Change futura que garante consistência lógica da ontologia de entendimento (contexto do diálogo) e da ontologia produto (resultado da construção), com checagem pelo raciocinador OWL, reversão de axiomas inconsistentes e explicações ao usuário.

## Escopo

### Incluído
- Contrato `ConsistenciaResultDTO` e serviço `ConsistenciaOntologiaService`
- Gate de consistência na atualização do entendimento e na construção do produto
- Reversão do axioma inconsistente e pergunta de esclarecimento
- Status de consistência persistido na sessão e no resultado do job
- Testes com ontologias consistentes e inconsistentes

### Não Incluído
- Troca do raciocinador Openllet
- Justificações formais completas
- Visualização da ontologia de entendimento

## Critérios de Aceite
- Nenhum axioma inconsistente permanece persistido no entendimento ou no produto.
- O usuário recebe explicação em linguagem natural quando um axioma é rejeitado.
- O job de construção não conclui com ontologia produto inconsistente.
- `./mvnw clean install` verde.

## Dependências
- Change `llm-dialogue-ontology-flows` (fluxos F2/F3)
- `OpenlletReasonerService` e `DefaultOwlService`
