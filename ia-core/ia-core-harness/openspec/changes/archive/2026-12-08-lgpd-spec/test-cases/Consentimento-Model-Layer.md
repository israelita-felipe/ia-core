# Caso de Teste: Consentimento - Model Layer

## Descrição
Testa a entidade `Consentimento`, validando invariantes de imutabilidade, revogação por finalidade, versionamento do termo e a cadeia de evidência preservada.

## Classe Testada
`com.ia.biblia.model.lgpd.Consentimento`

## Tipo de Teste
Unitário (JUnit 5)

## Referência
- **CDU**: CDU045-Gerenciar Consentimento LGPD
- **RN**: `CON_001` a `CON_010` (RN/Manter-Consentimento-LGPD)
- **OpenSpec**: `lgpd-protecao-dados-fieis`
- **ADR-007**: BaseEntity
- **ADR-020**: SuperBuilder
- **ADR-015**: TSID

## Cenários

### Cenário: Constrói consentimento válido
- **Dado** titular, finalidade, base legal, versão do termo e meio de coleta
- **Quando** instancia com `@SuperBuilder`
- **Então** `revogado` deve ser `false`
- **E** `dataConsentimento` deve ser preenchida

### Cenário: Revogação cria novo registro
- **Dado** consentimento vigente
- **Quando** cria revogação via `toBuilder().revogado(true).consentimentoRevogadoId(originalId).build()`
- **Então** novo registro tem `revogado = true`
- **E** referencia o original via `consentimentoRevogadoId`
- **E** original permanece inalterado (`revogado = false`)

### Cenário: Múltiplas finalidades independentes
- **Dado** mesmo titular
- **Quando** cria consentimentos para `FINANCEIRO_DIZIMO` e `COMUNICACAO`
- **Então** são dois registros independentes
- **E** revogação de um não afeta o outro

### Cenário: Meio de coleta digital registra IP e User-Agent
- **Dado** meio de coleta `FORMULARIO_WEB`
- **Quando** instancia
- **Então** `ipOrigem` e `userAgent` devem ser obrigatórios

### Cenário: Meio presencial aceita IP nulo
- **Dado** meio de coleta `ATENDIMENTO_PRESENCIAL`
- **Quando** instancia com `ipOrigem` nulo
- **Então** deve ser aceito sem erro

### Cenário: equals e hashCode por ID
- **Dado** dois consentimentos com mesmo ID
- **Quando** compara
- **Então** são iguais e têm mesmo `hashCode`

### Cenário: Campo de auditoria não quebra igualdade
- **Dado** dois consentimentos com mesmo ID e `dataAtualizacao` distintas
- **Quando** compara
- **Então** continuam iguais (`callSuper = true`)

## Critérios de Aceitação
- Todos os testes usam `@SuperBuilder`
- `revogado` nunca é sobrescrito no original
- Cobertura mínima de 85% da entidade (ADR-012)