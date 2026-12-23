# Spec Delta: Consistência e Raciocínio das Ontologias de Diálogo e Produto

## ADDED Requirements

### Requirement: Consistência da ontologia de entendimento a cada turno

O sistema SHALL verificar a consistência da ontologia de entendimento após cada atualização e SHALL reverter o axioma que a tornar inconsistente, mantendo a última versão consistente.

#### Scenario: Axioma consistente
- **WHEN** um axioma é aplicado à ontologia de entendimento
- **THEN** o raciocinador confirma a consistência e o axioma é persistido

#### Scenario: Axioma inconsistente
- **WHEN** o axioma torna a ontologia de entendimento inconsistente
- **THEN** o conteúdo anterior é restaurado
- **AND** o axioma não é persistido
- **AND** uma explicação e uma pergunta de esclarecimento são devolvidas ao usuário

#### Scenario: Entendimento não exposto
- **WHEN** uma inconsistência ocorre no entendimento
- **THEN** o usuário recebe apenas a orientação conversacional
- **AND** o conteúdo da ontologia de entendimento não é retornado

### Requirement: Consistência da ontologia produto antes de concluir

O sistema SHALL verificar a consistência da ontologia produto antes de persistir cada axioma e antes de concluir o job, concluindo somente quando ela for consistente.

#### Scenario: Produto consistente
- **WHEN** o job é finalizado e a ontologia produto é consistente
- **THEN** o resultado retorna status `CONCLUIDO` com o status de consistência

#### Scenario: Produto inconsistente
- **WHEN** a ontologia produto fica inconsistente
- **THEN** o axioma é revertido e o job permanece `EM_ANDAMENTO`
- **AND** o resultado traz os axiomas conflitantes e a explicação

#### Scenario: Limite de tentativas
- **WHEN** o usuário insiste em axiomas inconsistentes além do limite do turno
- **THEN** o turno encerra sem persistir e com a explicação

### Requirement: Resultado de consistência estruturado

O sistema SHALL expor `ConsistenciaResultDTO` com `consistente`, `classesInsatisfativeis`, `axiomasConflitantes`, `explicacoes`, `tipoOntologia` e `timestamp`, produzido por um serviço único reutilizado pelos dois fluxos.

#### Scenario: Consulta de consistência
- **WHEN** um fluxo precisa verificar uma ontologia
- **THEN** usa `ConsistenciaOntologiaService` com o tipo da ontologia
- **AND** recebe o resultado estruturado com as explicações do raciocinador
