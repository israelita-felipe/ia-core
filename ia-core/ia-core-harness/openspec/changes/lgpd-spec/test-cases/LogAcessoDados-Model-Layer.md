# Caso de Teste: LogAcessoDados - Model Layer

## Descrição
Testa a entidade `LogAcessoDados`, validando a imutabilidade, o registro antes do retorno, a classificação congelada e a integridade da trilha.

## Classe Testada
`com.ia.biblia.model.lgpd.LogAcessoDados`

## Tipo de Teste
Unitário (JUnit 5)

## Referência
- **CDU**: CDU047-Auditar Acesso a Dados Sensíveis
- **RN**: `AUD_001` a `AUD_010` (RN/Auditoria-Dados-Sensiveis)
- **OpenSpec**: `lgpd-protecao-dados-fieis`
- **ADR-007**: BaseEntity
- **ADR-020**: SuperBuilder
- **ADR-015**: TSID

## Cenários

### Cenário: Constrói log de acesso válido
- **Dado** usuário, entidade, registro, dado sensível, finalidade, base legal
- **Quando** instancia com `@SuperBuilder`
- **Então** `dataAcesso` deve ser preenchida
- **E** `dadoSensivel` deve ser `DADO_SENSIVEL` ou `DADO_SENSIVEL_CRIANCA`

### Cenário: Classificação congelada no acesso
- **Dado** titular menor de idade no momento do acesso
- **Quando** registra log
- **Então** `dadoSensivel` deve ser `DADO_SENSIVEL_CRIANCA`
- **E** mesmo que titular atinja maioridade depois, log permanece `DADO_SENSIVEL_CRIANCA`

### Cenário: Imutabilidade
- **Dado** log persistido
- **Quando** tenta alterar qualquer campo
- **Então** deve falhar (sem setter público, entidade append-only)

### Cenário: Um log por registro acessado
- **Dado** acesso em lote a 5 registros
- **Quando** registra auditoria
- **Então** deve criar 5 entradas distintas de `LogAcessoDados`
- **E** cada uma com `registroId` diferente

### Cenário: Índice para reconstrução de trilha
- **Dado** múltiplos acessos ao mesmo registro
- **Quando** consulta por `registroId`
- **Então** deve retornar em ordem cronológica (`dataAcesso`)

### Cenário: equals e hashCode por ID
- **Dado** dois logs com mesmo ID
- **Quando** compara
- **Então** são iguais e têm mesmo `hashCode`

## Critérios de Aceitação
- Append-only: sem UPDATE/DELETE pela aplicação
- Classificação congelada no momento do acesso
- Um log por registro acessado
- Cobertura mínima de 85% da entidade (ADR-012)