# Spec: Fluxos de Diálogo e Construção de Ontologia via LLM

## Resumo Executivo

Polimento da camada de diálogo LLM em três fluxos encadeados - diálogo base (F1), diálogo com ontologia de entendimento (F2) e construção de ontologia de domínio (F3) - com ACP como mecanismo padrão, OWL persistido somente em banco e testes Vaadin dos fluxos.

## Escopo

### Incluído
- Pipeline comum de diálogo e modos de fluxo
- Ontologia de entendimento como estado interno da sessão (não produto)
- Construção de ontologia de domínio como produto, direcionada pelo entendimento
- ACP como caminho único de acesso ao LLM nos fluxos
- Persistência OWL em banco
- Testes Vaadin dos três fluxos

### Não Incluído
- Migração de dados históricos
- Substituição completa do protocolo ACP se o endpoint disponível não o suportar
- Remoção do `LLMCommunicator` de outros módulos fora dos fluxos

## Critérios de Aceite
- F1 conversa em sessão identificada e grava histórico.
- F2 atualiza a ontologia de entendimento a cada turno e não a devolve ao usuário.
- F3 produz a ontologia de domínio como produto e persiste em banco, usando o entendimento apenas para direcionar.
- Nenhum arquivo OWL/TTL é criado em filesystem pelos fluxos.
- ACP é o único mecanismo de chamada LLM nos fluxos.
- Testes Vaadin cobrem F1, F2 e F3 com stub ACP.

## Dependências
- Especificação ACP: https://agentclientprotocol.com/protocol/v2/overview
- Stack OWL existente (`DefaultOwlService`, `Ontologia`)
