# Caso de Teste: SolicitacaoTitular - Model Layer

## Descrição
Testa a entidade `SolicitacaoTitular`, validando os tipos de solicitação (portabilidade, eliminação, anonimização), o fluxo de aprovação e a rastreabilidade.

## Classe Testada
`com.ia.biblia.model.lgpd.SolicitacaoTitular`

## Tipo de Teste
Unitário (JUnit 5)

## Referência
- **CDU**: CDU048-Exportar e Eliminar Dados do Titular
- **RN**: `POR_001` a `POR_010` (RN/Portabilidade-Dados-Titular)
- **OpenSpec**: `lgpd-protecao-dados-fieis`
- **ADR-007**: BaseEntity
- **ADR-020**: SuperBuilder
- **ADR-015**: TSID

## Cenários

### Cenário: Constrói solicitação de portabilidade
- **Dado** pessoa, tipo `PORTABILIDADE`, finalidade declarada
- **Quando** instancia com `@SuperBuilder`
- **Então** `resultado` deve ser `PENDENTE`
- **E** `dataSolicitacao` deve ser preenchida

### Cenário: Solicitação de eliminação com obrigação legal
- **Dado** pessoa com registros fiscais no prazo
- **Quando** cria solicitação `ELIMINACAO`
- **Então** `motivoRecusa` deve ficar `OBRIGACAO_LEGAL` após processamento
- **E** `resultado` deve ser `RECUSADO_PARCIAL`

### Cenário: Anonimização exige aprovador diocesano
- **Dado** solicitação `ANONIMIZACAO`
- **Quando** processa
- **Então** `aprovadorId` deve referenciar usuário com papel `DIOCESANO` (`POR_007`)
- **E** sem aprovador, deve falhar

### Cenário: Irreversibilidade da anonimização
- **Dado** solicitação `ANONIMIZACAO` concluída
- **Quando** tenta criar nova solicitação para mesmo titular
- **Então** deve informar que anonimização já concluída (`POR_008`)
- **E** não deve reprocessar

### Cenário: Pseudônimo determinístico
- **Dado** anonimização concluída
- **Quando** verifica `pseudonimo` no `TitularDados`
- **Então** deve ser HMAC do TSID original
- **E** dois lançamentos do mesmo titular devem ter mesmo pseudônimo (`POR_009`)

### Cenário: Logs de auditoria preservados com pseudônimo
- **Dado** anonimização concluída
- **Quando** verifica `LogAcessoDados`
- **Então** identificador do titular deve ser substituído por `pseudonimo` (`POR_010`)
- **E** trilha deve permanecer reconstruível

### Cenário: equals e hashCode por ID
- **Dado** duas solicitações com mesmo ID
- **Quando** compara
- **Então** são iguais e têm mesmo `hashCode`

## Critérios de Aceitação
- Tipos: `PORTABILIDADE`, `ELIMINACAO`, `ANONIMIZACAO`
- Resultados: `CONCEDIDO`, `RECUSADO_PARCIAL`, `PENDENTE`
- Aprovador diocesano obrigatório para anonimização
- Pseudônimo determinístico para agregação contábil
- Cobertura mínima de 85% da entidade (ADR-012)